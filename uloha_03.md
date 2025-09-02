## Úloha č. 3: Implementácia Factory Vzoru pre vytváranie produktov

**Ciel:**

Vytvorte triedu ProductFactory, ktorá bude slúžiť, ako centrálny bod na vytváranie všetkých typov produktov. Týmto
oddelíme „klienta“ (kód, ktorý potrebuje produkt) od „konštrukcie“ (kódu, ktorý vie, ako presne sa daný produkt
vytvára).

**Požiadavky:**
> 1. Vytvorte triedu `ProductFactory`:
> > - Vytvorte nový súbor `ProductFactory`.
> > - V tejto triede vytvorte jednu `public static` metódu s názvom `createProduct`.
> 2. Navrhnite metódu `createProduct`:
> > - Táto metóda musí vedieť, aký typ produktu má vytvoriť. Prvým parametrom bude teda `String type` (napr. `food`
      alebo `drink`).
> > - Ďalej bude potrebovať všetky ostatné parametre, ktoré sú potrebné na vytvorenie akéhokoľvek produktu. To znamená,
      že bude musieť prijať aj gramaz, aj objemVMl, aj alergeny. Niektoré z nich budú pre daný typ produktu
      irelevantné (napr. gramaz pre nápoj).
> 3. Implementujte logiku vnútri `createProduct`:
> > - Použite if-else if alebo switch na základe hodnoty parametra type.
> > - Ak type je "food", zavolajte konštruktor new Food(...) a vráťte novú inštanciu. Parametre objemVMl budete
      ignorovať.
> > - Ak type je "drink", zavolajte konštruktor new Drink(...) a vráťte novú inštanciu. Parametre gramaz a alergeny
      budete ignorovať.
> > - Ak type je neznámy, metóda by mala hodiť výnimku, napríklad IllegalArgumentException("Neznámy typ produktu:" +
      type).

### Aké sú nevýhody tohto prístupu so spoločnou metódou pre všetky produkty?

Čo by sa stalo, ak by sme pridali nový produkt Dezert, ktorý by mal úplne iné parametre (napr. boolean bezLepku)? Ako by
sa nám skomplikovala naša metóda
createProduct?.

Tu vidíme dva hlavné problémy:

1. Príliš veľa parametrov (tzv. `Monster Method`): Naša metóda createProduct má 7 parametrov. Je to neprehľadné a ľahko
   sa
   dá spraviť chyba (zameniť si napr. gramáž a objem).
2. Nepotrebné parametre: Keď vytvárame nápoj (drink), musíme ako gramaz poslať 0 a ako alergeny poslať null. Kód je tak
   `znečistený` dátami, ktoré pre daný kontext vôbec nedávajú zmysel. Klient (kód v main) musí vedieť o všetkých možných
   atribútoch všetkých možných produktov.

A čo sa stane, keď pridáme Dezert s atribútom boolean bezLepku?
Museli by sme:

- Pridať do metódy createProduct ôsmy parameter boolean bezLepku.
- Ísť do triedy ProduktFactory a pridať ďalší else if blok.
- Upraviť existujúce volania na vytváranie Food a Drink a pridať im na koniec false ako novú hodnotu.
- Porušili by sme teda Open/Closed princíp. Trieda by nebola uzavretá pre modifikáciu.
- Lepšie riešenie: Vzor Factory Method
- Namiesto jednej `super-metódy` použijeme samostatné továrne pre každý typ produktu. Je to ďalší krok v evolúcii
  Factory vzoru.

1. Vytvoríme spoločné rozhranie pre všetky továrne:

```java
// Nové rozhranie
public interface IProduktFactory {
    Product createProduct();
}
```

(Poznámka: Toto je len konceptuálny príklad, v praxi by sme metóde createProduct dali parametre)

2. Vytvoríme konkrétnu továreň pre každý produkt:

```java
public class FoodFactory {
    // Táto metóda má čistý a jasný podpis - prijíma len to, čo potrebuje pre Jedlo
    public Product createFood(String id, String nazov, BigDecimal cena, int gramaz, Set<String> alergeny) {
        return new Food(id, nazov, cena, gramaz, alergeny);
    }
}
```

```java
public class DrinkFactory {
    // Táto metóda prijíma len to, čo potrebuje pre Nápoj
    public Product createDrink(String id, String nazov, BigDecimal cena, int objemVMl) {
        return new Drink(id, nazov, cena, objemVMl);
    }
}
```

```java
FoodFactory foodFactory = new FoodFactory();
Product pizza = foodFactory.createFood("p1", "Rajka Pizza", new BigDecimal("10.50"), 750, Set.of("lepok", "mlieko"));

DrinkFactory drinkFactory = new DrinkFactory();
Product cola = drinkFactory.createDrink("d1", "Coca Cola", new BigDecimal("2.50"), 500);
```

