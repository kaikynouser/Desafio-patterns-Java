package org.example;// ============================================================================
// SISTEMA DE LOJA ONLINE - DEMONSTRAÇÃO DE PADRÕES DE PROJETO
// ============================================================================

import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// ============================================================================
// 1. PADRÃO SINGLETON - Gerenciador de Configurações
// ============================================================================

class ConfigurationManager {
    private static ConfigurationManager instance;
    private final Map<String, String> configurations;

    private ConfigurationManager() {
        configurations = new HashMap<>();
        loadDefaultConfigurations();
    }

    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }

    private void loadDefaultConfigurations() {
        configurations.put("MAX_ITEMS_PER_ORDER", "50");
        configurations.put("SHIPPING_COST", "10.00");
        configurations.put("FREE_SHIPPING_THRESHOLD", "100.00");
        configurations.put("TAX_RATE", "0.08");
    }

    public String getConfiguration(String key) {
        return configurations.get(key);
    }

    public BigDecimal getConfigurationAsBigDecimal(String key) {
        return new BigDecimal(configurations.get(key));
    }
}

// ============================================================================
// 2. PADRÃO BUILDER - Construção de Produtos
// ============================================================================

class Product {
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private int stockQuantity;
    private List<String> tags;
    private boolean isDigital;

    private Product(ProductBuilder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.description = builder.description;
        this.price = builder.price;
        this.category = builder.category;
        this.stockQuantity = builder.stockQuantity;
        this.tags = builder.tags;
        this.isDigital = builder.isDigital;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getCategory() { return category; }
    public int getStockQuantity() { return stockQuantity; }
    public List<String> getTags() { return tags; }
    public boolean isDigital() { return isDigital; }

    public void decreaseStock(int quantity) {
        this.stockQuantity = Math.max(0, this.stockQuantity - quantity);
    }

    public static class ProductBuilder {
        private String id;
        private String name;
        private String description;
        private BigDecimal price;
        private String category;
        private int stockQuantity;
        private List<String> tags = new ArrayList<>();
        private boolean isDigital = false;

        public ProductBuilder setId(String id) {
            this.id = id;
            return this;
        }

        public ProductBuilder setName(String name) {
            this.name = name;
            return this;
        }

        public ProductBuilder setDescription(String description) {
            this.description = description;
            return this;
        }

        public ProductBuilder setPrice(BigDecimal price) {
            this.price = price;
            return this;
        }

        public ProductBuilder setCategory(String category) {
            this.category = category;
            return this;
        }

        public ProductBuilder setStockQuantity(int stockQuantity) {
            this.stockQuantity = stockQuantity;
            return this;
        }

        public ProductBuilder addTag(String tag) {
            this.tags.add(tag);
            return this;
        }

        public ProductBuilder setDigital(boolean isDigital) {
            this.isDigital = isDigital;
            return this;
        }

        public Product build() {
            return new Product(this);
        }
    }

    @Override
    public String toString() {
        return String.format("%s - %s ($%.2f) [Stock: %d]",
                id, name, price, stockQuantity);
    }
}

// ============================================================================
// 3. PADRÃO FACTORY - Criação de Diferentes Tipos de Desconto
// ============================================================================

abstract class Discount {
    protected String description;

    public abstract BigDecimal calculateDiscount(BigDecimal amount);
    public String getDescription() { return description; }
}

class PercentageDiscount extends Discount {
    private BigDecimal percentage;

    public PercentageDiscount(BigDecimal percentage) {
        this.percentage = percentage;
        this.description = String.format("%.0f%% de desconto", percentage.multiply(new BigDecimal("100")));
    }

    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return amount.multiply(percentage);
    }
}

class FixedAmountDiscount extends Discount {
    private BigDecimal amount;

    public FixedAmountDiscount(BigDecimal amount) {
        this.amount = amount;
        this.description = String.format("$%.2f de desconto fixo", amount);
    }

    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return amount.compareTo(this.amount) >= 0 ? this.amount : BigDecimal.ZERO;
    }
}

class DiscountFactory {
    public static Discount createPercentageDiscount(double percentage) {
        return new PercentageDiscount(new BigDecimal(percentage));
    }

    public static Discount createFixedAmountDiscount(double amount) {
        return new FixedAmountDiscount(new BigDecimal(amount));
    }
}

// ============================================================================
// 4. PADRÃO STRATEGY - Diferentes Estratégias de Frete
// ============================================================================

