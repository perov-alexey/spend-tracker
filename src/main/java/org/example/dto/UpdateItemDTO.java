package org.example.dto;

import lombok.Data;
import org.example.entity.Category;

@Data
public class UpdateItemDTO {
    private Long id; // existing item id, optional for new items
    private String name;
    private String englishName;
    private Category category;
    private Double price;
}

