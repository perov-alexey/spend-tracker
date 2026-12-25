package io.github.perovalexey.spendtracker.controller;

import io.github.perovalexey.spendtracker.dto.StatisticsReportDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.github.perovalexey.spendtracker.entity.Receipt;
import io.github.perovalexey.spendtracker.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/spending-by-category")
    public ResponseEntity<Map<?, Double>> getSpendingByCategory(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Generating spending by category report from {} to {}", startDate, endDate);
        Map<?, Double> report = reportService.getSpendingByCategory(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/spending-by-shop")
    public ResponseEntity<Map<String, Double>> getSpendingByShop(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Generating spending by shop report from {} to {}", startDate, endDate);
        Map<String, Double> report = reportService.getSpendingByShop(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/daily-spending")
    public ResponseEntity<Map<LocalDate, Double>> getDailySpending(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Generating daily spending report from {} to {}", startDate, endDate);
        Map<LocalDate, Double> report = reportService.getDailySpending(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/total-spending")
    public ResponseEntity<Double> getTotalSpending(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Generating total spending report from {} to {}", startDate, endDate);
        Double totalSpending = reportService.getTotalSpending(startDate, endDate);
        return ResponseEntity.ok(totalSpending);
    }

    @GetMapping("/statistics")
    public ResponseEntity<StatisticsReportDTO> getStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Generating statistics report from {} to {}", startDate, endDate);
        StatisticsReportDTO statistics = reportService.getStatistics(startDate, endDate);
        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/summary")
    public ResponseEntity<List<Receipt>> getSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Generating summary report from {} to {}", startDate, endDate);
        List<Receipt> summary = reportService.getSummary(startDate, endDate);
        return ResponseEntity.ok(summary);
    }
}

