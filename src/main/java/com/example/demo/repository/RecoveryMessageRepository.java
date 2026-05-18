package com.example.demo.repository;

import com.example.demo.entity.RecoveryMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecoveryMessageRepository extends JpaRepository<RecoveryMessage, Long> {
    List<RecoveryMessage> findByItemReportIdOrderByCreatedAtAsc(Long itemReportId);

    List<RecoveryMessage> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
}
