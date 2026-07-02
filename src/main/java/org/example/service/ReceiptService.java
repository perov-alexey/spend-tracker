package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.ReceiptDataDTO;
import org.example.entity.Item;
import org.example.entity.Receipt;
import org.example.repository.ItemRepository;
import org.example.repository.ReceiptRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.example.dto.UpdateItemDTO;
import org.example.dto.UpdateReceiptDTO;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReceiptService {

    private final ReceiptRepository receiptRepository;
    private final ItemRepository itemRepository;
    private final WebClient webClient;

    @Value("${receipt.parser.url}")
    private String parserServiceUrl;

    @Transactional
    public Receipt uploadAndProcessReceipt(MultipartFile file) {
        try {
            log.info("Processing receipt from uploaded file: {}", file.getOriginalFilename());

            // Build multipart form data
            MultipartBodyBuilder builder = new MultipartBodyBuilder();
            builder.part("file", file.getResource());

            // Call the external receipt parsing service with the file
            ReceiptDataDTO receiptData = webClient
                    .post()
                    .uri(parserServiceUrl)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .bodyToMono(ReceiptDataDTO.class)
                    .block();

            if (receiptData == null) {
                throw new RuntimeException("Failed to parse receipt: Service returned null");
            }

            // Convert DTO to entity and save
            Receipt receipt = convertDTOToEntity(receiptData);
            Receipt savedReceipt = receiptRepository.save(receipt);

            log.info("Receipt successfully saved with ID: {}", savedReceipt.getId());
            return savedReceipt;

        } catch (Exception e) {
            log.error("Error processing receipt: {}", e.getMessage(), e);
            throw new RuntimeException("Error processing receipt: " + e.getMessage(), e);
        }
    }

    @Transactional
    public Receipt uploadAndProcessReceipt(String imagePath) {
        try {
            log.info("Processing receipt from: {}", imagePath);

            // Call the external receipt parsing service
            ReceiptDataDTO receiptData = webClient
                    .post()
                    .uri(parserServiceUrl)
                    .bodyValue(imagePath)
                    .retrieve()
                    .bodyToMono(ReceiptDataDTO.class)
                    .block();

            if (receiptData == null) {
                throw new RuntimeException("Failed to parse receipt: Service returned null");
            }

            // Convert DTO to entity and save
            Receipt receipt = convertDTOToEntity(receiptData);
            Receipt savedReceipt = receiptRepository.save(receipt);

            log.info("Receipt successfully saved with ID: {}", savedReceipt.getId());
            return savedReceipt;

        } catch (Exception e) {
            log.error("Error processing receipt: {}", e.getMessage(), e);
            throw new RuntimeException("Error processing receipt: " + e.getMessage(), e);
        }
    }

    private Receipt convertDTOToEntity(ReceiptDataDTO dto) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        Receipt receipt = Receipt.builder()
                .shopName(dto.getShopName())
                .date(LocalDate.parse(dto.getDate(), dateFormatter))
                .time(LocalTime.parse(dto.getTime(), timeFormatter))
                .total(dto.getTotal())
                .build();

        // Convert items
        if (dto.getItems() != null) {
            dto.getItems().forEach(itemDTO -> {
                Item item = Item.builder()
                        .name(itemDTO.getName())
                        .englishName(itemDTO.getEnglishName())
                        .category(itemDTO.getCategory())
                        .price(itemDTO.getPrice())
                        .receipt(receipt)
                        .build();
                receipt.getItems().add(item);
            });
        }

        return receipt;
    }

    public Page<Receipt> getAllReceipts(Pageable pageable) {
        return receiptRepository.findAll(pageable);
    }

    public Receipt getReceiptById(Long id) {
        return receiptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receipt not found with ID: " + id));
    }

    public Page<Receipt> searchReceipts(String shopName, Pageable pageable) {
        // This is a simple implementation. You can enhance it with more filtering options
        return receiptRepository.findAll(pageable);
    }

    @Transactional
    public Receipt updateReceipt(Long id, UpdateReceiptDTO dto) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receipt not found with ID: " + id));

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        if (dto.getShopName() != null) receipt.setShopName(dto.getShopName());
        if (dto.getDate() != null) receipt.setDate(LocalDate.parse(dto.getDate(), dateFormatter));
        if (dto.getTime() != null) receipt.setTime(LocalTime.parse(dto.getTime(), timeFormatter));
        if (dto.getTotal() != null) receipt.setTotal(dto.getTotal());

        // Handle items: update existing, add new, remove missing
        List<UpdateItemDTO> incoming = dto.getItems() != null ? dto.getItems() : new ArrayList<>();

        Map<Long, Item> existingById = receipt.getItems().stream()
                .filter(i -> i.getId() != null)
                .collect(Collectors.toMap(Item::getId, i -> i));

        List<Long> keepIds = new ArrayList<>();

        for (UpdateItemDTO it : incoming) {
            if (it.getId() != null && existingById.containsKey(it.getId())) {
                Item existing = existingById.get(it.getId());
                if (it.getName() != null) existing.setName(it.getName());
                if (it.getEnglishName() != null) existing.setEnglishName(it.getEnglishName());
                if (it.getCategory() != null) existing.setCategory(it.getCategory());
                if (it.getPrice() != null) existing.setPrice(it.getPrice());
                keepIds.add(existing.getId());
            } else {
                // new item
                Item newItem = Item.builder()
                        .name(it.getName())
                        .englishName(it.getEnglishName())
                        .category(it.getCategory())
                        .price(it.getPrice())
                        .receipt(receipt)
                        .build();
                receipt.getItems().add(newItem);
            }
        }

        // Remove items not present in incoming list
        List<Item> toRemove = receipt.getItems().stream()
                .filter(i -> i.getId() != null && !keepIds.contains(i.getId()))
                .collect(Collectors.toList());

        for (Item r : toRemove) {
            receipt.getItems().remove(r);
            itemRepository.deleteById(r.getId());
        }

        Receipt saved = receiptRepository.save(receipt);
        log.info("Receipt updated with ID: {}", saved.getId());
        return saved;
    }

    @Transactional
    public void deleteReceipt(Long id) {
        log.info("Deleting receipt with ID: {}", id);
        if (!receiptRepository.existsById(id)) {
            throw new RuntimeException("Receipt not found with ID: " + id);
        }
        receiptRepository.deleteById(id);
        log.info("Receipt successfully deleted with ID: {}", id);
    }
}

