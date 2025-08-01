package com.codeecom.ecomalirio2.services.admin.category;

import com.codeecom.ecomalirio2.dto.CategoryDto;
import com.codeecom.ecomalirio2.entity.Category;

import java.util.List;

public interface CategoryService {

    Category createcategory(CategoryDto categoryDto);

    List<Category> getAllCategories();
}
