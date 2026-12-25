package io.github.perovalexey.spendtracker.client;

import io.github.perovalexey.spendtracker.dto.ReceiptDataDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ReceiptParserClient {

    private final WebClient webClient;
    private final String parserServiceUrl;

    public ReceiptParserClient(WebClient webClient, @Value("${receipt.parser.url}") String parserServiceUrl) {
        this.webClient = webClient;
        this.parserServiceUrl = parserServiceUrl;
    }

    public ReceiptDataDTO parse(MultipartFile file) {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", file.getResource());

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

        return receiptData;
    }

}
