package br.com.foodsystem.catalog;

import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.*;
import java.util.UUID;

@Controller
public class CatalogController {
    private final CatalogService service;
    public CatalogController(CatalogService service) { this.service = service; }
    @QueryMapping public Object categories() { return service.categories(); }
    @QueryMapping public Object products(@Argument String search, @Argument int page, @Argument int size) { return service.products(search, page, size, false); }
    @MutationMapping public Object createCategory(@Argument String name) { return service.addCategory(name); }
    @MutationMapping public Object saveProduct(@Argument CatalogService.ProductInput input) { return service.save(input); }
}
