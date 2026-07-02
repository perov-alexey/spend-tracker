package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.Category;
import org.example.entity.Item;
import org.example.entity.Receipt;
import org.example.repository.ItemRepository;
import org.example.repository.ReceiptRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ReceiptRepository receiptRepository;
    private final ItemRepository itemRepository;

    /**
     * Generate total spending by category for a given date range
     */
    public Map<Category, Double> getSpendingByCategory(LocalDate startDate, LocalDate endDate) {
        log.info("Generating spending by category report from {} to {}", startDate, endDate);

        List<Receipt> receipts = receiptRepository.findByDateBetween(startDate, endDate);

        return receipts.stream()
                .flatMap(receipt -> receipt.getItems().stream())
                .collect(Collectors.groupingBy(
                        Item::getCategory,
                        Collectors.summingDouble(Item::getPrice)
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
        stats.put("totalItems", receipts.stream()
                .mapToLong(r -> r.getItems().size())
                .sum());

        return stats;
    }
}

