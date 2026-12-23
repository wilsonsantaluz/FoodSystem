package br.com.foodsystem.catalog;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findByCode(String code);
    @EntityGraph(attributePaths = "category")
    @Query("select p from Product p where lower(p.name) like lower(concat('%', :search, '%')) or lower(p.code) like lower(concat('%', :search, '%'))")
    Page<Product> search(@Param("search") String search, Pageable pageable);
    @EntityGraph(attributePaths = "category")
    Page<Product> findByActiveTrueAndVisibleTrue(Pageable pageable);
}
