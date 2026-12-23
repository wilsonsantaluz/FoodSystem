package br.com.foodsystem.sales;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "sales")
public class Sale {
    public enum PaymentMethod { CASH, PIX, CARD }
    @Id UUID id;
    @Column(nullable = false, unique = true) UUID requestId;
    @Column(nullable = false, length = 64) String requestHash;
    @Column(nullable = false) Instant createdAt;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) PaymentMethod method;
    long totalCents;
    long receivedCents;
    long changeCents;
    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL) List<SaleItem> items = new ArrayList<>();
    protected Sale() {}
    Sale(UUID requestId, String requestHash, PaymentMethod method, long received, List<SaleItem> items) {
        this.id = UUID.randomUUID();
        this.requestId = requestId;
        this.requestHash = requestHash;
        this.createdAt = Instant.now();
        this.method = Objects.requireNonNull(method);
        if (items.isEmpty()) throw new IllegalArgumentException("Informe ao menos um item.");
        for (var item : items) {
            totalCents = Math.addExact(totalCents, item.total());
            item.sale = this;
            this.items.add(item);
        }
        if (method == PaymentMethod.CASH ? received < totalCents : received != totalCents)
            throw new IllegalArgumentException("Valor recebido incompatível com o total.");
        receivedCents = received;
        changeCents = Math.subtractExact(received, totalCents);
    }
}
