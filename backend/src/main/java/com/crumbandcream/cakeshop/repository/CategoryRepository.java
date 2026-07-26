package com.crumbandcream.cakeshop.repository;
import com.crumbandcream.cakeshop.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CategoryRepository extends JpaRepository<Category, Long> { Optional<Category> findBySlug(String slug); }
