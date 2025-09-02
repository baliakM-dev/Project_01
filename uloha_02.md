## Úloha č. 2: Implementácia Builder Vzoru pre triedu Order

**Kontext (Prečo to robíme?):**

Objekt `Order` (Objednavka) bude mať viacero atribútov: ID, používateľa, zoznam položiek, adresu, stav, poznámky atď.
Vytvoriť konštruktor s 8 parametrami je neprehľadné a náchylné na chyby. Použiť prázdny konštruktor a settery je
nebezpečné, pretože by sme mohli vytvoriť nekompletný, neplatný objekt.
Builder vzor rieši presne tento problém. Umožní nám vytvárať zložité objekty krok za krokom, čitateľným spôsobom, a na
konci získať validný a nemenný objekt.

**Požiadavky:**
> 1. Vytvorte `OrderStatus` enum:
> > - Vytvorte nový súbor OrderStatus.java. Bude to enum, ktorý bude reprezentovať možné stavy objednávky.
> > - Bude obsahovať hodnoty: `NEW, IN_PROGRESS, SHIPPED, DELIVERED, CANCELED`.

```java
/**
 * Reprezentuje možné stavy, v ktorých sa môže objednávka nachádzať.
 */
public enum OrderStatus {
    NEW, IN_PROGRESS, SHIPPED, DELIVERED, CANCELED;
}
```

> 2. Vytvorte triedu `Order (Objednavka)`:
> > - Trieda by mala byť nemenná (immutable), rovnako, ako naše predchádzajúce modely (všetky atribúty `final`)
> > - Bude obsahovať nasledujúce atribúty:
> > > - `id (napr. String)`
> > > - `user (User)`
> > > - `items (List<OrderItem>)`
> > > - `address (String)`
> > > - `status (OrderStatus)`
> > > - `createdAt` (`LocalDateTime` pre presnejší čas vytvorenia)
> > > - `notes (String)` - toto pole môže byť voliteľné.
> > - Dôležité: Konštruktor triedy Order musí byť private! Týmto donútime každého, aby na vytvorenie objednávky použil
      náš Builder.
> 3. Implementujte Builder vnútri triedy `Order`:
> > - Vytvorte public static vnorenú triedu Builder priamo v súbore Order.java.
> > - Builder bude mať rovnaké atribúty ako Order, ale nebudú final.
> > - Vytvorte verejné metódy na nastavenie jednotlivých atribútov (napr. forUser(User user), withAddress(String
      address), addItem(OrderItem item)). Každá z týchto metód musí vracať this (samu seba), aby sme ich mohli reťaziť.
> > - Vytvorte finálnu verejnú metódu build().
> > > - Výzva: V metóde build() pridajte validáciu. Objednávka musí mať priradeného používateľa (user) a musí obsahovať
        aspoň jednu položku (items). Ak tieto podmienky nie sú splnené, metóda by mala hodiť výnimku, napríklad
        IllegalStateException("Order must have a user and at least one item.").
> > > - Ak je všetko v poriadku, metóda build() zavolá privátny konštruktor Order a vráti novú, nemennú inštanciu
        objednávky.

```java
/**
 * Reprezentuje jednu objednávku v systéme.
 * Je to nemenný objekt, ktorý sa vytvára výhradne pomocou vnorenej triedy Builder.
 */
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
                "Objednávka č. %s | Zákazník: %s | Počet položiek: %d | Celková cena: %.2f EUR | Stav: %s | Poznámka: %s",
                this.id.substring(0, 8),
                this.user.getName(),
                this.items.size(),
                this.vypocitajCelkovuCenu(),
                this.status,
                this.notes.orElse("žiadna")
        );
    }

    // Gettery pre všetky atribúty…
    public String getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getAddress() {
        return address;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Optional<String> getNotes() {
        return notes;
    }


    // --- Vnorená trieda Builder ---
    public static class OrderBuilder {
        private final String id;
        private User user;
        private final List<OrderItem> items = new ArrayList<>();
        private String address;
        private OrderStatus status;
        private final LocalDateTime createdAt;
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

        public Order build() {
            if (user == null || items.isEmpty()) {
                throw new IllegalStateException("Order must have a user and at least one item.");
            }
            return new Order(this);
        }
    }
}
```

