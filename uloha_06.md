## Úloha č. 6: Strategy Pattern: Pre flexibilný výpočet ceny dopravy

**Kontext (Prečo to potrebujeme?)::**

Celková cena objednávky nie je len súčet cien položiek. Musíme k nej pripočítať aj cenu za dopravu. Spôsob výpočtu ceny
za dopravu sa však môže líšiť. Môže byť fixná, závislá od vzdialenosti, alebo dokonca zadarmo v rámci marketingovej
akcie. Písať túto logiku pomocou if-else priamo v OrderService by bolo neflexibilné a porušovalo by Open-Closed princíp.

**Návrh Riešenia:**
Vytvoríme rodinu algoritmov (stratégií) na výpočet ceny dopravy. OrderService si pri vytváraní objednávky jednoducho
vyberie tú správnu stratégiu.
> 1. Vytvorte rozhranie `DeliveryCostStrategy`:

```java
public interface DeliveryCostStrategy {
    BigDecimal calculate(Order order);
}
```
> 2. Vytvorte konkrétne stratégie:
> > - `FixedFeeStrategy`: Bude mať v konštruktore fixný poplatok (napr. 2.50 EUR) a metóda calculate ho jednoducho vráti.
> > - `FreeDeliveryStrategy`: Metóda calculate vždy vráti BigDecimal.ZERO.
> > - `ThresholdDeliveryStrategy`: Bude mať v konštruktore hranicu (napr. 30 EUR) a poplatok. Ak
      `order.vypocitajCelkovuCenu()` je nad touto hranicou, vráti nulu, inak vráti poplatok.