interface ShippingStrategy {
    BigDecimal calculateShipping(BigDecimal orderTotal, boolean isDigital);
    String getShippingMethod();
}

class StandardShipping implements ShippingStrategy {
    @Override
    public BigDecimal calculateShipping(BigDecimal orderTotal, boolean isDigital) {
        if (isDigital) return BigDecimal.ZERO;

        ConfigurationManager config = ConfigurationManager.getInstance();
        BigDecimal shippingCost = config.getConfigurationAsBigDecimal("SHIPPING_COST");
        BigDecimal freeShippingThreshold = config.getConfigurationAsBigDecimal("FREE_SHIPPING_THRESHOLD");

        return orderTotal.compareTo(freeShippingThreshold) >= 0 ? BigDecimal.ZERO : shippingCost;
    }

    @Override
    public String getShippingMethod() {
        return "Frete Padrão (5-7 dias úteis)";
    }
}

class ExpressShipping implements ShippingStrategy {
    @Override
    public BigDecimal calculateShipping(BigDecimal orderTotal, boolean isDigital) {
        if (isDigital) return BigDecimal.ZERO;
        return new BigDecimal("25.00");
    }

    @Override
    public String getShippingMethod() {
        return "Frete Expresso (1-2 dias úteis)";
    }
}

class DigitalDelivery implements ShippingStrategy {
    @Override
    public BigDecimal calculateShipping(BigDecimal orderTotal, boolean isDigital) {
        return BigDecimal.ZERO;
    }

    @Override
    public String getShippingMethod() {
        return "Entrega Digital (Imediata)";
    }
}

// ============================================================================
// 5. PADRÃO OBSERVER - Sistema de Notificações
// ============================================================================

interface OrderObserver {
    void update(Order order, String event);
}

class EmailNotificationService implements OrderObserver {
    @Override
    public void update(Order order, String event) {
        System.out.println("📧 Email enviado: " + event + " para pedido " + order.getId());
    }
}

class SMSNotificationService implements OrderObserver {
    @Override
    public void update(Order order, String event) {
        System.out.println("📱 SMS enviado: " + event + " para pedido " + order.getId());
    }
}

class InventoryService implements OrderObserver {
    @Override
    public void update(Order order, String event) {
        if ("ORDER_CONFIRMED".equals(event)) {
            System.out.println("📦 Estoque atualizado para pedido " + order.getId());
            // Aqui reduziríamos o estoque dos produtos
        }
    }
}

// ============================================================================
// 6. PADRÃO STATE - Estados do Pedido
// ============================================================================

interface OrderState {
    void process(Order order);
    void cancel(Order order);
    String getStateName();
}

class PendingState implements OrderState {
    @Override
    public void process(Order order) {
        System.out.println("✅ Pedido confirmado!");
        order.setState(new ConfirmedState());
        order.notifyObservers("ORDER_CONFIRMED");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("❌ Pedido cancelado.");
        order.setState(new CancelledState());
        order.notifyObservers("ORDER_CANCELLED");
    }

    @Override
    public String getStateName() {
        return "PENDENTE";
    }
}

class ConfirmedState implements OrderState {
    @Override
    public void process(Order order) {
        System.out.println("📦 Pedido em processamento...");
        order.setState(new ProcessingState());
        order.notifyObservers("ORDER_PROCESSING");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("❌ Pedido cancelado após confirmação.");
        order.setState(new CancelledState());
        order.notifyObservers("ORDER_CANCELLED");
    }

    @Override
    public String getStateName() {
        return "CONFIRMADO";
    }
}

class ProcessingState implements OrderState {
    @Override
    public void process(Order order) {
        System.out.println("🚚 Pedido enviado!");
        order.setState(new ShippedState());
        order.notifyObservers("ORDER_SHIPPED");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("⚠️ Não é possível cancelar pedido em processamento.");
    }

    @Override
    public String getStateName() {
        return "PROCESSANDO";
    }
}

class ShippedState implements OrderState {
    @Override
    public void process(Order order) {
        System.out.println("✅ Pedido entregue!");
        order.setState(new DeliveredState());
        order.notifyObservers("ORDER_DELIVERED");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("⚠️ Pedido já foi enviado. Entre em contato com o suporte.");
    }

    @Override
    public String getStateName() {
        return "ENVIADO";
    }
}

