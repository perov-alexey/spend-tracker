package io.github.perovalexey.spendtracker.mapper;

import io.github.perovalexey.spendtracker.dto.ReceiptDataDTO;
import io.github.perovalexey.spendtracker.entity.Category;
import io.github.perovalexey.spendtracker.entity.Receipt;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ReceiptMapperTest {

    ReceiptMapper receiptMapper = new ReceiptMapper();

    @Test
    void toEntity_validDTO_validEntityReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertEquals("TEST_SHOP_NAME", receipt.getShopNameRaw());
        assertEquals(parsedReceipt.getDate(), receipt.getDateRaw());
        assertEquals("10:00", receipt.getTimeRaw());
        assertEquals("100.0", receipt.getTotalRaw());
        assertEquals("HEALTHCARE", receipt.getCategoryRaw());

        assertEquals("TEST_SHOP_NAME", receipt.getShopName());
        assertEquals(LocalDate.now(), receipt.getDate());
        assertEquals(LocalTime.of(10, 0), receipt.getTime());
        assertEquals(100.0, receipt.getTotal());
        assertEquals(Category.HEALTHCARE, receipt.getCategory());
    }

    @Test
    void toEntity_missingDate_entityWithNullDateReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();
        parsedReceipt.setDate(null);

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertNull(receipt.getDateRaw());
        assertNull(receipt.getDate());
    }

    @Test
    void toEntity_badDateFormat_entityWithNullDateReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();
        parsedReceipt.setDate("hello world");

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertEquals("hello world", receipt.getDateRaw());
        assertNull(receipt.getDate());
    }

    @Test
    void toEntity_missingTime_entityWithNullTimeReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();
        parsedReceipt.setTime(null);

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertNull(receipt.getTimeRaw());
        assertNull(receipt.getTime());
    }

    @Test
    void toEntity_badTimeFormat_entityWithNullTimeReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();
        parsedReceipt.setTime("hello world");

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertEquals("hello world", receipt.getTimeRaw());
        assertNull(receipt.getTime());
    }

    @Test
    void toEntity_missingTotal_entityWithNullTotalReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();
        parsedReceipt.setTotal(null);

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertNull(receipt.getTotalRaw());
        assertNull(receipt.getTotal());
    }

    @Test
    void toEntity_badTotalFormat_entityWithNullTotalReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();
        parsedReceipt.setTotal("hello world");

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertEquals("hello world", receipt.getTotalRaw());
        assertNull(receipt.getTotal());
    }

    @Disabled("Bug fix in ReceiptMapper required")
    @Test
    void toEntity_missingCategory_entityWithNullCategoryReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();
        parsedReceipt.setCategory(null);

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertNull(receipt.getCategoryRaw());
        assertNull(receipt.getCategory());
    }

    @Disabled("Bug fix in ReceiptMapper required")
    @Test
    void toEntity_badCategoryFormat_entityWithNullCategoryReturned() {
        ReceiptDataDTO parsedReceipt = createValidParsedDTO();
        parsedReceipt.setCategory("hello world");

        Receipt receipt = receiptMapper.toEntity(parsedReceipt);

        assertEquals("hello world", receipt.getCategoryRaw());
        assertNull(receipt.getCategory());
    }

    private ReceiptDataDTO createValidParsedDTO() {
        ReceiptDataDTO dto = new ReceiptDataDTO();
        dto.setShopName("TEST_SHOP_NAME");
        dto.setDate(LocalDate.now().toString());
        dto.setTime("10:00");
        dto.setTotal("100.0");
        dto.setCategory("HEALTHCARE");
        return dto;
    }
}