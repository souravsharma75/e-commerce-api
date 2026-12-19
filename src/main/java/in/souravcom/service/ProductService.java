package in.souravcom.service;

import in.souravcom.dto.*;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest productRequest);
    ProductResponse getProductById(Long id);
    List<ProductResponse> getAllProducts();
    ProductResponse updateProduct(Long id, ProductRequest productRequest);
    ProductResponse patchProduct(Long id, ProductPatchRequest patchRequest);
    void deleteProduct(Long id);
    PageResponse<ProductResponse> searchProducts(String name, Long categoryId, Pageable pageable);
}
