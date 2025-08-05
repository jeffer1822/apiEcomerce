package com.codeecom.ecomalirio2.services.admin.product;

import com.codeecom.ecomalirio2.dto.ProductDto;
import com.codeecom.ecomalirio2.dto.DiscountDto; // Importar DiscountDto
import com.codeecom.ecomalirio2.entity.Category;
import com.codeecom.ecomalirio2.entity.Product;
import com.codeecom.ecomalirio2.entity.Discount; // Importar Discount
import com.codeecom.ecomalirio2.repository.CategoryRepository;
import com.codeecom.ecomalirio2.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList; // Importar ArrayList
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminProductServiceImpl implements AdminProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override // Asegúrate de que este método implementa la interfaz
    public ProductDto addProduct(ProductDto productDto) throws IOException {
        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setImg(productDto.getImg().getBytes());

        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada")); // Mejorar el manejo de errores

        product.setCategory(category);

        // ✅ CAMBIO CLAVE AQUÍ: Mapear y asignar los descuentos del DTO a la entidad Product
        if (productDto.getDiscounts() != null && !productDto.getDiscounts().isEmpty()) {
            List<Discount> discounts = productDto.getDiscounts().stream()
                    .map(discountDto -> {
                        Discount discount = new Discount();
                        discount.setMinQuantity(discountDto.getMinQuantity());
                        discount.setMaxQuantity(discountDto.getMaxQuantity());
                        discount.setDiscountPercentage(discountDto.getDiscountPercentage());
                        discount.setProduct(product); // Establecer la referencia al producto
                        return discount;
                    })
                    .collect(Collectors.toList());
            product.setDiscounts(discounts);
        } else {
            // Si no hay descuentos, inicializar la lista para evitar NullPointerException
            product.setDiscounts(new ArrayList<>());
        }

        Product savedProduct = productRepository.save(product);

        return savedProduct.getDto();
    }

    @Override
    public List<ProductDto> getAllProducts(){
        List<Product> products = productRepository.findAll();
        return  products.stream().map(Product::getDto ).collect(Collectors.toList());
    }

    @Override
    public List<ProductDto> getAllProductByName(String name){
        List<Product> products = productRepository.findAllByNameContaining(name);
        return  products.stream().map(Product::getDto ).collect(Collectors.toList());
    }

    @Override
    public boolean deleteProduct(Long id){
        Optional<Product> optionalProduct = productRepository.findById(id);
        if(optionalProduct.isPresent()){
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }
}