package com.example.demo.controller;

import com.example.demo.entity.ItemReport;
import com.example.demo.entity.ReportStatus;
import com.example.demo.entity.ReportType;
import com.example.demo.service.ItemReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ItemReportController {
    private final ItemReportService itemReportService;

    public ItemReportController(ItemReportService itemReportService) {
        this.itemReportService = itemReportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemReport create(@RequestParam Long reporterId,
                             @RequestParam Long categoryId,
                             @Valid @RequestBody ItemReport report) {
        return itemReportService.create(report, reporterId, categoryId);
    }

    @GetMapping
    public List<ItemReport> search(@RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) ReportType type,
                                   @RequestParam(required = false) ReportStatus status,
                                   @RequestParam(required = false) Long categoryId) {
        return itemReportService.search(keyword, type, status, categoryId);
    }

    @GetMapping("/{id}")
    public ItemReport findById(@PathVariable Long id) {
        return itemReportService.findById(id);
    }

    @PutMapping("/{id}")
    public ItemReport update(@PathVariable Long id,
                             @RequestParam(required = false) Long categoryId,
                             @Valid @RequestBody ItemReport report) {
        return itemReportService.update(id, report, categoryId);
    }

    @PatchMapping("/{id}/status")
    public ItemReport updateStatus(@PathVariable Long id, @RequestParam ReportStatus status) {
        return itemReportService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        itemReportService.delete(id);
    }
}
