package com.example.demo.controller;

import com.example.demo.entity.RecoveryMessage;
import com.example.demo.service.RecoveryMessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class RecoveryMessageController {
    private final RecoveryMessageService recoveryMessageService;

    public RecoveryMessageController(RecoveryMessageService recoveryMessageService) {
        this.recoveryMessageService = recoveryMessageService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecoveryMessage create(@RequestParam Long reportId,
                                  @RequestParam Long senderId,
                                  @RequestParam Long recipientId,
                                  @Valid @RequestBody RecoveryMessage message) {
        return recoveryMessageService.create(reportId, senderId, recipientId, message);
    }

    @GetMapping("/report/{reportId}")
    public List<RecoveryMessage> findByReport(@PathVariable Long reportId) {
        return recoveryMessageService.findByReport(reportId);
    }

    @GetMapping("/recipient/{recipientId}")
    public List<RecoveryMessage> findByRecipient(@PathVariable Long recipientId) {
        return recoveryMessageService.findByRecipient(recipientId);
    }
}
