package com.sece.eventease.service;

import com.sece.eventease.entity.Notification;
import com.sece.eventease.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public List<Notification> getAll() {
        List<Notification> list = notificationRepository.findAll();
        Collections.reverse(list);
        return list;
    }

    public Notification push(String title, String message, String type, String role) {
        Notification notification = Notification.builder()
                .id("notif_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 1000))
                .title(title)
                .message(message)
                .time("Just now")
                .type(type)
                .role(role)
                .read(false)
                .build();
        return notificationRepository.save(notification);
    }

    public Notification markAsRead(String id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    public List<Notification> markAllAsRead() {
        List<Notification> all = notificationRepository.findAll();
        all.forEach(n -> n.setRead(true));
        return notificationRepository.saveAll(all);
    }
}
