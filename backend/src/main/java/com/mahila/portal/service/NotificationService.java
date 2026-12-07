package com.mahila.portal.service;

import com.mahila.portal.dto.admin.NotificationDto;
import com.mahila.portal.entity.User;

import java.util.List;

public interface NotificationService {
    void createNotification(User user, String title, String message, String type, Long referenceId);
    List<NotificationDto> getUserNotifications(Long userId);
    long getUnreadCount(Long userId);
    void markAsRead(Long userId, Long notificationId);
}
