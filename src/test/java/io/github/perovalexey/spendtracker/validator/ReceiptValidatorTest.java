package io.github.perovalexey.spendtracker.validator;

import io.github.perovalexey.spendtracker.entity.Category;
import io.github.perovalexey.spendtracker.entity.Receipt;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceiptValidatorTest {

    ReceiptValidator receiptValidator = new ReceiptValidator();

    @Test
    void isValid_validReceipt_returnTrue() {
        Receipt receipt = createValidReceipt();

        assertTrue(receiptValidator.isValid(receipt));
    }

    @Test
    void isValid_missingShopName_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setShopName(null);

        assertFalse(receiptValidator.isValid(receipt));
    }

    @Test
    void isValid_emptyShopName_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setShopName("");

        assertFalse(receiptValidator.isValid(receipt));
    }

    @Test
    void isValid_missingDate_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setDate(null);

        assertFalse(receiptValidator.isValid(receipt));
    }

    @Test
    void isValid_tooOldReceipt_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setDate(LocalDate.now().minusDays(61));

        assertFalse(receiptValidator.isValid(receipt), "Validation should fail if receipt older than 60 days");
    }

    @Test
    void isValid_oldButValidReceipt_returnTrue() {
        Receipt receipt = createValidReceipt();
        receipt.setDate(LocalDate.now().minusDays(60));

        assertTrue(receiptValidator.isValid(receipt), "Validation should pass if receipt newer than 60 days");
    }

    @Test
    void isValid_futureReceipt_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setDate(LocalDate.now().plusDays(2));

        assertFalse(receiptValidator.isValid(receipt), "Validation should fail if receipt's date is after today's date + 1");
    }

    @Test
    void isValid_missingTime_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setTime(null);

        assertFalse(receiptValidator.isValid(receipt));
    }

    @Test
    void isValid_missingCategory_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setCategory(null);

        assertFalse(receiptValidator.isValid(receipt));
    }

    @Disabled("Bug fix needed")
    @Test
    void isValid_missingTotal_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setTotal(null);

        assertFalse(receiptValidator.isValid(receipt));
    }

    @Test
    void isValid_negativeTotal_returnFalse() {
        Receipt receipt = createValidReceipt();
        receipt.setTotal(-10.0);

        assertFalse(receiptValidator.isValid(receipt));
    }

    private Receipt createValidReceipt() {
        Receipt receipt = new Receipt();
        receipt.setShopName("SHOP NAME");
        receipt.setDate(LocalDate.now());
        receipt.setTime(LocalTime.of(10, 0));
        receipt.setCategory(Category.HEALTHCARE);
        receipt.setTotal(100.0);

        return receipt;
    }
}