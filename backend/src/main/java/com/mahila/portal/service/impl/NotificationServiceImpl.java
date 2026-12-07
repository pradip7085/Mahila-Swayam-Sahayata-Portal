package com.mahila.portal.service.impl;

import com.mahila.portal.dto.admin.NotificationDto;
import com.mahila.portal.entity.Notification;
import com.mahila.portal.entity.User;
import com.mahila.portal.exception.ForbiddenException;
import com.mahila.portal.exception.ResourceNotFoundException;
import com.mahila.portal.mapper.PortalMapper;
import com.mahila.portal.repository.NotificationRepository;
import com.mahila.portal.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final PortalMapper mapper;

    public NotificationServiceImpl(NotificationRepository notificationRepository, PortalMapper mapper) {
        this.notificationRepository = notificationRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void createNotification(User user, String title, String message, String type, Long referenceId) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceId(referenceId);
        notification.setRead(false);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getUserNotifications(Long userId) {
        return notificationRepository.findTop30ByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(mapper::toNotificationDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Cannot modify another user's notification.");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }
}
