package org.example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.example.entity.Category;

@Data
public class ItemDTO {
    @JsonProperty("name")
    private String name;

    @JsonProperty("english_name")
    private String englishName;

    @JsonProperty("category")
    private Category category;

    @JsonProperty("price")
    private Double price;
}

