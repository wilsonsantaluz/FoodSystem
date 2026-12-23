package br.com.foodsystem;

import br.com.foodsystem.catalog.CatalogService;
import br.com.foodsystem.sales.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FoodSystemTest {
    @Autowired CatalogService catalog;
    @Autowired CheckoutService checkout;

    @Test void catalogAndCheckoutArePersistentAndIdempotent() {
        var category = catalog.addCategory("Bebidas");
        var product = catalog.save(new CatalogService.ProductInput(null, " ref01 ", "Suco", category.id(), "UN", "850", true, true, null));
        assertEquals("REF01", product.code());
        assertThrows(IllegalArgumentException.class, () -> catalog.save(new CatalogService.ProductInput(null, "ref01", "Duplicado", category.id(), "UN", "100", true, true, null)));
        var command = new CheckoutService.CheckoutInput(UUID.randomUUID(), Sale.PaymentMethod.CASH, "2000", "1700", List.of(new CheckoutService.ItemInput(product.id(), 2)));
        var receipt = checkout.checkout(command);
        assertEquals("1700", receipt.totalCents());
        assertEquals("300", receipt.changeCents());
        assertEquals(receipt.id(), checkout.checkout(command).id());
        assertThrows(IllegalArgumentException.class, () -> checkout.checkout(new CheckoutService.CheckoutInput(command.requestId(), Sale.PaymentMethod.PIX, "1700", "1700", command.items())));
        catalog.setVisibility(product.id(), false, product.version());
        assertThrows(IllegalArgumentException.class, () -> checkout.checkout(new CheckoutService.CheckoutInput(UUID.randomUUID(), Sale.PaymentMethod.PIX, "1700", "1700", command.items())));
    }
}