```java
public class FixedFeeStrategy implements DeliveryCostStrategy {
    private final BigDecimal fixedFee;

    public FixedFeeStrategy(BigDecimal fixedFee) {
        // OPRAVA: Priraďte hodnotu z parametra, nie napevno
        this.fixedFee = fixedFee;
    }

    @Override
    public BigDecimal calculate(Order order) {
        return fixedFee;
    }
}
```
```java
public class ThresholdDeliveryStrategy implements DeliveryCostStrategy {
    private final BigDecimal threshold; // Hranica pre dopravu zdarma
    private final BigDecimal deliveryFee; // Poplatok, ak je cena pod hranicou

    // Konštruktor upravíme, aby bol jasnejší
    public ThresholdDeliveryStrategy(BigDecimal threshold, BigDecimal deliveryFee) {
        this.threshold = threshold;
        this.deliveryFee = deliveryFee;
    }

    @Override
    public BigDecimal calculate(Order order) {
        // ZÍSKAME IBA CENU POLOŽIEK - TÝMTO PRERUŠÍME CYKLUS
        BigDecimal cenaPoloziek = order.vypocitajCenuPoloziek();

        // OPRAVENÁ LOGIKA:
        // Ak je cena položiek väčšia alebo rovná ako prahová hodnota...
        if (cenaPoloziek.compareTo(threshold) >= 0) {
            return BigDecimal.ZERO; // ... doprava je zadarmo.
        } else {
            return deliveryFee; // ... inak platí bežný poplatok.
        }
    }
}
```
```java
public class FreeDeliveryStrategy implements DeliveryCostStrategy{
    @Override
    public BigDecimal calculate(Order order) {
        return BigDecimal.ZERO;
    }
}
```
> 3. Upravte OrderService a Order:
> > - Metóda placeOrder v OrderService prijme ako nový parameter DeliveryCostStrategy.
> > - Trieda Order bude mať nový final atribút deliveryCostStrategy.
> > - Metóda vypocitajCelkovuCenu v Order bude teraz vyzerať takto:
```java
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
    @Override
    public String toString() {
        return String.format(
                "Objednávka č. %s | Zákazník: %s | Počet položiek: %d | Celková cena: %.2f EUR | Stav: %s | Poznámka: %s" ,
                this.id.substring(0, 8),
                this.user.getName(),
                this.items.size(),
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
```
```java
public class OrderServiceImpl implements OrderService {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    // Zoznam všetkých, ktorí počúvajú na zmeny
    private final List<Observer> observers = new ArrayList<>();

    public OrderServiceImpl(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // ---Implementácia metód zo Subject rozhrania---
    @Override
    public void registerObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Order order) {
        // Jednoducho prejdeme všetkých prihlásených observerov a pošleme im aktualizáciu
        for (Observer observer : observers) {
            observer.update(order);
        }
    }

    /**
     * Implementácia základnej metódy. Volá detailnejšiu metódu s `notes` ako null.
     */
    @Override
    public Order placeOrder(User user, List<OrderItem> items, DeliveryCostStrategy deliveryStrategy) {
        return this.placeOrder(user, items, null, deliveryStrategy);
    }

    /**
     * Implementácia hlavnej metódy, ktorá robí všetku prácu.
     */
    @Override
    public Order placeOrder(User user, List<OrderItem> items, String notes, DeliveryCostStrategy deliveryStrategy) {
        if (user == null) throw new IllegalArgumentException("User can't be null");
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Items can't be empty");
        if (deliveryStrategy == null) throw new IllegalArgumentException("Delivery strategy can't be null");

        // Vytvoríme builder a posunieme mu VŠETKY potrebné informácie
        Order.OrderBuilder builder = Order.builder()
                .forUser(user)
                .withAddress(user.getAddress())
                .withDeliveryStrategy(deliveryStrategy) // <-- TOTO CHÝBALO
                .withNotes(notes);

        for (OrderItem item : items) {
            builder.addItem(item);
        }

        Order novaObjednavka = builder.build();
        orderRepository.save(novaObjednavka);

        System.out.println("Objednávka bola úspešne vytvorená a uložená.");
        notifyObservers(novaObjednavka);

        return novaObjednavka;
    }

    // ---Nová biznis metóda na zmenu stavu---
    @Override
    public Order updateOrderStatus(String orderId, OrderStatus newStatus) {
        // 1. Nájdi existujúcu objednávku, inak vyhoď chybu
        Order existingOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Objednávka s ID " + orderId + " nebola nájdená."));

        // 2. Vytvor novú inštanciu s upraveným stavom (kvôli nemennosti)
        // Použijeme builder, ale najprv ho naplníme dátami z existujúcej objednávky
        Order updatedOrder = Order.builder()
                .fromExisting(existingOrder) // Pomocná metóda na skopírovanie dát
                .withStatus(newStatus)
                .build();

        // 3. Ulož upravenú objednávku (prepíše tú pôvodnú)
        orderRepository.save(updatedOrder);

        // 4. A TERAZ TO PRICHÁDZA: Notifikuj všetkých, čo sa stalo!
        System.out.println("\n--- Notifikujem pozorovateľov o zmene stavu ---");
        notifyObservers(updatedOrder);

        // 5. Vráť upravenú objednávku
        return updatedOrder;
    }
}
```
```java
// Rozhranie teraz rozširuje aj Subject, takže každý OrderService musí vedieť pracovať s observermi
public interface OrderService extends Subject {
    /**
     * Vytvorí a uloží novú objednávku s použitím špecifikovanej stratégie pre dopravu.
     * @param user Zákazník, ktorý vytvára objednávku.
     * @param items Zoznam položiek v objednávke.
     * @param deliveryStrategy Stratégia na výpočet ceny dopravy.
     * @return Vytvorená a uložená objednávka.
     */
    Order placeOrder(User user, List<OrderItem> items, DeliveryCostStrategy deliveryStrategy);

    /**
     * Preťažená metóda, ktorá navyše umožňuje pridať poznámku k objednávke.
     * @param user Zákazník, ktorý vytvára objednávku.
     * @param items Zoznam položiek v objednávke.
     * @param notes Voliteľná poznámka k objednávke.
     * @param deliveryStrategy Stratégia na výpočet ceny dopravy.
     * @return Vytvorená a uložená objednávka.
     */
    Order placeOrder(User user, List<OrderItem> items, String notes, DeliveryCostStrategy deliveryStrategy);

    // Nová metóda na zmenu stavu
    Order updateOrderStatus(String orderId, OrderStatus newStatus);
}

```
