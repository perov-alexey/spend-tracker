package io.github.perovalexey.spendtracker.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.github.perovalexey.spendtracker.entity.Receipt;
import io.github.perovalexey.spendtracker.service.ReceiptService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.github.perovalexey.spendtracker.dto.UpdateReceiptDTO;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/receipts")
@RequiredArgsConstructor
@Slf4j
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadReceipt(@RequestParam("receiptFiles") MultipartFile[] receiptFiles) {
        if (receiptFiles == null || receiptFiles.length == 0) {
            log.warn("No files received for upload");
            return ResponseEntity.badRequest().body("No files uploaded");
        }

        log.info("Received {} files for upload", receiptFiles.length);
        try {
            List<Receipt> saved = new ArrayList<>();
            for (MultipartFile file : receiptFiles) {
                Receipt receipt = receiptService.uploadAndProcessReceipt(file);
                saved.add(receipt);
            }

            if (saved.size() == 1) {
                return ResponseEntity.status(HttpStatus.CREATED).body(saved.get(0));
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            log.error("Error uploading receipt(s): {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<Page<Receipt>> getAllReceipts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Fetching receipts - page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Receipt> receipts = receiptService.getAllReceipts(pageable);
        return ResponseEntity.ok(receipts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Receipt> getReceiptById(@PathVariable Long id) {
        log.info("Fetching receipt with ID: {}", id);
        try {
            Receipt receipt = receiptService.getReceiptById(id);
            return ResponseEntity.ok(receipt);
        } catch (Exception e) {
            log.error("Receipt not found: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/{id}/image")
    @ResponseBody
    public ResponseEntity<Resource> getReceiptsImage(@PathVariable Long id) {
        log.info("Fetching receipt's image fore receipt ID: {}", id);
        try {
            Resource image = receiptService.getReceiptsImage(id);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(image);
        } catch (Exception e) {
            log.error("Receipt not found: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReceipt(@PathVariable Long id) {
        log.info("Deleting receipt with ID: {}", id);
        try {
            receiptService.deleteReceipt(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting receipt: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Receipt> updateReceipt(@PathVariable Long id, @RequestBody UpdateReceiptDTO dto) {
        log.info("Updating receipt with ID: {}", id);
        try {
            Receipt updated = receiptService.updateReceipt(id, dto);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("Error updating receipt: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}

