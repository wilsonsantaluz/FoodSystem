package br.com.foodsystem.catalog;

import jakarta.persistence.*;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {
    @Id private UUID id;
    @Column(nullable = false, unique = true, length = 30) private String code;
    @Column(nullable = false, length = 160) private String name;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "category_id") private Category category;
    @Column(nullable = false, length = 12) private String unit;
    @Column(nullable = false) private long priceCents;
    private boolean active;
    private boolean visible;
    @Version private long version;
    protected Product() {}
    public Product(String code, String name, Category category, String unit, long priceCents, boolean active, boolean visible) {
        id = UUID.randomUUID(); edit(code, name, category, unit, priceCents, active, visible);
    }
    public void edit(String code, String name, Category category, String unit, long priceCents, boolean active, boolean visible) {
        this.code = normalizeCode(code);
        this.name = required(name, 160, "Descrição");
        this.category = java.util.Objects.requireNonNull(category);
        this.unit = required(unit, 12, "Unidade").toUpperCase(Locale.ROOT);
        if (priceCents < 0 || priceCents > 100_000_000L) throw new IllegalArgumentException("Preço inválido.");
        this.priceCents = priceCents; this.active = active; this.visible = visible;
    }
    public static String normalizeCode(String value) { return required(value, 30, "Código").toUpperCase(Locale.ROOT); }
    static String required(String value, int max, String field) {
        if (value == null || value.isBlank() || value.strip().length() > max || value.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException(field + " inválido.");
        return value.strip();
    }
    public void setVisible(boolean visible) { this.visible = visible; }
    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public String getUnit() { return unit; }
    public long getPriceCents() { return priceCents; }
    public boolean isActive() { return active; }
    public boolean isVisible() { return visible; }
    public long getVersion() { return version; }
}