class DeliveredState implements OrderState {
    @Override
    public void process(Order order) {
        System.out.println("ℹ️ Pedido já foi entregue.");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("⚠️ Pedido já foi entregue. Para devoluções, entre em contato com o suporte.");
    }

    @Override
    public String getStateName() {
        return "ENTREGUE";
    }
}

class CancelledState implements OrderState {
    @Override
    public void process(Order order) {
        System.out.println("⚠️ Não é possível processar pedido cancelado.");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("ℹ️ Pedido já está cancelado.");
    }

    @Override
    public String getStateName() {
        return "CANCELADO";
    }
}

// ============================================================================
// 7. CLASSE PRINCIPAL - Order (usando múltiplos padrões)
// ============================================================================

class OrderItem {
    private final Product product;
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(new BigDecimal(quantity));
    }

    @Override
    public String toString() {
        return String.format("%dx %s = $%.2f", quantity, product.getName(), getSubtotal());
    }
}

class Order {
    private final String id;
    private final List<OrderItem> items;
    private ShippingStrategy shippingStrategy;
    private Discount discount;
    private OrderState state;
    private final LocalDateTime createdAt;
    private final List<OrderObserver> observers;

    public Order(String id) {
        this.id = id;
        this.items = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.state = new PendingState();
        this.createdAt = LocalDateTime.now();
        this.shippingStrategy = new StandardShipping();
    }

    public void addItem(Product product, int quantity) {
        if (product.getStockQuantity() >= quantity) {
            items.add(new OrderItem(product, quantity));
            product.decreaseStock(quantity);
        } else {
            System.out.println("⚠️ Estoque insuficiente para " + product.getName());
        }
    }

    public void setShippingStrategy(ShippingStrategy strategy) {
        this.shippingStrategy = strategy;
    }

    public void applyDiscount(Discount discount) {
        this.discount = discount;
    }

    public void addObserver(OrderObserver observer) {
        observers.add(observer);
    }

    public void setState(OrderState state) {
        this.state = state;
    }

    public void notifyObservers(String event) {
        for (OrderObserver observer : observers) {
            observer.update(this, event);
        }
    }

    public void processOrder() {
        state.process(this);
    }

    public void cancelOrder() {
        state.cancel(this);
    }

    public BigDecimal getSubtotal() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getDiscountAmount() {
        if (discount == null) return BigDecimal.ZERO;
        return discount.calculateDiscount(getSubtotal());
    }

    public BigDecimal getShippingCost() {
        boolean hasOnlyDigitalItems = items.stream()
                .allMatch(item -> item.getProduct().isDigital());
        return shippingStrategy.calculateShipping(getSubtotal(), hasOnlyDigitalItems);
    }

    public BigDecimal getTax() {
        ConfigurationManager config = ConfigurationManager.getInstance();
        BigDecimal taxRate = config.getConfigurationAsBigDecimal("TAX_RATE");
        BigDecimal taxableAmount = getSubtotal().subtract(getDiscountAmount());
        return taxableAmount.multiply(taxRate);
    }

    public BigDecimal getTotal() {
        return getSubtotal()
                .subtract(getDiscountAmount())
                .add(getShippingCost())
                .add(getTax());
    }

    public String getId() { return id; }
    public String getStateInfo() { return state.getStateName(); }

    public void printOrderSummary() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("RESUMO DO PEDIDO #" + id);
        System.out.println("=".repeat(50));
        System.out.println("Data: " + createdAt.toString().substring(0, 19));
        System.out.println("Status: " + getStateInfo());
        System.out.println("\nItens:");
        for (OrderItem item : items) {
            System.out.println("  " + item);
        }

        System.out.println("\nDetalhes do Pagamento:");
        System.out.printf("  Subtotal: $%.2f%n", getSubtotal());

        if (discount != null) {
            System.out.printf("  Desconto (%s): -$%.2f%n",
                    discount.getDescription(), getDiscountAmount());
        }

        System.out.printf("  Frete (%s): $%.2f%n",
                shippingStrategy.getShippingMethod(), getShippingCost());
        System.out.printf("  Imposto (8%%): $%.2f%n", getTax());
        System.out.println("  " + "-".repeat(30));
        System.out.printf("  TOTAL: $%.2f%n", getTotal());
        System.out.println("=".repeat(50));
    }
}

// ============================================================================
// 8. DEMONSTRAÇÃO PRÁTICA
// ============================================================================

