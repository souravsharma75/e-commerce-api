package in.souravcom.repository;

import in.souravcom.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = "category")
    @Query("""
    SELECT p from Product p
    WHERE (:name is NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))
    AND (:categoryId is NULL OR p.category.id = :categoryId)
""")
    Page<Product> searchProducts(@Param("name") String name,
                                 @Param("categoryId") Long categoryId,
                                 Pageable pageable);

    boolean existsByCategoryId(Long categoryId);

    @Override
    @EntityGraph(attributePaths = "category")
    List<Product> findAll();
}