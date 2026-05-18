package com.example.demo.service;

import com.example.demo.entity.CampusUser;
import com.example.demo.entity.ClaimStatus;
import com.example.demo.entity.ItemReport;
import com.example.demo.entity.OwnershipClaim;
import com.example.demo.entity.ReportStatus;
import com.example.demo.repository.OwnershipClaimRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OwnershipClaimService {
    private final OwnershipClaimRepository ownershipClaimRepository;
    private final ItemReportService itemReportService;
    private final CampusUserService campusUserService;
    private final NotificationService notificationService;

    public OwnershipClaimService(OwnershipClaimRepository ownershipClaimRepository,
                                 ItemReportService itemReportService,
                                 CampusUserService campusUserService,
                                 NotificationService notificationService) {
        this.ownershipClaimRepository = ownershipClaimRepository;
        this.itemReportService = itemReportService;
        this.campusUserService = campusUserService;
        this.notificationService = notificationService;
    }

    public OwnershipClaim create(Long reportId, Long claimantId, OwnershipClaim claim) {
        ItemReport report = itemReportService.findById(reportId);
        CampusUser claimant = campusUserService.findById(claimantId);
        claim.setItemReport(report);
        claim.setClaimant(claimant);
        OwnershipClaim savedClaim = ownershipClaimRepository.save(claim);
        notificationService.create(report.getReportedBy().getId(), report.getId(),
                "New ownership claim", claimant.getFullName() + " submitted a claim for " + report.getItemName());
        return savedClaim;
    }

    public List<OwnershipClaim> findAll(ClaimStatus status) {
        if (status == null) {
            return ownershipClaimRepository.findAll();
        }
        return ownershipClaimRepository.findByStatus(status);
    }

    public List<OwnershipClaim> findByReport(Long reportId) {
        return ownershipClaimRepository.findByItemReportId(reportId);
    }

    public OwnershipClaim findById(Long id) {
        return ownershipClaimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id " + id));
    }

    public OwnershipClaim verify(Long id, ClaimStatus status, Long verifierId, String adminRemarks) {
        OwnershipClaim claim = findById(id);
        CampusUser verifier = campusUserService.findById(verifierId);
        claim.setStatus(status);
        claim.setVerifiedBy(verifier);
        claim.setAdminRemarks(adminRemarks);
        claim.setVerifiedAt(LocalDateTime.now());
        if (status == ClaimStatus.APPROVED) {
            itemReportService.updateStatus(claim.getItemReport().getId(), ReportStatus.CLAIMED);
        }
        OwnershipClaim savedClaim = ownershipClaimRepository.save(claim);
        notificationService.create(claim.getClaimant().getId(), claim.getItemReport().getId(),
                "Claim " + status.name().toLowerCase(), "Your claim for " + claim.getItemReport().getItemName() + " was " + status.name().toLowerCase());
        return savedClaim;
    }
}
