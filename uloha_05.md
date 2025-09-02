## Úloha č. 5: - Implementácia Observer Vzoru pre notifikácie o zmene stavu objednávky

**Kontext (Prečo to robíme?):**

Naša `OrderService` je zodpovedná za biznis logiku objednávok. Čo sa má ale stať, keď sa stav objednávky zmení (
napríklad
z `NEW` na `IN_PROGRESS`)? Chceme poslať notifikáciu zákazníkovi `emailom`, `SMS` správou a možno zobraziť upozornenie v
kuchyni.

Ak by sme logiku pre posielanie `emailov` a `SMS` napísali priamo do `OrderService`, porušili by sme `Single Responsibility
Principle`.` OrderService` by zrazu musel vedieť, ako sa formátujú a posielajú `emaily`, čo nie je jeho úloha.

`Observer pattern` nám umožní túto logiku elegantne oddeliť. `OrderService` bude `Subjekt`, ktorý len jednoducho
oznámi: "Stav
tejto objednávky sa zmenil!". Ostatné triedy, Observeri, budú na túto udalosť `načúvať` a každá vykoná svoju vlastnú
akciu. `OrderService` tak zostane čistý a nebude vedieť nič o existencii nejakých notifikačných kanálov.

**Požiadavky:**
> 1. Vytvorte Rozhrania Vzoru:
> > - Vytvorte nové rozhranie `Observer`
> > - Vytvorte nové rozhranie `Subject`.
```java
/**
 * Rozhranie pre všetkých "pozorovateľov" (alebo Listenerov).
 * Definuje jedinú metódu update, ktorá sa zavolá, keď Subjekt oznámi zmenu.
 */
public interface Observer {
    void update(Order order);
}
```
```java
/**
 * Rozhranie pre "subjekt", ktorý je pozorovaný.
 * Definuje metódy na registráciu, odobratie a notifikáciu pozorovateľov.
 */
public interface Subject {
    void registerObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(Order order);
}
```
> 2. Vytvorte Konkrétnych `Pozorovateľov (Concrete Observers)`:
> > - Vytvorte triedu `EmailNotificationObserver`, ktorá implementuje `Observer`. Jej metóda update vypíše na konzolu
      simulovanú správu, napr.:
      `System.out.println("EMAIL NOTIFIKÁCIA: Stav objednávky " + order.getId().substring(0,8) + " sa zmenil na: " +
      order.getStatus())`;
> > - Vytvorte triedu `SmsNotificationObserver`, ktorá bude robiť to isté, len pre SMS.
```java
public class EmailNotificationObserver implements Observer {
    @Override
    public void update(Order order) {
        // Simulácia odoslania emailu
        System.out.printf(
            "EMAIL NOTIFIKÁCIA: Stav objednávky %s pre zákazníka %s sa zmenil na: %s%n",
            order.getId().substring(0, 8),
            order.getUser().getName(),
            order.getStatus()
        );
    }
}
```
```java
public class SmsNotificationObserver implements Observer {
    @Override
    public void update(Order order) {
        // Simulácia odoslania SMS
        System.out.printf(
            "SMS NOTIFIKÁCIA: Vas stav obj. %s je teraz %s.%n",
            order.getId().substring(0, 8),
            order.getStatus()
        );
    }
}
```
> 3. Upravte `OrderService`, aby bol Subjektom:
> > - Rozhranie `OrderService` rozšírte tak, aby dedilo od Subject: `public interface OrderService extends
      Subject { ... }`
