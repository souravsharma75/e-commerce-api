package in.souravcom.service;

import in.souravcom.dto.CategoryRequest;
import in.souravcom.dto.CategoryResponse;
import in.souravcom.entity.Category;
import in.souravcom.exception.CategoryAlreadyExistsException;
import in.souravcom.exception.CategoryInUseException;
import in.souravcom.exception.CategoryNotFoundException;
import in.souravcom.repository.CategoryRepository;
import in.souravcom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest categoryRequest) {
        String name = categoryRequest.name().trim();
        if (categoryRepository.existsByNameIgnoreCase((name))) {
            throw new CategoryAlreadyExistsException("Category already exists with name: " + name);
        }
        Category category = new Category();
        category.setName(name);
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse getCategory(Long id) {
        return CategoryResponse.from(findCategoryOrThrow(id));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest) {
        Category category = findCategoryOrThrow(id);
        String name = categoryRequest.name().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new CategoryAlreadyExistsException("Category already exists with name: " + name);
        }
        category.setName(name);
        return CategoryResponse.from(category);
    }

    @Override
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = findCategoryOrThrow(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new CategoryInUseException("Cannot delete category with id: " + id + " because it has associated products.");
        }
        categoryRepository.delete(category);
    }

    private Category findCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + id));
    }
}