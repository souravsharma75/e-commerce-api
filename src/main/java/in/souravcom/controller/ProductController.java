package in.souravcom.controller;

import in.souravcom.dto.PageResponse;
import in.souravcom.dto.ProductPatchRequest;
import in.souravcom.dto.ProductRequest;
import in.souravcom.dto.ProductResponse;
import in.souravcom.payload.ApiResponse;
import in.souravcom.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name="Products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "Create a new product")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        ProductResponse productResponse = productService.createProduct(productRequest);
         URI location =ServletUriComponentsBuilder.fromCurrentRequest()
                 .path("/{id}")
                 .buildAndExpand(productResponse.id())
                 .toUri();
         return ResponseEntity.created(location).body(ApiResponse.success(
                 "Product created", productResponse));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product fetched", productService.getProductById(id)));
    }

    @GetMapping
    @Operation(summary = "Get all products")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
        return ResponseEntity.ok(ApiResponse.success(
                "Products fetched", productService.getAllProducts()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product by ID")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest productRequest) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product updated successfully", productService.updateProduct(id, productRequest)));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Patch product by ID")
    public ResponseEntity<ApiResponse<ProductResponse>> patchProduct(@PathVariable Long id, @Valid @RequestBody ProductPatchRequest productPatchRequest) {
        return ResponseEntity.ok(ApiResponse.success(
                "Product patched successfully", productService.patchProduct(id, productPatchRequest)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product by ID")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search products by name and category ID with pagination")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        return ResponseEntity.ok(ApiResponse.success(
                "Products fetched successfully",
                productService.searchProducts(name, categoryId, pageable)));
    }
}