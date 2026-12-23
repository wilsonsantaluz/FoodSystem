package br.com.foodsystem.sales;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface SaleRepository extends JpaRepository<Sale, UUID> {
    Optional<Sale> findByRequestId(UUID requestId);
}
