package com.codeecom.ecomalirio2.services.discount;

import com.codeecom.ecomalirio2.dto.DiscountDto;
import com.codeecom.ecomalirio2.entity.Discount;
import com.codeecom.ecomalirio2.entity.Product;
import com.codeecom.ecomalirio2.exceptions.ValidationException;
import com.codeecom.ecomalirio2.repository.DiscountRepository;
import com.codeecom.ecomalirio2.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiscountServices {

    private final DiscountRepository discountRepository;
    private final ProductRepository productRepository;

    public DiscountDto addDiscount(DiscountDto discountDto) {
        // ✅ Validaciones antes de guardar
        if (discountDto.getMinQuantity() > discountDto.getMaxQuantity()) {
            throw new ValidationException("La cantidad mínima no puede ser mayor que la máxima.");
        }
        if (discountDto.getDiscountPercentage() < 0 || discountDto.getDiscountPercentage() > 100) {
            throw new ValidationException("El porcentaje de descuento debe estar entre 0 y 100.");
        }

        Product product = productRepository.findById(discountDto.getProductId())
                .orElseThrow(() -> new ValidationException("Producto no encontrado"));

        Discount discount = new Discount();
        discount.setMinQuantity(discountDto.getMinQuantity());
        discount.setMaxQuantity(discountDto.getMaxQuantity());
        discount.setDiscountPercentage(discountDto.getDiscountPercentage());
        discount.setProduct(product);

        Discount savedDiscount = discountRepository.save(discount);
        return convertToDto(savedDiscount);
    }

    public List<DiscountDto> getDiscountsByProductId(Long productId) {
        // ✅ Consulta optimizada desde el repositorio
        List<Discount> discounts = discountRepository.findByProductId(productId);
        return discounts.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public void deleteDiscount(Long discountId) {
        if (!discountRepository.existsById(discountId)) {
            throw new ValidationException("Descuento no encontrado para eliminar.");
        }
        discountRepository.deleteById(discountId);
    }

    private DiscountDto convertToDto(Discount discount) {
        DiscountDto dto = new DiscountDto();
        dto.setId(discount.getId());
        dto.setMinQuantity(discount.getMinQuantity());
        dto.setMaxQuantity(discount.getMaxQuantity());
        dto.setDiscountPercentage(discount.getDiscountPercentage());
        dto.setProductId(discount.getProduct().getId());
        return dto;
    }
}

