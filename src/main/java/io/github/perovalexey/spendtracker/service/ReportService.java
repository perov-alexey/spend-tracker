package io.github.perovalexey.spendtracker.service;

import io.github.perovalexey.spendtracker.dto.StatisticsReportDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.github.perovalexey.spendtracker.entity.Category;
import io.github.perovalexey.spendtracker.entity.Receipt;
import io.github.perovalexey.spendtracker.repository.ReceiptRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ReceiptRepository receiptRepository;

    /**
     * Generate total spending by category for a given date range
     */
    public Map<Category, Double> getSpendingByCategory(LocalDate startDate, LocalDate endDate) {
        log.info("Generating spending by category report from {} to {}", startDate, endDate);

        List<Receipt> receipts = receiptRepository.findByDateBetween(startDate, endDate);

        return receipts.stream()
                .collect(Collectors.groupingBy(
                        Receipt::getCategory,
                        Collectors.summingDouble(Receipt::getTotal)
                ));
    }

    /**
     * Generate total spending by shop for a given date range
     */
    public Map<String, Double> getSpendingByShop(LocalDate startDate, LocalDate endDate) {
        log.info("Generating spending by shop report from {} to {}", startDate, endDate);

        List<Receipt> receipts = receiptRepository.findByDateBetween(startDate, endDate);

        return receipts.stream()
                .collect(Collectors.groupingBy(
                        Receipt::getShopName,
                        Collectors.summingDouble(Receipt::getTotal)
                ));
    }

    /**
     * Generate daily spending report
     */
    public Map<LocalDate, Double> getDailySpending(LocalDate startDate, LocalDate endDate) {
        log.info("Generating daily spending report from {} to {}", startDate, endDate);

        List<Receipt> receipts = receiptRepository.findByDateBetween(startDate, endDate);

        return receipts.stream()
                .collect(Collectors.groupingBy(
                        Receipt::getDate,
                        TreeMap::new,
                        Collectors.summingDouble(Receipt::getTotal)
                ));
    }

    /**
     * Generate total spending for a given date range
     */
    public Double getTotalSpending(LocalDate startDate, LocalDate endDate) {
        log.info("Generating total spending report from {} to {}", startDate, endDate);

        List<Receipt> receipts = receiptRepository.findByDateBetween(startDate, endDate);

        return receipts.stream()
                .mapToDouble(Receipt::getTotal)
                .sum();
    }

    /**
     * Generate statistics for a given date range
     */
    public StatisticsReportDTO getStatistics(LocalDate startDate, LocalDate endDate) {
        log.info("Generating statistics report from {} to {}", startDate, endDate);

        List<Receipt> receipts = receiptRepository.findByDateBetween(startDate, endDate);

        double totalSpending = receipts.stream()
                .mapToDouble(Receipt::getTotal)
                .sum();

        double averageSpending = receipts.isEmpty() ? 0 :
                totalSpending / receipts.size();

        int totalReceipts = receipts.size();
        double totalSpendingRounded = Math.round(totalSpending * 100.0) / 100.0;
        double averageSpendingPerReceipt = Math.round(averageSpending * 100.0) / 100.0;
        long numberOfShops = receipts.stream()
                .map(Receipt::getShopName)
                .distinct()
                .count();

        return new StatisticsReportDTO(totalReceipts, totalSpendingRounded, averageSpendingPerReceipt, numberOfShops);
    }

    public List<Receipt> getSummary(LocalDate startDate, LocalDate endDate) {
        log.info("Generating summary report from {} to {}", startDate, endDate);

        return receiptRepository.findByDateBetween(startDate, endDate, Sort.by("date", "total"));
    }
}

