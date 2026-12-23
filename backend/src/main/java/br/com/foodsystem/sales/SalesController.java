package br.com.foodsystem.sales;

import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.*;

@Controller
public class SalesController {
    private final CheckoutService checkout;
    public SalesController(CheckoutService checkout) { this.checkout = checkout; }
    @MutationMapping public Object checkout(@Argument CheckoutService.CheckoutInput input) { return checkout.checkout(input); }
}