Teda, model so samostatnými, konkrétnymi továrňami:

- FoodFactory.java
- DrinkFactory.java

### Prečo je toto riešenie pre vás najlepšie?

1. Je to zlatá stredná cesta: Nie je príliš zjednodušujúce (ako Simple Factory, ktorý porušoval SOLID), ale ani zbytočne
   zložité (ako plne polymorfné riešenie s Parameter Object, ktoré by bolo pre náš projekt "over-engineering").

2. Rieši všetky kľúčové problémy: Váš súčasný kód už úspešne rieši:

- Problém s veľa parametrami: Každá metóda (createFood, createDrink) má len tie parametre, ktoré potrebuje.
- Open/Closed princíp: Ak chcete pridať Dezert, vytvoríte novú triedu DezertFactory a nič existujúce nemusíte meniť.
- Single Responsibility princíp: FoodFactory vytvára iba jedlo, DrinkFactory iba nápoje.
- Je praktické a čitateľné: Kód new FoodFactory().createFood(...) je veľmi jasný a každý programátor okamžite pochopí,
  čo sa deje. Pre projekt nášho rozsahu je táto miera zložitosti ideálna.

3. Je to skvelý základ pre budúcnosť: Ak by sa náš projekt rozrástol na 20 typov produktov a potrebovali by sme s
   továrňami pracovať dynamicky, refaktoring z vášho súčasného kódu na to "senior" riešenie s rozhraním IProductFactory
   by bol veľmi jednoduchý. Nepísali ste sa do kúta.

Pokročilé riešenie s rozhraním IProduktFactory a Parameter Object bolo dôležité, aby ste videli, ako sa rozmýšľa pri
návrhu veľmi veľkých a flexibilných systémov. Je to cenná vedomosť, ktorú máte teraz v "kufríku s nástrojmi", ale
nemusíte ju použiť na každý problém.

```java
// Trieda, ktorá slúži ako "kontajner" na parametre
public final class ProductCreationParameters {
    private final String id;
    private final String nazov;
    private final BigDecimal cena;
    private final int gramaz;
    private final int objemVMl;
    private final Set<String> alergeny;

    private ProductCreationParameters(Builder builder) {
        this.id = builder.id;
        this.nazov = builder.nazov;
        this.cena = builder.cena;
        this.gramaz = builder.gramaz;
        this.objemVMl = builder.objemVMl;
        this.alergeny = builder.alergeny;
    }

    // Gettery pre všetky parametre...
    public String getId() {
        return id;
    }

    public String getNazov() {
        return nazov;
    }

    public BigDecimal getCena() {
        return cena;
    }

    public int getGramaz() {
        return gramaz;
    }

    public int getObjemVMl() {
        return objemVMl;
    }

    public Set<String> getAlergeny() {
        return alergeny;
    }

    // Builder pre pohodlné vytváranie
    public static class Builder {
        private String id;
        private final String nazov;
        private final BigDecimal cena;
        private int gramaz = 0;
        private int objemVMl = 0;
        private Set<String> alergeny = Collections.emptySet();

        public Builder(String nazov, BigDecimal cena) {
            this.id = UUID.randomUUID().toString(); // ID si môžeme generovať tu
            this.nazov = nazov;
            this.cena = cena;
        }

        public Builder withGramaz(int gramaz) {
            this.gramaz = gramaz;
            return this;
        }

        public Builder withObjemVMl(int objemVMl) {
            this.objemVMl = objemVMl;
            return this;
        }

        public Builder withAlergeny(Set<String> alergeny) {
            this.alergeny = alergeny;
            return this;
        }

        public ProductCreationParameters build() {
            return new ProductCreationParameters(this);
        }
    }
}
```

```java
public interface IProductFactory {
    // Metóda má stabilný a čistý podpis
    Product createProduct(ProductCreationParameters params);
}
```

```java
// Trieda, ktorá vie dynamicky vytvárať rôzne produkty
public class Menu {
    private final Map<String, IProductFactory> factories = new HashMap<>();

    // Zaregistrujeme si všetky naše továrne
    public Menu() {
        factories.put("food", new FoodFactory());
        factories.put("drink", new DrinkFactory());
    }

    public Product createProduct(String type, ProductCreationParameters params) {
        IProductFactory factory = factories.get(type.toLowerCase());
        if (factory == null) {
            throw new IllegalArgumentException("Neznámy typ produktu: " + type);
        }
        return factory.createProduct(params);
    }
}
```

```java
public class FoodFactory implements IProductFactory {

    @Override
    public Product createProduct(ProductCreationParameters params) {
        // Zoberieme si iba relevantné parametre
        return new Food(
                params.getId(),
                params.getNazov(),
                params.getCena(),
                params.getGramaz(),
                params.getAlergeny()
        );
    }
}
```

