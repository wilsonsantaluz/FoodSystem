package br.com.foodsystem.menu;

import br.com.foodsystem.catalog.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.*;
import java.util.UUID;

@Controller
public class MenuController {
    private final CatalogService catalog;
    public MenuController(CatalogService catalog) { this.catalog = catalog; }
    @QueryMapping public Object menu(@Argument int page, @Argument int size) { return catalog.products("", page, size, true); }
    @MutationMapping public Object setMenuVisibility(@Argument UUID productId, @Argument boolean visible, @Argument String version) { return catalog.setVisibility(productId, visible, version); }
}
