package com.yumigo.entity;

import com.yumigo.enums.NotificationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
@Table(name = "notifications")
public class Notification extends BaseEntity{

    @Column(nullable = false)
    private Long userId;

    private Long orderId;

    @Column(nullable = false,length = 100)
    private String title;

    @Column(nullable = false,length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 30)
    private NotificationType notificationType;

    @Column(nullable = false)
    private Boolean isRead = false;


}
