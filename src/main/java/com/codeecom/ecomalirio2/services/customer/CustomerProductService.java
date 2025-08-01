package com.codeecom.ecomalirio2.services.customer;

import com.codeecom.ecomalirio2.dto.ProductDto;


import java.util.List;

public interface CustomerProductService  {

    List<ProductDto> searchProductByTitle(String title);
    List<ProductDto> getAllProducts();
}