### Vysvetlenie návrhu a kľúčových rozhodnutí

Pri implementácii Builder vzoru sme použili niekoľko dôležitých techník, ktoré zabezpečujú jeho správnu funkčnosť,
bezpečnosť a pohodlné používanie.

1. Vnorená Statická Trieda `Builder` (`public static class OrderBuilder`)
    - Prečo `static`? Vnorená trieda musí byť static, pretože ju potrebujeme používať bez toho, aby sme už mali
      existujúcu
      inštanciu triedy Order. Volanie Order.builder() vytvára OrderBuilder ešte predtým, ako samotný Order vznikol. Keby
      trieda nebola `static`, vyžadovala by existujúcu inštanciu `Order`, čo je v tomto prípade logický nezmysel (
      sliepka a
      vajce problém).
    - Prečo vnorená? `Builder` je úzko spätý s triedou `Order` – jeho jediným účelom je vytvárať inštancie Order.
      Umiestnením priamo dovnútra triedy Order logicky združujeme súvisiaci kód a zlepšujeme zapuzdrenie.
2. Privátny Konštruktor `Order` (`private Order(OrderBuilder builder)`)
    - Toto je kľúčový mechanizmus, ktorý vynucuje použitie `Buildera`. Tým, že je konštruktor private, zamedzíme
      vytvoreniu inštancie `Order` zvonku (napr. cez new Order(…)). Jediný kód, ktorý môže tento konštruktor zavolať, je
      kód vnútri samotnej triedy `Order` –, a to je naša metóda `build()` v `OrderBuilder`. Týmto garantujeme, že každý
      vytvorený objekt `Order` prešiel validáciou v metóde `build()`.
3. `Fluentné API` a Reťazenie Metód `(return this;)`
    - Metódy, ako `forUser()`, `addItem()`, `withAddress()` vracajú this (referenciu na samého seba, teda na inštanciu
      `OrderBuilder`). Toto umožňuje tzv. `fluentné` (plynulé) `API`, kde môžeme metódy reťaziť za sebou, čo vedie k
      veľmi
      čistému a čitateľnému kódu:
4. Spracovanie Voliteľných Atribútov a Nemennosti
    - Optional v Order, String v API: Trieda Order vnútorne používa Optional<String> notes na bezpečné vyjadrenie
      voliteľnosti. Builder však navonok poskytuje pohodlnú metódu withNotes(String notes). Zložitosť pretypovania na
      Optional je skrytá vnútri buildera (Optional.ofNullable(notes)), čo je príklad dobrého zapuzdrenia.
    - List.copyOf(): V privátnom konštruktore Order používame this.items = List.copyOf(builder.items);. Týmto vytvoríme
      skutočne nemennú kópiu zoznamu. Keby sme použili iba this.items = builder.items;, stále by bolo možné po vytvorení
      objednávky zmeniť jej obsah modifikáciou pôvodného zoznamu v builderi. List.copyOf() tomuto zabráni.
      Projekt Lombok je knižnica, ktorá pomocou anotácií automaticky generuje repetitívny kód (tzv. boilerplate) priamo počas kompilácie. Anotácia @Builder je jednou z jeho najužitočnejších funkcií.

Namiesto celého kódu, ktorý sme napísali pre OrderBuilder, by sme s Lombokom napísali iba toto:
```java
@Builder // TÁTO ANOTÁCIA SPRAVÍ VŠETKU PRÁCU
public final class Order {
    private final String id;
    private final User user;
    private final List<OrderItem> items;
    private final String address;
    private final OrderStatus status;
    private final LocalDateTime createdAt;
    @Builder.Default // Povieme Lomboku, aká je defaultná hodnota
    private final Optional<String> notes = Optional.empty();

    // ... žiadny ďalší kód pre Builder ...
}
```