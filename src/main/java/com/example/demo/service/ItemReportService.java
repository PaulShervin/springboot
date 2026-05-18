package com.example.demo.service;

import com.example.demo.entity.CampusUser;
import com.example.demo.entity.ItemCategory;
import com.example.demo.entity.ItemReport;
import com.example.demo.entity.ReportStatus;
import com.example.demo.entity.ReportType;
import com.example.demo.repository.ItemReportRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemReportService {
    private final ItemReportRepository itemReportRepository;
    private final CampusUserService campusUserService;
    private final ItemCategoryService itemCategoryService;

    public ItemReportService(ItemReportRepository itemReportRepository,
                             CampusUserService campusUserService,
                             ItemCategoryService itemCategoryService) {
        this.itemReportRepository = itemReportRepository;
        this.campusUserService = campusUserService;
        this.itemCategoryService = itemCategoryService;
    }

    public ItemReport create(ItemReport report, Long reporterId, Long categoryId) {
        CampusUser reporter = campusUserService.findById(reporterId);
        ItemCategory category = itemCategoryService.findById(categoryId);
        report.setReportedBy(reporter);
        report.setCategory(category);
        return itemReportRepository.save(report);
    }

    public List<ItemReport> search(String keyword, ReportType type, ReportStatus status, Long categoryId) {
        String normalizedKeyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return itemReportRepository.searchReports(normalizedKeyword, type, status, categoryId);
    }

    public ItemReport findById(Long id) {
        return itemReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id " + id));
    }

    public ItemReport update(Long id, ItemReport updatedReport, Long categoryId) {
        ItemReport report = findById(id);
        report.setItemName(updatedReport.getItemName());
        report.setDescription(updatedReport.getDescription());
        report.setReportType(updatedReport.getReportType());
        report.setStatus(updatedReport.getStatus());
        report.setLocation(updatedReport.getLocation());
        report.setEventDate(updatedReport.getEventDate());
        report.setImageUrl(updatedReport.getImageUrl());
        report.setColor(updatedReport.getColor());
        report.setBrand(updatedReport.getBrand());
        if (categoryId != null) {
            report.setCategory(itemCategoryService.findById(categoryId));
        }
        return itemReportRepository.save(report);
    }

    public ItemReport updateStatus(Long id, ReportStatus status) {
        ItemReport report = findById(id);
        report.setStatus(status);
        return itemReportRepository.save(report);
    }

    public void delete(Long id) {
        itemReportRepository.delete(findById(id));
    }
}
