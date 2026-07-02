package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.service.ReceiptService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class PageController {

    private final ReceiptService receiptService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("receipts", receiptService.getAllReceipts(PageRequest.of(0, 5)));
        return "index";
    }

    @GetMapping("/upload")
    public String uploadPage() {
        return "upload";
    }

    @GetMapping("/reports")
    public String reportsPage() {
        return "reports";
    }

    @GetMapping("/receipts")
    public String receiptsPage(Model model) {
        model.addAttribute("receipts", receiptService.getAllReceipts(PageRequest.of(0, 10)));
        return "receipts";
    }
}

