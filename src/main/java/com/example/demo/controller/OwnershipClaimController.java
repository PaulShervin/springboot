package com.example.demo.controller;

import com.example.demo.entity.ClaimStatus;
import com.example.demo.entity.OwnershipClaim;
import com.example.demo.service.OwnershipClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class OwnershipClaimController {
    private final OwnershipClaimService ownershipClaimService;

    public OwnershipClaimController(OwnershipClaimService ownershipClaimService) {
        this.ownershipClaimService = ownershipClaimService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OwnershipClaim create(@RequestParam Long reportId,
                                 @RequestParam Long claimantId,
                                 @Valid @RequestBody OwnershipClaim claim) {
        return ownershipClaimService.create(reportId, claimantId, claim);
    }

    @GetMapping
    public List<OwnershipClaim> findAll(@RequestParam(required = false) ClaimStatus status) {
        return ownershipClaimService.findAll(status);
    }

    @GetMapping("/report/{reportId}")
    public List<OwnershipClaim> findByReport(@PathVariable Long reportId) {
        return ownershipClaimService.findByReport(reportId);
    }

    @GetMapping("/{id}")
    public OwnershipClaim findById(@PathVariable Long id) {
        return ownershipClaimService.findById(id);
    }

    @PatchMapping("/{id}/verify")
    public OwnershipClaim verify(@PathVariable Long id,
                                 @RequestParam ClaimStatus status,
                                 @RequestParam Long verifierId,
                                 @RequestParam(required = false) String adminRemarks) {
        return ownershipClaimService.verify(id, status, verifierId, adminRemarks);
    }
}