```java
public class DrinkFactory implements IProductFactory {

    @Override
    public Product createProduct(ProductCreationParameters params) {
        // A tu si zoberieme tie svoje
        return new Drink(
                params.getId(),
                params.getNazov(),
                params.getCena(),
                params.getObjemVMl()
        );
    }
}
```

```java
 Menu menu = new Menu();

// Vytvoríme si parametre pre pizzu
ProductCreationParameters pizzaParams = new ProductCreationParameters.Builder(
        "Pizza Margherita",
        new BigDecimal("9.90"))
        .withGramaz(500)
        .withAlergeny(Set.of("lepok", "mlieko"))
        .build();

// Požiadame menu, aby nám vytvorilo produkt typu "food" s danými parametrami
Product pizza = menu.createProduct("food", pizzaParams);

// To isté pre colu
ProductCreationParameters colaParams = new ProductCreationParameters.Builder("Coca-Cola", new BigDecimal("1.50"))
        .withObjemVMl(500)
        .build();

Product cola = menu.createProduct("drink", colaParams);

        System.out.println("Vytvorené: "+pizza.getNazov());
        System.out.println("Vytvorené: "+cola.getNazov());
```

### Je ešte niečo čo môžem zlepšiť?

Z nášho kódu vyplýva, že máme kombináciu dvoch vecí.

1. `Abstract Factory (GoF) ` - rozhranie `IProductFactory` a konkrétne implementácie `FoodFactory` a `DrinkFactory`
2. `Parameter Object Pattern` - trieda `ProductCreationParameters`, ktorá slúži, ako kontajner pre vstupné dáta.
   Odpoveď na otázku čo teda zlepšiť je áno. Ale, ako ? Pozrime sa na našu triedu `ProductCreationParameters` obsahuje
   veľa
   polí a väčšina z nich bude pre niektoré produkty irelevantná. Môžeme teda použiť špecializované parametre pre `Food`
   a
   `Drink` a použiť `Generická`.

Krok 1: Vytvoríme základné rozhranie pre parametre
Toto je tzv. `marker interface`, ktorý nám poslúži na typovú kontrolu v generikách.
Toto riesenie je ale skor pre komplikovanejsie projekty. Preto ho nebudem v mojom kóde používať. Toto slúži iba ako 
ukážka.
```java
// Marker interface pre všetky typy parametrov
public interface ProductParams {
    String getId();
    String getNazov();
    BigDecimal getCena();
}

```

Krok 2: Vytvoríme špecializované triedy pre parametre
Každá trieda bude obsahovať iba tie polia, ktoré sú pre daný produkt relevantné.

```java
// Nemenné parametre špecificky pre Jedlo
public final class FoodParams implements ProductParams {
    private final String id;
    private final String nazov;
    private final BigDecimal cena;
    private final int gramaz;
    private final Set<String> alergeny;

    private FoodParams(Builder builder) {
        this.id = builder.id;
        this.nazov = builder.nazov;
        this.cena = builder.cena;
        this.gramaz = builder.gramaz;
        this.alergeny = builder.alergeny;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNazov() {
        return nazov;
    }

    @Override
    public BigDecimal getCena() {
        return cena;
    }

    public int getGramaz() {
        return gramaz;
    }

    public Set<String> getAlergeny() {
        return alergeny;
    }

    public static class Builder {
        private String id = UUID.randomUUID().toString();
        private final String nazov;
        private final BigDecimal cena;
        private int gramaz;
        private Set<String> alergeny = Set.of();

        public Builder(String nazov, BigDecimal cena) {
            this.nazov = nazov;
            this.cena = cena;
        }

        public Builder withGramaz(int gramaz) {
            this.gramaz = gramaz;
            return this;
        }

        public Builder withAlergeny(Set<String> alergeny) {
            this.alergeny = alergeny;
            return this;
        }

        public FoodParams build() {
            return new FoodParams(this);
        }
    }
}
```

```java
// Nemenné parametre špecificky pre Nápoj
public final class DrinkParams implements ProductParams {
    private final String id;
    private final String nazov;
    private final BigDecimal cena;
    private final int objemVMl;

    private DrinkParams(Builder builder) {
        this.id = builder.id;
        this.nazov = builder.nazov;
        this.cena = builder.cena;
        this.objemVMl = builder.objemVMl;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNazov() {
        return nazov;
    }

    @Override
    public BigDecimal getCena() {
        return cena;
    }

    public int getObjemVMl() {
        return objemVMl;
    }

    public static class Builder {
        private String id = UUID.randomUUID().toString();
        private final String nazov;
        private final BigDecimal cena;
        private int objemVMl;

        public Builder(String nazov, BigDecimal cena) {
            this.nazov = nazov;
            this.cena = cena;
        }

        public Builder withObjemVMl(int objemVMl) {
            this.objemVMl = objemVMl;
            return this;
        }

        public DrinkParams build() {
            return new DrinkParams(this);
        }
    }
}
```

