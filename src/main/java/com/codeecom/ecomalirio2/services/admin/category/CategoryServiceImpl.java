package com.codeecom.ecomalirio2.services.admin.category;


import com.codeecom.ecomalirio2.dto.CategoryDto;
import com.codeecom.ecomalirio2.entity.Category;
import com.codeecom.ecomalirio2.entity.Product;
import com.codeecom.ecomalirio2.repository.CategoryRepository;
import com.codeecom.ecomalirio2.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor

public class CategoryServiceImpl implements CategoryService{


    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;


    public Category createcategory(CategoryDto categoryDto){

        Category category = new Category();
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());



        return categoryRepository.save(category);


    }

    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

}
