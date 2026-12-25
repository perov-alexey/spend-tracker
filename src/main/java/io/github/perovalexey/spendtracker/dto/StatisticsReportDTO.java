package io.github.perovalexey.spendtracker.dto;

public record StatisticsReportDTO(
        int totalReceipts,
        double totalSpending,
        double averageSpendingPerReceipt,
        long numberOfShops
) {}
