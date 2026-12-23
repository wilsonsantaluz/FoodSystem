package br.com.foodsystem.shared;

import br.com.foodsystem.catalog.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@Profile("demo")
public class DemoData {
    @Bean CommandLineRunner demo(CatalogService catalog) {
        return args -> {
            if (!catalog.categories().isEmpty()) return;
            var meals = catalog.addCategory("Pratos");
            var drinks = catalog.addCategory("Bebidas");
            var desserts = catalog.addCategory("Sobremesas");
            catalog.save(new CatalogService.ProductInput(null, "P001", "Hambúrguer artesanal", meals.id(), "UN", "2890", true, true, null));
            catalog.save(new CatalogService.ProductInput(null, "P002", "Batata rústica", meals.id(), "UN", "1890", true, true, null));
            catalog.save(new CatalogService.ProductInput(null, "B001", "Suco de laranja", drinks.id(), "UN", "990", true, true, null));
            catalog.save(new CatalogService.ProductInput(null, "S001", "Brownie", desserts.id(), "UN", "1490", true, true, null));
        };
    }
}
