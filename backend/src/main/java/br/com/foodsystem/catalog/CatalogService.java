package br.com.foodsystem.catalog;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class CatalogService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    public CatalogService(ProductRepository products, CategoryRepository categories) {
        this.products = products; this.categories = categories;
    }
    public record CategoryView(UUID id, String name) {}
    public record ProductView(UUID id, String code, String name, UUID categoryId, String category, String unit, String priceCents, boolean active, boolean visible, String version) {
        public static ProductView from(Product p) {
            return new ProductView(p.getId(), p.getCode(), p.getName(), p.getCategory().getId(), p.getCategory().getName(), p.getUnit(), Long.toString(p.getPriceCents()), p.isActive(), p.isVisible(), Long.toString(p.getVersion()));
        }
    }
    public record ProductInput(UUID id, String code, String name, UUID categoryId, String unit, String priceCents, boolean active, boolean visible, String version) {}
    public record ProductPage(List<ProductView> items, int totalPages, String totalItems) {}
    @Transactional(readOnly = true)
    public List<CategoryView> categories() {
        return categories.findAll(Sort.by("name")).stream().map(c -> new CategoryView(c.getId(), c.getName())).toList();
    }
    @Transactional
    public CategoryView addCategory(String name) {
        if (name == null || categories.existsByNameIgnoreCase(name.strip())) throw new IllegalArgumentException("Categoria já existe ou é inválida.");
        var category = categories.saveAndFlush(new Category(name));
        return new CategoryView(category.getId(), category.getName());
    }
    @Transactional(readOnly = true)
    public ProductPage products(String search, int page, int size, boolean menuOnly) {
        var request = PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100)), Sort.by("name", "id"));
        var result = menuOnly ? products.findByActiveTrueAndVisibleTrue(request) : products.search(search == null ? "" : search.strip(), request);
        return new ProductPage(result.map(ProductView::from).getContent(), result.getTotalPages(), Long.toString(result.getTotalElements()));
    }
    @Transactional
    public ProductView save(ProductInput input) {
        var category = categories.findById(input.categoryId()).orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));
        var code = Product.normalizeCode(input.code());
        products.findByCode(code).filter(p -> !p.getId().equals(input.id())).ifPresent(p -> { throw new IllegalArgumentException("Código de produto já cadastrado."); });
        long amount = Long.parseLong(input.priceCents());
        Product product;
        if (input.id() == null) product = new Product(code, input.name(), category, input.unit(), amount, input.active(), input.visible());
        else {
            product = products.findById(input.id()).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
            checkVersion(product, input.version());
            product.edit(code, input.name(), category, input.unit(), amount, input.active(), input.visible());
        }
        return ProductView.from(products.saveAndFlush(product));
    }
    @Transactional
    public ProductView setVisibility(UUID productId, boolean visible, String version) {
        var product = products.findById(productId).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
        checkVersion(product, version);
        product.setVisible(visible);
        return ProductView.from(products.saveAndFlush(product));
    }
    private static void checkVersion(Product product, String version) {
        if (version == null || !Long.toString(product.getVersion()).equals(version))
            throw new IllegalArgumentException("Cadastro alterado por outro operador. Atualize a tela.");
    }
}