Krok 3: Vytvoríme generické rozhranie pre továreň
Toto je srdce celého riešenia. Rozhranie bude mať dva generické typy: T, ktorý musí byť potomkom Product, a P, ktorý
musí byť potomkom ProductParams.
```java
public interface IProductFactory<T extends Product, P extends ProductParams> {
    // Metóda je teraz plne typovo bezpečná!
    T createProduct(P params);
}
```
Nakoniec upravene menu bude vyzerat
```java
public class Menu {

    /**
     * Mapa teraz správne reflektuje, že IProductFactory má dva generické typy.
     * Používame dva wildcards (?), jeden pre typ produktu a druhý pre typ parametrov.
     */
    private final Map<Class<? extends ProductParams>, IProductFactory<? extends Product, ? extends ProductParams>> factories = new HashMap<>();

    /**
     * Metóda registerFactory bola koncepčne správna, ale pre zjednodušenie a odstránenie chýb
     * použijeme wildcards aj tu, aby sme správne napasovali typy.
     */
    public <P extends ProductParams> void registerFactory(Class<P> paramType, IProductFactory<? extends Product, P> factory) {
        factories.put(paramType, factory);
    }

    /**
     * Vytvorí produkt na základe poskytnutých parametrov.
     */
    @SuppressWarnings("unchecked")
    public <P extends ProductParams> Product createProduct(P params) {
        Class<P> paramType = (Class<P>) params.getClass();

        // Výsledok z mapy je teraz IProductFactory<?, ?>, ale stále ho musíme pretypovať, aby sme zosúladili typ parametrov.
        IProductFactory<Product, P> factory = (IProductFactory<Product, P>) factories.get(paramType);

        if (factory == null) {
            throw new IllegalArgumentException("Pre typ parametrov nebola nájdená žiadna továreň: " + paramType.getName());
        }

        return factory.createProduct(params);
    }
}
```
A v Main metode to mozeme otestovat pomocou 
```java
 // --- 1. FÁZA: PRÍPRAVA A KONFIGURÁCIA (Wiring) ---

        // Vytvoríme si "menu", ktoré bude našou hlavnou továrňou na produkty
        Menu menu = new Menu();

        // Zaregistrujeme do menu konkrétne továrne pre každý typ produktu.
        // Kľúčom je .class objekt parametrov, čo zaručuje typovú bezpečnosť.
        menu.registerFactory(FoodParams.class, new FoodFactory());
        menu.registerFactory(DrinkParams.class, new DrinkFactory());

        // Vytvoríme si repozitáre (naše in-memory databázy)
        ProductRepository productRepository = new InMemoryProductRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();

        // --- 2. FÁZA: VYTVORENIE PRODUKTOV CEZ MENU ---

        // Vytvoríme si špecializované parametre pre pizzu
        FoodParams pizzaParams = new FoodParams.Builder("Pizza Margherita", new BigDecimal("9.90"))
                .withGramaz(500)
                .withAlergeny(Set.of("lepok", "mlieko"))
                .build();

        // Požiadame menu, aby nám vytvorilo produkt s danými parametrami.
        // Menu samo zistí, že pre FoodParams má použiť FoodFactory.
        Product pizzaProduct = menu.createProduct(pizzaParams);

        // To isté pre colu
        DrinkParams colaParams = new DrinkParams.Builder("Coca-Cola", new BigDecimal("1.50"))
                .withObjemVMl(500)
                .build();

        Product colaProduct = menu.createProduct(colaParams);

        // Uložíme vytvorené produkty do repozitára
        productRepository.save(pizzaProduct);
        productRepository.save(colaProduct);

        // --- 3. FÁZA: SIMULÁCIA AKCIÍ POUŽÍVATEĽA ---

        // Vytvoríme si servisnú vrstvu a "vstrekneme" jej závislosti
        OrderService orderService = new OrderServiceImpl(productRepository, orderRepository);

        // Vytvoríme používateľa
        User jano = new User("user1", "Jano Novak", "Hlavna 1, Bratislava");

        // Pripravíme si zoznam položiek
        List<OrderItem> janovePolozky = List.of(
                new OrderItem(pizzaProduct, 1),
                new OrderItem(colaProduct, 2)
        );

        // Zavoláme servisnú metódu
        System.out.println("\nVytváram objednávku pre Jana...");
        Order janovaObjednavka = orderService.placeOrder(jano, janovePolozky, "Prosím, extra syr.");

        System.out.println("Výsledok:");
        System.out.println(janovaObjednavka);
```
