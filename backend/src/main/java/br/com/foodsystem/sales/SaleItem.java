package br.com.foodsystem.sales;

import br.com.foodsystem.catalog.Product;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "sale_items")
public class SaleItem {
    @Id UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "sale_id") Sale sale;
    @Column(nullable = false) UUID productId;
    @Column(nullable = false, length = 160) String productName;
    long unitPriceCents;
    int quantity;
    protected SaleItem() {}
    SaleItem(Product p, int quantity) {
        if (quantity < 1 || quantity > 999) throw new IllegalArgumentException("Quantidade inválida.");
        if (!p.isActive() || !p.isVisible()) throw new IllegalArgumentException("Produto indisponível: " + p.getName());
        id = UUID.randomUUID(); productId = p.getId(); productName = p.getName();
        unitPriceCents = p.getPriceCents(); this.quantity = quantity;
    }
    long total() { return Math.multiplyExact(unitPriceCents, quantity); }
}
