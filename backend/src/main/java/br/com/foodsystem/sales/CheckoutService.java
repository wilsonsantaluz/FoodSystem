package br.com.foodsystem.sales;

import br.com.foodsystem.catalog.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class CheckoutService {
    private final ProductRepository products;
    private final SaleRepository sales;
    private final TransactionTemplate transactions;
    public CheckoutService(ProductRepository products, SaleRepository sales, TransactionTemplate transactions) {
        this.products = products; this.sales = sales; this.transactions = transactions;
    }
    public record ItemInput(UUID productId, int quantity) {}
    public record CheckoutInput(UUID requestId, Sale.PaymentMethod method, String receivedCents, String expectedTotalCents, List<ItemInput> items) {}
    public record Receipt(UUID id, String createdAt, String totalCents, String receivedCents, String changeCents, Sale.PaymentMethod method) {
        static Receipt from(Sale sale) { return new Receipt(sale.id, sale.createdAt.toString(), "" + sale.totalCents, "" + sale.receivedCents, "" + sale.changeCents, sale.method); }
    }
    // Single-server H2 deployment: serialize checkout attempts, including transaction commit.
    // The unique database key is a second line of defense. Revisit locking for multi-replica deployment.
    public synchronized Receipt checkout(CheckoutInput input) {
        if (input.items() == null || input.items().isEmpty() || input.items().size() > 100)
            throw new IllegalArgumentException("Informe de 1 a 100 itens.");
        var hash = hash(input);
        return transactions.execute(status -> {
            var existing = sales.findByRequestId(input.requestId());
            if (existing.isPresent()) {
                if (!existing.get().requestHash.equals(hash)) throw new IllegalArgumentException("Chave de operação reutilizada com dados diferentes.");
                return Receipt.from(existing.get());
            }
            var seen = new HashSet<UUID>();
            var items = input.items().stream().map(line -> {
                if (!seen.add(line.productId())) throw new IllegalArgumentException("Produto duplicado no pedido.");
                var product = products.findById(line.productId()).orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
                return new SaleItem(product, line.quantity());
            }).toList();
            long total = items.stream().mapToLong(SaleItem::total).reduce(0, Math::addExact);
            if (total != Long.parseLong(input.expectedTotalCents())) throw new IllegalArgumentException("O preço foi alterado. Atualize o cardápio antes de finalizar.");
            return Receipt.from(sales.saveAndFlush(new Sale(input.requestId(), hash, input.method(), Long.parseLong(input.receivedCents()), items)));
        });
    }
    private String hash(CheckoutInput input) {
        try {
            var normalized = input.method() + "|" + Long.parseLong(input.receivedCents()) + "|" + Long.parseLong(input.expectedTotalCents()) + "|" +
                input.items().stream().sorted(Comparator.comparing(ItemInput::productId)).map(i -> i.productId() + ":" + i.quantity()).toList();
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(normalized.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
