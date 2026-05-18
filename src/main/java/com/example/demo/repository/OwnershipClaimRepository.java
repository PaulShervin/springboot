package com.example.demo.repository;

import com.example.demo.entity.ClaimStatus;
import com.example.demo.entity.OwnershipClaim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OwnershipClaimRepository extends JpaRepository<OwnershipClaim, Long> {
    List<OwnershipClaim> findByItemReportId(Long itemReportId);

    List<OwnershipClaim> findByClaimantId(Long claimantId);

    List<OwnershipClaim> findByStatus(ClaimStatus status);
}
