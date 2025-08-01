package com.codeecom.ecomalirio2.services.admin.category;

import com.codeecom.ecomalirio2.dto.CategoryDto;
import com.codeecom.ecomalirio2.entity.Category;
import com.codeecom.ecomalirio2.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService{

    private final CategoryRepository categoryRepository;

    @Override
    public Category createCategory(CategoryDto categoryDto){
        Category category = new Category();
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());

        return categoryRepository.save(category);
    }
}