package com.crumbandcream.cakeshop.repository;
import com.crumbandcream.cakeshop.model.Product;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("select p from Product p join fetch p.category where p.available = true and (:category is null or p.category.slug = :category) and (:search is null or lower(p.name) like lower(concat('%', :search, '%')) or lower(p.description) like lower(concat('%', :search, '%')))")
    List<Product> findStoreProducts(@Param("category") String category, @Param("search") String search);
    @Query("select p from Product p join fetch p.category") List<Product> findAllWithCategory();
    @Query("select p from Product p join fetch p.category where p.id = :id") Optional<Product> findWithCategoryById(@Param("id") Long id);
    boolean existsBySlug(String slug);
}
