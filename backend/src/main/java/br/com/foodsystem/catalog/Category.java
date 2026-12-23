package br.com.foodsystem.catalog;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "categories")
public class Category {
    @Id private UUID id;
    @Column(nullable = false, length = 80, unique = true) private String name;
    protected Category() {}
    public Category(String name) {
        if (name == null || name.isBlank() || name.strip().length() > 80)
            throw new IllegalArgumentException("Nome da categoria inválido.");
        this.id = UUID.randomUUID(); this.name = name.strip();
    }
    public UUID getId() { return id; }
    public String getName() { return name; }
}
