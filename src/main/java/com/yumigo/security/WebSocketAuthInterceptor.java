package com.yumigo.security;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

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

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            String.valueOf(userId),
                            null,
                            user.getAuthorities()
                    );

            accessor.setUser(authentication);
        }

        if (command == StompCommand.SUBSCRIBE) {

            String destination = accessor.getDestination();

            boolean notificationDestination =
                    "/user/queue/notifications".equals(destination);

            boolean deliveryDestination =
                    destination != null &&
                            destination.matches("/topic/delivery/[0-9]+");

            if (!notificationDestination && !deliveryDestination) {
                throw new IllegalArgumentException("Subscription destination not allowed");
            }

            if (accessor.getUser() == null) {
                throw new IllegalArgumentException("Unauthenticated subscription");
            }
        }

        if (command == StompCommand.SEND) {
            throw new IllegalArgumentException("Client messages are not allowed");
        }
        return message;
    }
}