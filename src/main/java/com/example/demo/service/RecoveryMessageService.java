package com.example.demo.service;

import com.example.demo.entity.CampusUser;
import com.example.demo.entity.ItemReport;
import com.example.demo.entity.RecoveryMessage;
import com.example.demo.repository.RecoveryMessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecoveryMessageService {
    private final RecoveryMessageRepository recoveryMessageRepository;
    private final ItemReportService itemReportService;
    private final CampusUserService campusUserService;
    private final NotificationService notificationService;

    public RecoveryMessageService(RecoveryMessageRepository recoveryMessageRepository,
                                  ItemReportService itemReportService,
                                  CampusUserService campusUserService,
                                  NotificationService notificationService) {
        this.recoveryMessageRepository = recoveryMessageRepository;
        this.itemReportService = itemReportService;
        this.campusUserService = campusUserService;
        this.notificationService = notificationService;
    }

    public RecoveryMessage create(Long reportId, Long senderId, Long recipientId, RecoveryMessage message) {
        ItemReport report = itemReportService.findById(reportId);
        CampusUser sender = campusUserService.findById(senderId);
        CampusUser recipient = campusUserService.findById(recipientId);
        message.setItemReport(report);
        message.setSender(sender);
        message.setRecipient(recipient);
        RecoveryMessage savedMessage = recoveryMessageRepository.save(message);
        notificationService.create(recipientId, reportId, "New recovery message", sender.getFullName() + " sent a message about " + report.getItemName());
        return savedMessage;
    }

    public List<RecoveryMessage> findByReport(Long reportId) {
        return recoveryMessageRepository.findByItemReportIdOrderByCreatedAtAsc(reportId);
    }

    public List<RecoveryMessage> findByRecipient(Long recipientId) {
        return recoveryMessageRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
    }
}
