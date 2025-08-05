package com.codeecom.ecomalirio2.entity;

import com.codeecom.ecomalirio2.dto.ProductDto;
import com.codeecom.ecomalirio2.dto.DiscountDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Data
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    private String name;

    private Long price;

    @Lob
    private String description;

    @Lob
    @Column(columnDefinition = "longblob")
    private  byte[] img;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private Category category;

    // ✅ CAMBIO REALIZADO AQUÍ: FetchType.EAGER
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Discount> discounts;

    public ProductDto getDto() {
        ProductDto productDto = new ProductDto();
        productDto.setId(id);
        productDto.setName(name);
        productDto.setPrice(price);
        productDto.setDescription(description);
        productDto.setByteImg(img);
        productDto.setCategoryId(category.getId());
        productDto.setCategoryName(category.getName());
        if (img != null) {
            productDto.setImgBase64(Base64.getEncoder().encodeToString(img));
        }

        // Mapear la lista de descuentos de la entidad a DTOs
        if (this.discounts != null) {
            productDto.setDiscounts(this.discounts.stream()
                    .map(discount -> {
                        DiscountDto dto = new DiscountDto();
                        dto.setId(discount.getId());
                        dto.setMinQuantity(discount.getMinQuantity());
                        dto.setMaxQuantity(discount.getMaxQuantity());
                        dto.setDiscountPercentage(discount.getDiscountPercentage());
                        dto.setProductId(this.id);
                        return dto;
                    })
                    .collect(Collectors.toList()));
        }

        return productDto;
    }
}