public class DesignPatternsECommerceDemo {
    public static void main(String[] args) {
        System.out.println("🛍️ SISTEMA DE LOJA ONLINE - DEMONSTRAÇÃO DE PADRÕES DE PROJETO");
        System.out.println("==============================================================\n");

        // Criação de produtos usando o padrão Builder
        Product laptop = new Product.ProductBuilder()
                .setId("LAPTOP001")
                .setName("Laptop Gamer")
                .setDescription("Laptop para jogos de alta performance")
                .setPrice(new BigDecimal("1500.00"))
                .setCategory("Eletrônicos")
                .setStockQuantity(10)
                .addTag("Gaming")
                .addTag("High-Performance")
                .build();

        Product ebook = new Product.ProductBuilder()
                .setId("EBOOK001")
                .setName("Guia de Programação Java")
                .setDescription("Guia completo de programação Java")
                .setPrice(new BigDecimal("29.99"))
                .setCategory("E-books")
                .setStockQuantity(999)
                .addTag("Programming")
                .addTag("Java")
                .setDigital(true)
                .build();

        Product mouse = new Product.ProductBuilder()
                .setId("MOUSE001")
                .setName("Mouse Gaming RGB")
                .setDescription("Mouse óptico com LED RGB")
                .setPrice(new BigDecimal("79.99"))
                .setCategory("Acessórios")
                .setStockQuantity(25)
                .addTag("Gaming")
                .addTag("RGB")
                .build();

        // Criação do pedido
        Order order = new Order("ORD-2024-001");

        // Adicionando observadores (padrão Observer)
        order.addObserver(new EmailNotificationService());
        order.addObserver(new SMSNotificationService());
        order.addObserver(new InventoryService());

        // Adicionando itens ao pedido
        System.out.println("📝 Adicionando itens ao pedido...\n");
        order.addItem(laptop, 1);
        order.addItem(ebook, 2);
        order.addItem(mouse, 1);

        // Aplicando desconto usando Factory
        Discount percentageDiscount = DiscountFactory.createPercentageDiscount(0.10); // 10%
        order.applyDiscount(percentageDiscount);

        // Definindo estratégia de frete
        order.setShippingStrategy(new ExpressShipping());

        // Mostrando resumo inicial
        order.printOrderSummary();

        // Demonstrando mudanças de estado (padrão State)
        System.out.println("\n🔄 Processando pedido através dos estados...\n");

        order.processOrder(); // Pendente -> Confirmado
        System.out.println("Status atual: " + order.getStateInfo() + "\n");

        order.processOrder(); // Confirmado -> Processando
        System.out.println("Status atual: " + order.getStateInfo() + "\n");

        order.processOrder(); // Processando -> Enviado
        System.out.println("Status atual: " + order.getStateInfo() + "\n");

        order.processOrder(); // Enviado -> Entregue
        System.out.println("Status atual: " + order.getStateInfo() + "\n");

        // Tentativa de cancelar pedido já entregue
        System.out.println("🔄 Tentando cancelar pedido entregue...");
        order.cancelOrder();

        // Demonstrando Singleton - Configurações
        System.out.println("\n⚙️ Configurações do Sistema (Singleton):");
        ConfigurationManager config = ConfigurationManager.getInstance();
        System.out.println("Taxa de imposto: " + config.getConfiguration("TAX_RATE"));
        System.out.println("Limite de frete grátis: $" + config.getConfiguration("FREE_SHIPPING_THRESHOLD"));

        // Criando outro pedido com estratégia diferente
        System.out.println("\n📦 Criando segundo pedido com frete padrão...");
        Order order2 = new Order("ORD-2024-002");
        order2.addObserver(new EmailNotificationService());

        order2.addItem(ebook, 5); // Pedido apenas com produtos digitais
        order2.setShippingStrategy(new DigitalDelivery());

        Discount fixedDiscount = DiscountFactory.createFixedAmountDiscount(10.00);
        order2.applyDiscount(fixedDiscount);

        order2.printOrderSummary();

        System.out.println("\n✅ Demonstração concluída!");
        System.out.println("\n📚 Padrões demonstrados:");
        System.out.println("• Singleton: ConfigurationManager");
        System.out.println("• Builder: Construção de produtos");
        System.out.println("• Factory: Criação de diferentes tipos de desconto");
        System.out.println("• Strategy: Estratégias de frete");
        System.out.println("• Observer: Sistema de notificações");
        System.out.println("• State: Estados do pedido");
    }
}