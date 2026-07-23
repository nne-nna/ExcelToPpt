package com.cwg.exceltoppt.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    private String name;
    private String category;
    private Double price;
    private Integer stock;
    private String description;
}
