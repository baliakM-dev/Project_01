## Úloha č. 7: Decorator Pattern: Pre dynamické pridávanie príloh k jedlu (napr. extra syr na pizzu).

**Kontext (Prečo to potrebujeme?)::**

Náš model produktu je statický. Pizza je len pizza. Ale čo ak si zákazník chce pridať extra syr, olivy alebo šunku?
Každá príloha mení názov produktu ("Pizza + extra syr") a zvyšuje jeho cenu. Vytvárať triedy PizzaSoSyrom, PizzaSOlivami
atď. by viedlo k explózii počtu tried.

**Návrh Riešenia:**
Vytvoríme "dekorátory", ktoré budú obaľovať základný produkt (Pizza) a dynamicky mu pridávať nové vlastnosti.

> 1. Vytvorte abstraktnú triedu `ToppingDecorator`, ktorá bude implementovať Product. V konštruktore prijme iný
     Product (ten, ktorý obaľuje).
> 2. Vytvorte konkrétne dekorátory:
> > - ExtraCheeseDecorator extends ToppingDecorator: Metóda getCena() vráti obalenyProdukt.getCena().add(new
      BigDecimal("1.50")). Metóda getNazov() vráti obalenyProdukt.getNazov() + " + extra syr".
> > - OlivesDecorator extends ToppingDecorator: Podobne, ale s inou cenou a textom.
> 3. Ukážka použitia v Main.java:
```java
Product basePizza = foodFactory.createFood(...); // Vytvoríme základnú pizzu
// Obalíme ju dekorátormi
Product pizzaSPrilohami = new ExtraCheeseDecorator(new OlivesDecorator(basePizza));

System.out.println(pizzaSPrilohami.getNazov()); // Vypíše: "Pizza Margherita + olivy + extra syr"
System.out.println(pizzaSPrilohami.getCena()); // Vypíše súčet všetkých cien
```