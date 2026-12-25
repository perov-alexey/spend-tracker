package io.github.perovalexey.spendtracker.service;

import io.github.perovalexey.spendtracker.dto.StatisticsReportDTO;
import io.github.perovalexey.spendtracker.entity.Category;
import io.github.perovalexey.spendtracker.entity.Receipt;
import io.github.perovalexey.spendtracker.repository.ReceiptRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    public static final LocalDate REPORT_FROM = LocalDate.of(2026, 12, 1);
    public static final LocalDate REPORT_TO = LocalDate.of(2026, 12, 31);

    @Mock
    ReceiptRepository receiptRepository;
    
    @InjectMocks
    ReportService reportService;

    @Test
    void getSpendingByCategory_validData_reportReturnedProperly() {
        List<Receipt> receipts = getReceipts();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        Map<Category, Double> report = reportService.getSpendingByCategory(REPORT_FROM, REPORT_TO);

        assertEquals(Map.of(
                Category.HEALTHCARE, 350.0,
                Category.ENTERTAINMENT_HOBBIES, 300.0
        ), report, "Unexpected spending by category");
    }

    @Test
    void getSpendingByCategory_noData_emptyReportReturned() {
        List<Receipt> receipts = Collections.emptyList();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        Map<Category, Double> report = assertDoesNotThrow(() -> reportService.getSpendingByCategory(REPORT_FROM, REPORT_TO),
                "No errors should be thrown if no receipts found");

        assertTrue(report.isEmpty(), "Report should be empty if no receipts found");
    }

    @Disabled("TODO, ReportService refactoring required")
    @Test
    void getSpendingByCategory_noCategory_validReceiptsAndListOfFailedReceiptsReturned() {
    }

    @Disabled("TODO, ReportService refactoring required")
    @Test
    void getSpendingByCategory_noTotal_validReceiptsAndListOfFailedReceiptsReturned() {
    }

    @Test
    void getSpendingByShop_validData_reportReturnedProperly() {
        List<Receipt> receipts = getReceipts();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        Map<String, Double> report = reportService.getSpendingByShop(REPORT_FROM, REPORT_TO);

        assertEquals(Map.of(
                "SHOP A", 150.0,
                "SHOP B", 500.0
        ), report, "Unexpected spending by shop");
    }

    @Test
    void getSpendingByShop_noData_emptyReportReturned() {
        List<Receipt> receipts = Collections.emptyList();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        Map<String, Double> report = assertDoesNotThrow(() -> reportService.getSpendingByShop(REPORT_FROM, REPORT_TO),
                "No errors should be thrown if no receipts found");

        assertTrue(report.isEmpty(), "Report should be empty if no receipts found");
    }

    @Disabled("TODO, ReportService refactoring required")
    @Test
    void getSpendingByShop_noShopName_validReceiptsAndListOfFailedReceiptsReturned() {
    }

    @Disabled("TODO, ReportService refactoring required")
    @Test
    void getSpendingByShop_noTotal_validReceiptsAndListOfFailedReceiptsReturned() {
    }

    @Test
    void getDailySpending_validData_reportReturnedProperly() {
        // Reverse list to simulate broken order of receipts
        List<Receipt> receipts = new ArrayList<>(getReceipts());
        Collections.reverse(receipts);

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        Map<LocalDate, Double> report = reportService.getDailySpending(REPORT_FROM, REPORT_TO);

        // Order is important
        Map<LocalDate, Double> expectedReport = new LinkedHashMap<>();
        expectedReport.put(LocalDate.of(2026, 12, 1), 150.0);
        expectedReport.put(LocalDate.of(2026, 12, 2), 500.0);

        assertEquals(expectedReport, report, "Unexpected spending by date");
        assertEquals(new ArrayList<>(expectedReport.keySet()), new ArrayList<>(report.keySet()), "Dates in report should be ordered");
    }

    @Test
    void getDailySpending_noData_emptyReportReturned() {
        List<Receipt> receipts = Collections.emptyList();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        Map<LocalDate, Double> report = assertDoesNotThrow(() -> reportService.getDailySpending(REPORT_FROM, REPORT_TO),
                "No errors should be thrown if no receipts found");

        assertTrue(report.isEmpty(), "Report should be empty if no receipts found");
    }

    @Disabled("TODO, ReportService refactoring required")
    @Test
    void getDailySpending_noTotal_validReceiptsAndListOfFailedReceiptsReturned() {
    }

    @Test
    void getTotalSpending_validData_reportReturnedProperly() {
        List<Receipt> receipts = getReceipts();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        Double report = reportService.getTotalSpending(REPORT_FROM, REPORT_TO);

        assertEquals(650.0, report, "Unexpected total spending");
    }

    @Test
    void getTotalSpending_noData_emptyReportReturned() {
        List<Receipt> receipts = Collections.emptyList();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        Double report = assertDoesNotThrow(() -> reportService.getTotalSpending(REPORT_FROM, REPORT_TO),
                "No errors should be thrown if no receipts found");

        assertEquals(0, report, "Total spending should be 0 if no receipts found");
    }

    @Disabled("TODO, ReportService refactoring required")
    @Test
    void getTotalSpending_noTotal_validReceiptsAndListOfFailedReceiptsReturned() {
    }

    @Test
    void getStatistics_validData_reportReturnedProperly() {
        List<Receipt> receipts = getReceipts();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        StatisticsReportDTO report = reportService.getStatistics(REPORT_FROM, REPORT_TO);

        assertEquals(3, report.totalReceipts(), "Unexpected receipt number");
        assertEquals(650.0, report.totalSpending(), "Unexpected total spending");
        assertEquals(216.67, report.averageSpendingPerReceipt(), "Unexpected average spending per receipt");
        assertEquals(2L, report.numberOfShops(), "Unexpected number of shops");
    }

    @Test
    void getStatistics_noData_emptyReportReturned() {
        List<Receipt> receipts = Collections.emptyList();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO)).thenReturn(receipts);

        StatisticsReportDTO report = assertDoesNotThrow(() -> reportService.getStatistics(REPORT_FROM, REPORT_TO),
                "No errors should be thrown if no receipts found");

        assertEquals(0, report.totalReceipts(), "Unexpected receipt number");
        assertEquals(0.0, report.totalSpending(), "Unexpected total spending");
        assertEquals(0.0, report.averageSpendingPerReceipt(), "Unexpected average spending per receipt");
        assertEquals(0L, report.numberOfShops(), "Unexpected number of shops");
    }

    @Disabled("TODO, ReportService refactoring required")
    @Test
    void getStatistics_noTotal_validReceiptsAndListOfFailedReceiptsReturned() {
    }

    @Disabled("TODO, ReportService refactoring required")
    @Test
    void getStatistics_noShopName_validReceiptsAndListOfFailedReceiptsReturned() {
    }

    @Test
    void getSummary_validData_reportReturnedProperly() {
        List<Receipt> receipts = getReceipts();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO, Sort.by("date", "total"))).thenReturn(receipts);

        List<Receipt> report = reportService.getSummary(REPORT_FROM, REPORT_TO);

        assertArrayEquals(receipts.toArray(), report.toArray(), "Unexpected summary");
    }

    @Test
    void getSummary_noData_emptyReportReturned() {
        List<Receipt> receipts = Collections.emptyList();

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO, Sort.by("date", "total"))).thenReturn(receipts);

        List<Receipt> report = assertDoesNotThrow(() -> reportService.getSummary(REPORT_FROM, REPORT_TO),
                "No errors should be thrown if no receipts found");

        assertTrue(report.isEmpty(), "Report should be empty if no receipts found");
    }

    @Test
    void getSummary_missingNonDateFields_allReceiptsReturned() {
        Receipt invalidReceipt = new Receipt();
        invalidReceipt.setDate(LocalDate.of(2026, 12, 1));

        List<Receipt> receipts = List.of(invalidReceipt);

        when(receiptRepository.findByDateBetween(REPORT_FROM, REPORT_TO, Sort.by("date", "total"))).thenReturn(receipts);

        List<Receipt> report = assertDoesNotThrow(() -> reportService.getSummary(REPORT_FROM, REPORT_TO),
                "No errors should be thrown if some receipts have missing fields");

        assertEquals(receipts, report, "Summary report should contain invalid receipts");
    }

    private List<Receipt> getReceipts() {
        Receipt receipt1 = new Receipt();
        receipt1.setShopName("SHOP A");
        receipt1.setDate(LocalDate.of(2026, 12, 1));
        receipt1.setTotal(150.0);
        receipt1.setCategory(Category.HEALTHCARE);

        Receipt receipt2 = new Receipt();
        receipt2.setShopName("SHOP B");
        receipt2.setDate(LocalDate.of(2026, 12, 2));
        receipt2.setTotal(200.0);
        receipt2.setCategory(Category.HEALTHCARE);

        Receipt receipt3 = new Receipt();
        receipt3.setShopName("SHOP B");
        receipt3.setDate(LocalDate.of(2026, 12, 2));
        receipt3.setTotal(300.0);
        receipt3.setCategory(Category.ENTERTAINMENT_HOBBIES);

        return List.of(receipt1, receipt2, receipt3);
    }
}