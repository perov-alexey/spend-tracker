package io.github.perovalexey.spendtracker.validator;

import io.github.perovalexey.spendtracker.entity.Receipt;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ReceiptValidator {

    public boolean isValid(Receipt receipt) {
        if (receipt.getShopName() == null || receipt.getShopName().isEmpty()) {
            return false;
        }
        if (receipt.getDate() == null || receipt.getDate().isBefore(LocalDate.now().minusDays(60)) || receipt.getDate().isAfter(LocalDate.now().plusDays(1))) {
            return false;
        }
        if (receipt.getTime() == null) {
            return false;
        }
        if (receipt.getCategory() == null) {
            return false;
        }
        if (receipt.getTotal() == null || receipt.getTotal() < 0) {
            return false;
        }

        return true;
    }

}
