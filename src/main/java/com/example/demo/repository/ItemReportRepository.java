package com.example.demo.repository;

import com.example.demo.entity.ItemReport;
import com.example.demo.entity.ReportStatus;
import com.example.demo.entity.ReportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ItemReportRepository extends JpaRepository<ItemReport, Long> {
    List<ItemReport> findByReportType(ReportType reportType);

    List<ItemReport> findByStatus(ReportStatus status);

    List<ItemReport> findByCategoryId(Long categoryId);

    List<ItemReport> findByReportedById(Long reportedById);

    @Query("""
            select report from ItemReport report
            where (:type is null or report.reportType = :type)
              and (:status is null or report.status = :status)
              and (:categoryId is null or report.category.id = :categoryId)
              and (:keyword is null or
                   lower(report.itemName) like lower(concat('%', :keyword, '%')) or
                   lower(report.description) like lower(concat('%', :keyword, '%')) or
                   lower(report.location) like lower(concat('%', :keyword, '%')))
            order by report.createdAt desc
            """)
    List<ItemReport> searchReports(@Param("keyword") String keyword,
                                   @Param("type") ReportType type,
                                   @Param("status") ReportStatus status,
                                   @Param("categoryId") Long categoryId);
}
