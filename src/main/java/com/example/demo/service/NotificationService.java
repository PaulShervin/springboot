package com.example.demo.service;

import com.example.demo.entity.CampusUser;
import com.example.demo.entity.ItemReport;
import com.example.demo.entity.Notification;
import com.example.demo.entity.NotificationStatus;
import com.example.demo.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final CampusUserService campusUserService;
    private final ItemReportService itemReportService;

    public NotificationService(NotificationRepository notificationRepository,
                               CampusUserService campusUserService,
                               org.springframework.beans.factory.ObjectProvider<ItemReportService> itemReportServiceProvider) {
        this.notificationRepository = notificationRepository;
        this.campusUserService = campusUserService;
        this.itemReportService = itemReportServiceProvider.getIfAvailable();
    }

    public Notification create(Long recipientId, Long reportId, String title, String message) {
        CampusUser recipient = campusUserService.findById(recipientId);
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        if (reportId != null && itemReportService != null) {
            ItemReport report = itemReportService.findById(reportId);
            notification.setItemReport(report);
        }
        notification.setTitle(title);
        notification.setMessage(message);
        return notificationRepository.save(notification);
    }

    public List<Notification> findForRecipient(Long recipientId, NotificationStatus status) {
        if (status == null) {
            return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        }
        return notificationRepository.findByRecipientIdAndStatusOrderByCreatedAtDesc(recipientId, status);
    }

    public Notification markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id " + id));
        notification.setStatus(NotificationStatus.READ);
        return notificationRepository.save(notification);
    }
}
