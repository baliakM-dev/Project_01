package sk.projekt.model;

import sk.projekt.strategy.DeliveryCostStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Reprezentuje jednu objednávku v systéme.
 * Je to nemenný (immutable) objekt, ktorý sa vytvára výhradne pomocou vnútornej triedy Builder.
 */
public final class Order {
    private final String id;
    private final User user;
    private final List<OrderItem> items;
    private final String address;
    private final OrderStatus status;
    private final LocalDateTime createdAt;
    private final Optional<String> notes; // TU POUŽÍVAME OPTIONAL
    private final DeliveryCostStrategy deliveryCostStrategy;

    /**
     * Privátny konštruktor, ktorý sa volá z Builder-a. Zabezpečuje, že sa Order nedá vytvoriť inak.
     *
     * @param builder Builder obsahujúci všetky potrebné dáta.
     */
    private Order(OrderBuilder builder) {
        this.id = builder.id;
        this.user = builder.user;
        this.items = List.copyOf(builder.items);
        this.address = builder.address;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.notes = builder.notes; // Prevezme Optional priamo z buildera
        this.deliveryCostStrategy = builder.deliveryCostStrategy;
    }

    /**
     * Verejná statická metóda, ktorá slúži ako vstupný bod na vytvorenie nového Buildera.
     * @return nová inštancia OrderBuilder.
     */
    public static OrderBuilder builder() {
        return new OrderBuilder();
    }

    /**
     * Vypočíta celkovú cenu objednávky sčítaním cien všetkých položiek vynásobených ich množstvom.
     * @return Celková cena ako BigDecimal.
     */
    public BigDecimal vypocitajCenuPoloziek() {
        return items.stream()
                .map(item -> item.getProduct().getCena().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    /**
     * Vypočíta finálnu cenu objednávky vrátane ceny za dopravu.
     * @return Finálna cena ako BigDecimal.
     */
    public BigDecimal vypocitajFinalnuCenu() {
        BigDecimal cenaPoloziek = vypocitajCenuPoloziek();
        BigDecimal cenaDopravy = this.deliveryCostStrategy.calculate(this);
        return cenaPoloziek.add(cenaDopravy);
    }
    /**
     * Vypočíta celkový počet kusov všetkých produktov v objednávke.
     * @return Súčet množstiev všetkých položiek.
     */
    public int vypocitajCelkovyPocetKusov() {
        return items.stream()
                // Z každej položky (OrderItem) zoberieme jej množstvo (quantity)
                .mapToInt(OrderItem::getQuantity)
                // A všetky tieto čísla sčítame
                .sum();
    }

    @Override
    public String toString() {
        return String.format(
                "Objednávka č. %s | Zákazník: %s | PoČet položiek: %d |Celkový počet kusov: %d | Celková cena: %.2f EUR | Stav: %s | Poznámka: %s",
                this.id.substring(0, 8),
                this.user.getName(),
                this.items.size(),
                this.vypocitajCelkovyPocetKusov(),
                this.vypocitajFinalnuCenu(),
                this.status,
                this.notes.orElse("žiadna")
        );
    }

    // Gettery pre všetky atribúty…
    public String getId() { return id; }
    public User getUser() { return user; }
    public List<OrderItem> getItems() { return items; }
    public String getAddress() { return address; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Optional<String> getNotes() { return notes; }
    public DeliveryCostStrategy getDeliveryCostStrategy() { return deliveryCostStrategy; }

    // --- Vnorená trieda Builder ---
    /**
     * Zodpovedá za postupné a validované vytváranie nemenných inštancií triedy Order.
     * Používa fluentné API.
     */
    public static class OrderBuilder {
        private String id;
        private User user;
        private final List<OrderItem> items = new ArrayList<>();
        private String address;
        private OrderStatus status;
        private LocalDateTime createdAt;
        // Interný stav buildera je tiež Optional
        private Optional<String> notes = Optional.empty();
        private DeliveryCostStrategy deliveryCostStrategy;

        /**
         * Privátny konštruktor pre Builder.
         * Automaticky nastaví defaultné hodnoty pre novú objednávku.
         */
        OrderBuilder() {
            this.id = UUID.randomUUID().toString();
            this.createdAt = LocalDateTime.now();
            this.status = OrderStatus.NEW;
        }

        /**
         * Nastaví používateľa pre vytváranú objednávku.
         * @param user Používateľ, ktorému objednávka patrí.
         * @return Inštancia tohto buildera pre reťazenie metód.
         */
        public OrderBuilder forUser(User user) {
            this.user = user;
            return this;
        }

        /**
         * Pridá jednu položku do zoznamu položiek v objednávke.
         * @param item Položka na pridanie.
         * @return Inštancia tohto buildera pre reťazenie metód.
         */
        public OrderBuilder addItem(OrderItem item) {
            this.items.add(item);
            return this;
        }

        public OrderBuilder withAddress(String address) {
            this.address = address;
            return this;
        }

        // Verejná metóda prijíma obyčajný String pre pohodlie
        public OrderBuilder withNotes(String notes) {
            // Prácu s Optional spraví builder za nás
            this.notes = Optional.ofNullable(notes);
            return this;
        }

        // Nová pomocná metóda
        public OrderBuilder fromExisting(Order order) {
            this.id = order.getId(); // Preberieme pôvodné ID
            this.user = order.getUser();
            this.items.clear(); // Vyčistíme, ak by tam niečo bolo
            this.items.addAll(order.getItems());
            this.address = order.getAddress();
            this.status = order.getStatus();
            this.createdAt = order.getCreatedAt(); // Preberieme pôvodný čas vytvorenia
            this.notes = order.getNotes();
            this.deliveryCostStrategy = order.getDeliveryCostStrategy(); // <-- TENTO RIADOK DOPLNÍME
            return this;
        }

        // Musíme upraviť aj build metódu, aby sme pridali chýbajúci withStatus
        public OrderBuilder withStatus(OrderStatus status) {
            this.status = status;
            return this;
        }

        public OrderBuilder withDeliveryStrategy(DeliveryCostStrategy strategy) {
            this.deliveryCostStrategy = strategy;
            return this;
        }

        /**
         * Vytvorí finálnu, nemennú inštanciu triedy Order.
         * Pred vytvorením vykoná validáciu, či sú prítomné všetky povinné atribúty.
         * @return Nová inštancia triedy Order.
         * @throws IllegalStateException ak objednávka nemá používateľa alebo aspoň jednu položku.
         */
        public Order build() {
            if (user == null || items.isEmpty() || deliveryCostStrategy == null) { // Pridaná kontrola
                throw new IllegalStateException("Order must have a user, at least one item, and a delivery strategy.");
            }
            return new Order(this);
        }
    }
}