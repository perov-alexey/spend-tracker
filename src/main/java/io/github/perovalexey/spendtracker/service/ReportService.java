package io.github.perovalexey.spendtracker.service;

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
    public Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate) {
        // TODO replace Object with POJO
        log.info("Generating statistics report from {} to {}", startDate, endDate);

        List<Receipt> receipts = receiptRepository.findByDateBetween(startDate, endDate);

        Map<String, Object> stats = new LinkedHashMap<>();

        double totalSpending = receipts.stream()
                .mapToDouble(Receipt::getTotal)
                .sum();

        double averageSpending = receipts.isEmpty() ? 0 :
                totalSpending / receipts.size();

        stats.put("totalReceipts", receipts.size());
        stats.put("totalSpending", Math.round(totalSpending * 100.0) / 100.0);
        stats.put("averageSpendingPerReceipt", Math.round(averageSpending * 100.0) / 100.0);
        stats.put("numberOfShops", receipts.stream()
                .map(Receipt::getShopName)
                .distinct()
                .count());

        return stats;
    }

    public List<Receipt> getSummary(LocalDate startDate, LocalDate endDate) {
        log.info("Generating summary report from {} to {}", startDate, endDate);

        return receiptRepository.findByDateBetween(startDate, endDate, Sort.by("date", "total"));
    }
}