> > - Triedu `OrderServiceImpl` upravte tak, aby implementovala nové metódy z Subject:
> > - Pridajte do nej `private final List<Observer> observers = new ArrayList<>();`.
> > - Implementujte metódy `registerObserver` (pridá do listu), removeObserver (odoberie z listu) a `notifyObservers` (
      prejde v cykle všetkých observerov a na každom zavolá `update(order))`.
```java
// Rozhranie teraz rozširuje aj Subject, takže každý OrderService musí vedieť pracovať s observermi
public interface OrderService extends Subject {
    Order placeOrder(User user, List<OrderItem> items);
    Order placeOrder(User user, List<OrderItem> items, String notes);

    // Nová metóda na zmenu stavu
    Order updateOrderStatus(String orderId, OrderStatus newStatus);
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

    // --- Implementácia metód zo Subject rozhrania ---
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
    
    // --- Existujúce biznis metódy ---
    @Override
    public Order placeOrder(User user, List<OrderItem> items) {
        return this.placeOrder(user, items, null);
    }
    
    @Override
    public Order placeOrder(User user, List<OrderItem> items, String notes) {
        // ... táto logika zostáva rovnaká ...
        Order novaObjednavka = ...;
        orderRepository.save(novaObjednavka);
        
        // Po vytvorení novej objednávky môžeme tiež notifikovať
        System.out.println("--- Notifikujem pozorovateľov o novej objednávke ---");
        notifyObservers(novaObjednavka);

        return novaObjednavka;
    }

    // --- Nová biznis metóda na zmenu stavu ---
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
> 4. Pridajte Logiku pre Zmenu Stavu a Spustenie Notifikácie:
> > - Do rozhrania OrderService.java pridajte novú biznis metódu: Order updateOrderStatus(String orderId, OrderStatus
      newStatus);
> > - V OrderServiceImpl.java implementujte túto metódu. Logika bude nasledovná:
> > > - Pomocou orderRepository nájdite objednávku podľa orderId. Ak neexistuje, hoďte výnimku (napr.
        NoSuchElementException).
> > > - Vytvorte novú inštanciu objednávky pomocou jej Buildera. Skopírujte doň všetky hodnoty z pôvodnej objednávky,
        ale nastavte nový status. (Pamätajte, naše objekty sú nemenné – "nemeníme" ich, ale vytvárame novú, upravenú
        kópiu).
> > > - Uložte túto novú, upravenú objednávku cez orderRepository.save(updatedOrder).
> > > - Zavolajte notifyObservers(updatedOrder);, aby ste informovali všetkých zaregistrovaných pozorovateľov o zmene.
> > > - Vráťte upravenú objednávku.
```java
public final class Order {
    private final String id;
    private final User user;
    private final List<OrderItem> items;
    private final String address;
    private final OrderStatus status;
    private final LocalDateTime createdAt;
    private final Optional<String> notes; // TU POUŽÍVAME OPTIONAL

    // Konštruktor je privátny a preberá hodnoty z buildera
    private Order(OrderBuilder builder) {
        this.id = builder.id;
        this.user = builder.user;
        this.items = List.copyOf(builder.items);
        this.address = builder.address;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.notes = builder.notes; // Prevezme Optional priamo z buildera
    }

    // Verejná statická metóda na získanie nového buildera
    public static OrderBuilder builder() {
        return new OrderBuilder();
    }

    // Metódy na výpočet ceny a toString
    public BigDecimal vypocitajCelkovuCenu() {
        return items.stream()
                .map(item -> item.getProduct().getCena().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String toString() {
        return String.format(
                "Objednávka č. %s | Zákazník: %s | Počet položiek: %d | Celková cena: %.2f EUR | Stav: %s | Poznámka: %s" ,
                this.id.substring(0, 8),
                this.user.getName(),
                this.items.size(),
                this.vypocitajCelkovuCenu(),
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


    // --- Vnorená trieda Builder ---
    public static class OrderBuilder {
        private String id;
        private User user;
        private final List<OrderItem> items = new ArrayList<>();
        private String address;
        private OrderStatus status;
        private LocalDateTime createdAt;
        // Interný stav buildera je tiež Optional
        private Optional<String> notes = Optional.empty();

        OrderBuilder() {
            this.id = UUID.randomUUID().toString();
            this.createdAt = LocalDateTime.now();
            this.status = OrderStatus.NEW;
        }

        public OrderBuilder forUser(User user) {
            this.user = user;
            return this;
        }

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
            return this;
        }

        // Musíme upraviť aj build metódu, aby sme pridali chýbajúci withStatus
        public OrderBuilder withStatus(OrderStatus status) {
            this.status = status;
            return this;
        }

        public Order build() {
            if (user == null || items.isEmpty()) {
                throw new IllegalStateException("Order must have a user and at least one item.");
            }
            return new Order(this);
        }
    }
}
```
> 5. Aktualizujte Main.java:
> > - Po vytvorení orderService vytvorte aj inštancie vašich nových observerov (EmailNotificationObserver,
      SmsNotificationObserver).
> > - Zaregistrujte ich do servisu: orderService.registerObserver(emailObserver); a orderService.registerObserver(
      smsObserver);.
> > - Po tom, ako vytvoríte prvú objednávku, na ďalšom riadku zavolajte novú metódu orderService.updateOrderStatus(
      vasaObjednavka.getId(), OrderStatus.IN_PROGRESS);.
> > - Sledujte konzolu – mali by sa vám zobraziť správy z oboch observerov.
```java
public class Main {
    public static void main(String[] args) {
        // --- 1. PRÍPRAVA A KONFIGURÁCIA ---
        ProductRepository productRepository = new InMemoryProductRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        OrderService orderService = new OrderServiceImpl(productRepository, orderRepository);

        // --- 2. PRÍPRAVA OBSERVEROV ---
        Observer emailObserver = new EmailNotificationObserver();
        Observer smsObserver = new SmsNotificationObserver();

        // Zaregistrujeme ich do servisu
        orderService.registerObserver(emailObserver);
        orderService.registerObserver(smsObserver);
        
        // --- 3. VYTVORENIE PRODUKTOV A ICH ULOŽENIE ---
        // ... kód na vytvorenie a uloženie produktov ...
        
        // --- 4. SIMULÁCIA PROCESU OBJEDNÁVKY ---
        User jano = new User("user1", "Jano Novak", "Hlavna 1, Bratislava");
        List<OrderItem> janovePolozky = List.of(new OrderItem(pizzaProduct, 1));
        
        System.out.println("--- Vytváram novú objednávku ---");
        Order janovaObjednavka = orderService.placeOrder(jano, janovePolozky);
        System.out.println("Vytvorená objednávka: " + janovaObjednavka);
        
        // Simulácia: Kuchyňa začala pripravovať objednávku
        System.out.println("\n--- Mesto mení stav na IN_PROGRESS ---");
        Order vPriprave = orderService.updateOrderStatus(janovaObjednavka.getId(), OrderStatus.IN_PROGRESS);
        
        // Simulácia: Kuriér vyzdvihol objednávku
        System.out.println("\n--- Mesto mení stav na SHIPPED ---");
        Order odoslana = orderService.updateOrderStatus(vPriprave.getId(), OrderStatus.SHIPPED);

        // Simulácia: Kuriér dorucil objecnavku
        System.out.println("\n--- Kurier mení stav na DELIVERED ---");
        Order dorucena = orderService.updateOrderStatus(vPriprave.getId(), OrderStatus.DELIVERED);

        System.out.println(dorucena);
    }
}
```