package com.yumigo.security;

import com.yumigo.enums.Role;
import com.yumigo.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final DeliveryRepository deliveryRepository;
    private static final Pattern DELIVERY_PATTERN = Pattern.compile("^/topic/delivery/(\\d+)$");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        if (command == StompCommand.CONNECT) {

            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new IllegalArgumentException("Missing WebSocket authentication token");
            }

            String token = authHeader.substring(7);

            if (!jwtService.isValid(token)) {
                throw new IllegalArgumentException("Invalid WebSocket authentication token");
            }

            Long userId = jwtService.extractUserId(token);

            CustomUserDetails user = userDetailsService.loadUserById(userId);

            if (!user.isEnabled() || !user.isAccountNonLocked()) {
                throw new IllegalArgumentException("User is not allowed to connect");
            }

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            String.valueOf(userId),null,user.getAuthorities());

            accessor.setUser(authentication);
        }

        if (command == StompCommand.SUBSCRIBE) {
            Principal principal = accessor.getUser();

            if (principal == null) {
                throw new IllegalArgumentException("Unauthenticated subscription");
            }

            String destination = accessor.getDestination();

            if ("/user/queue/notifications".equals(destination)) {
                return message;
            }

            Matcher matcher = destination == null ? null : DELIVERY_PATTERN.matcher(destination);

            if (matcher == null || !matcher.matches()) {
                throw new IllegalArgumentException("Subscription destination not allowed");
            }

            Long deliveryId = Long.valueOf(matcher.group(1));
            Long userId = Long.valueOf(principal.getName());

            CustomUserDetails user = userDetailsService.loadUserById(userId);

            Role role = user.getRole();
            boolean authorized = false;

            if (role == Role.CUSTOMER) {
                authorized = deliveryRepository.existsByIdAndOrder_Customer_Id(deliveryId, userId);
            }

            if (role == Role.DELIVERY_PARTNER) {
                authorized = deliveryRepository.existsByIdAndPartner_User_Id(deliveryId, userId);
            }

            if (!authorized) {
                throw new IllegalArgumentException("You are not authorized to access this delivery");
            }
        }

        if (command == StompCommand.SEND) {
            throw new IllegalArgumentException("Client messages are not allowed");
        }
        return message;
    }
}