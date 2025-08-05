package com.codeecom.ecomalirio2.dto;


import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class ProductDto {
    private Long id;

    private String name;

    private Long price;

    private String description;

    private  byte[] byteImg;

    private Long categoryId;

    private MultipartFile img;

    private String categoryName;

    private String imgBase64;

    private List<DiscountDto> discounts;


}
