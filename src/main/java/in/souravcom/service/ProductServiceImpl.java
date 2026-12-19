package in.souravcom.service;

import in.souravcom.dto.*;
import in.souravcom.entity.Category;
import in.souravcom.entity.Product;
import in.souravcom.exception.CategoryNotFoundException;
import in.souravcom.exception.ProductNotFoundException;
import in.souravcom.repository.CategoryRepository;
import in.souravcom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        applyRequest(product, productRequest);
        return ProductResponse.from(productRepository.save(product));
    }

    @Override
    public ProductResponse getProductById(Long id) {
        return ProductResponse.from(findProductOrThrow(id));
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
        Product product = findProductOrThrow(id);
        applyRequest(product, productRequest);
        Product saved = productRepository.saveAndFlush(product);
        return ProductResponse.from(saved);
    }

    @Override
    @Transactional
    public ProductResponse patchProduct(Long id, ProductPatchRequest patchRequest) {
        Product product = findProductOrThrow(id);
        if (patchRequest.name() != null) {
            product.setName(patchRequest.name());
        }
        if (patchRequest.description() != null) {
            product.setDescription(patchRequest.description());
        }
        if (patchRequest.unitPrice() != null) {
            product.setUnitPrice(patchRequest.unitPrice());
        }
        if (patchRequest.imageUrl() != null) {
            product.setImageUrl(patchRequest.imageUrl());
        }
        if (patchRequest.active() != null) {
            product.setActive(patchRequest.active());
        }
        if (patchRequest.unitsInStock() != null) {
            product.setUnitsInStock(patchRequest.unitsInStock());
        }
        if (patchRequest.categoryId() != null) {
            product.setCategory(findCategoryOrThrow(patchRequest.categoryId()));
        }
        Product saved = productRepository.saveAndFlush(product);
        return ProductResponse.from(saved);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProductOrThrow(id);
        productRepository.delete(product);
    }

    @Override
    public PageResponse<ProductResponse> searchProducts(String name, Long categoryId, Pageable pageable) {
        String keyword = (name==null || name.isBlank()) ? null : name.trim();
        Page<Product> page = productRepository.searchProducts(keyword, categoryId, pageable);
        return PageResponse.from(page.map(ProductResponse::from));
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: "+id));
    }

    private Category findCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: "+id));
    }

    private void applyRequest(Product product, ProductRequest productRequest) {
        product.setName(productRequest.name());
        product.setDescription(productRequest.description());
        product.setUnitPrice(productRequest.unitPrice());
        product.setImageUrl(productRequest.imageUrl());
        product.setActive(productRequest.active());
        product.setUnitsInStock(productRequest.unitsInStock());
        product.setCategory(findCategoryOrThrow(productRequest.categoryId()));
    }
}