package in.souravcom.service;

import in.souravcom.dto.CategoryRequest;
import in.souravcom.dto.CategoryResponse;
import java.util.List;

public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest categoryRequest);
    CategoryResponse getCategory(Long id);
    CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest);
    List<CategoryResponse> getAllCategories();
    void deleteCategory(Long id);
}
