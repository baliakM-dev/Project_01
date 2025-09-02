## Úloha č. 1: Návrh a implementácia základných doménových modelov

**Cieľ:**
> Vytvorte základné Java triedy (POJO-Plain Old Java Objects), ktoré budú reprezentovať kľúčové entity v našom systéme
> na objednávanie jedla.

**Požiadavky:**
> 1. Vytvorte `Produkt (Product)`:
> > - Toto bude základný stavebný kameň našej ponuky.
> > - Vaše rozhodnutie: Má to byť `interface` alebo `abstract` class? Premýšľajte, čo je v tomto prípade vhodnejšie a
      buďte pripravený obhájiť si svoju voľbu.
> > - Mal by definovať spoločné vlastnosti všetkých produktov, ako sú názov `(String)` a cena (napr. `BigDecimal` pre
      presnosť, ale pre zjednodušenie môžeme začať s `double`).

```java
/**
 * Kontrakt, ktorý definuje základné vlastnosti každého produktu v systéme.
 */
public interface Product {
    String getId(); // ID je spoločné pre všetky produkty
    String getNazov();
    BigDecimal getCena();
}
```

> 2. Vytvorte triedy `Jedlo (Food)` a `Napoj (Drink)`:
> > - Obidve triedy budú dediť od `Produkt` (alebo ho implementovať, podľa vašej voľby v bode 1)
> > - Jedlo bude mať navyše špecifický atribút, napríklad `gramaz (int)`.
> > - Napoj bude mať navyše špecifický atribút, napríklad `objemVMl (int)`.

```java
/**
 * Reprezentuje produkt typu Jedlo. Je to nemenný dátový objekt.
 *
 * @param id unikátny identifikátor
 * @param nazov názov jedla
 * @param cena cena jedla
 * @param gramaz hmotnosť v gramoch
 * @param alergeny nemenný set alergénov
 */
public final class Food implements Product {
    private final String id;
    private final String nazov;
    private final BigDecimal cena;
    private final int gramaz;
    private final Set<String> alergeny;

    public Food(String id, String nazov, BigDecimal cena, int gramaz, Set<String> alergeny) {
        this.id = id;
        this.nazov = nazov;
        this.cena = cena;
        this.gramaz = gramaz;
        // Set.copyOf() vytvorí nemennú kópiu setu, aby sa nedal zvonku zmeniť
        this.alergeny = Set.copyOf(alergeny);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNazov() {
        return this.nazov;
    } // Vracia skutočný názov

    @Override
    public BigDecimal getCena() {
        return this.cena;
    } // Vracia skutočnú cenu

    public int getGramaz() {
        return gramaz;
    }

    public Set<String> getAlergeny() {
        return alergeny;
    }

    @Override
    public String toString() {
        return "Food{" +
                "id='" + id + '\'' +
                ", nazov='" + nazov + '\'' +
                ", cena=" + cena +
                ", gramaz=" + gramaz +
                ", alergeny=" + alergeny +
                '}';
    }
}
```

```java
/**
 * Reprezentuje produkt typu Napoj. Je to nemenný dátový objekt.
 *
 * @param id unikátny identifikátor
 * @param nazov názov jedla
 * @param cena cena jedla
 * @param objemVMl objem napoja v ml
 */
public final class Drink implements Product {
    private final String id;
    private final String nazov;
    private final BigDecimal cena;
    private final int objemVMl;

    public Drink(String id, String nazov, BigDecimal cena, int objemVMl) {
        this.id = id;
        this.nazov = nazov;
        this.cena = cena;
        this.objemVMl = objemVMl;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNazov() {
        return this.nazov;
    }

    @Override
    public BigDecimal getCena() {
        return this.cena;
    }

    public int getObjemVMl() {
        return objemVMl;
    }

    @Override
    public String toString() {
        return "Drink{" +
                "id='" + id + '\'' +
                ", nazov='" + nazov + '\'' +
                ", cena=" + cena +
                ", objemVMl=" + objemVMl +
                '}';
    }
}
```

> 3. Vytvorte triedu `PolozkaObjednavky (OrderItem)`:
> > - Táto trieda bude reprezentovať jeden riadok v objednávke (napr. `2x Pizza Quattro Formaggi`).
> > - Bude obsahovať referenciu na nejaký Produkt a pocet `(int)` kusov.
> > - Výzva pre medior úroveň:, Ako by ste zabezpečili, aby sa po vytvorení položky už nedal zmeniť počet alebo produkt
      (princíp `nemennosti/immutability`)?

```java
/**
 * Reprezentuje jednu položku v objednávke. Spája produkt s jeho množstvom.
 * Je to nemenný objekt.
 */
public final class OrderItem {
    private final Product product; // Drží celý objekt, nie len ID
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        // Kontrola, aby sme nevytvorili neplatnú položku
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "product=" + product +
                ", quantity=" + quantity +
                '}';
    }
}

```

> 4. Vytvorte triedu `Pouzivatel (User)`:
> > - Reprezentuje zákazníka.
> > - Pre začiatok bude mať jednoduché atribúty: id (String), meno (String) a adresa (String).

```java
public final class User {
    private final String id;
    private final String name;
    private final String address;

    public User(String id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}
```

### Vysvetlenie návrhu a kľúčových rozhodnutí

Pri tvorbe základných modelov sme sa riadili niekoľkými dôležitými princípmi, ktoré zabezpečujú robustnosť a flexibilitu
celého systému.

1. `Product` ako `interface` V zadaní bola otázka, či použiť interface alebo abstract class. Zvolili sme interface,
   pretože:
    - Definuje kontrakt: Jasne hovorí, že každý objekt, ktorý chce byť `Produktom`, musí mať metódy `getId()`,
      `getNazov()` a `getCena()`.
    - Umožňuje flexibilitu: Ak by sme v budúcnosti chceli pridať produkt z úplne inej kategórie, ktorý už dedí od inej
      triedy (napr. `MarketingovyProdukt`), stále môže implementovať rozhranie Product. V Jave sa dá dediť len od jednej
      triedy, ale implementovať môžete viacero rozhraní.
    - Podporuje `Polymorfizmus`: Umožňuje nám pracovať so všetkými produktmi jednotne, bez ohľadu na ich konkrétny typ (
      `Food`, `Drink`).
2. `Nemennosť (Immutability)` Všetky naše dátové modely (`Food`, `Drink`, `User`, `OrderItem`) sú navrhnuté, ako
   nemenné. To
   znamená, že ich stav sa po
   vytvorení už nedá zmeniť.
    - Ako sme to dosiahli?
    1. Všetky atribúty sú deklarované, ako private final.
    2. Hodnoty sa nastavujú iba raz, v konštruktore.
    3. Triedy neposkytujú žiadne set metódy.
    4. Pri kolekciách (ako alergeny v `Food`) používame `Set.copyOf()`, aby sme zabezpečili, že ani samotná kolekcia sa
       nedá zvonku modifikovať.
    - Prečo je to dôležité? Nemenné objekty sú predvídateľné, bezpečné pre použitie vo viacvláknových aplikáciách a
    eliminujú celú kategóriu chýb, kde jedna časť programu nechtiac zmení objekt, ktorý používa iná časť.

