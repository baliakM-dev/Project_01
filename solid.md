### Rekapitulácia

V našom projekte sme sa dotkli každého jedného SOLID princípu. Tu je ich prehľad s konkrétnymi príkladmi

***S - Single Responsibility Principle (Princíp jedinej zodpovednosti)***

- Čo to je? Každá trieda alebo modul by mal mať iba jeden dôvod na zmenu – mal by mať na starosti iba jednu konkrétnu
  vec.

1. Rozdelenie vrstiev: Toto je najlepší príklad.
    - Trieda `Order` má za úlohu iba držať dáta o objednávke.
    - Trieda `InMemoryOrderRepository` má za úlohu iba ukladať a načítavať tieto dáta.
    - Trieda `OrderServiceImpl` má za úlohu iba vykonávať biznis logiku (vytvoriť objednávku, zmeniť stav).
2. `Observeri:` Trieda `EmailNotificationObserver` má iba jednu zodpovednosť: reagovať na udalosť a simulovať poslanie
   emailu. O SMS sa nestará.
3. Stratégie: Trieda `FixedFeeStrategy` má iba jednu zodpovednosť: vypočítať fixný poplatok za dopravu.

- ***Prečo?*** Pretože keby sme zmenili spôsob, akým ukladáme dáta (napr. prechod na databázu), museli by sme zmeniť iba
  triedu InMemoryOrderRepository. Biznis logika v OrderServiceImpl by zostala nedotknutá. Vďaka tomu sú triedy menšie,
  jednoduchšie na pochopenie a ľahšie sa udržiavajú.

***O - Open/Closed Principle (Princíp otvorenosti a uzavretosti)***

- Čo to je? Softvérové entity (triedy, moduly) by mali byť otvorené pre rozšírenie, ale uzavreté pre modifikáciu.

1. `Strategy Pattern:` Keď chceme pridať nový spôsob výpočtu ceny za dopravu (napr. `DopravaPodlaVzdialenostiStrategy`),
   vytvoríme novú triedu. Vôbec nemusíme meniť existujúci a otestovaný kód v triede `Order` alebo `OrderServiceImpl`.
2. `Observer Pattern:` Keď chceme pridať nový notifikačný kanál (napr. `KitchenDisplayObserver`), vytvoríme novú triedu
   a
   iba ju zaregistrujeme. Nemusíme meniť ani riadok v `OrderServiceImpl`.
3. `Factory Pattern:` Keď chceme pridať nový typ produktu (napr. `Dezert`), vytvoríme novú triedu Dezert a novú továreň
   `DezertFactory`. Zvyšok systému zostáva bez zmeny.

- ***Prečo?*** Pretože pridávanie novej funkcionality je bezpečné. Rozširujeme systém písaním nového kódu, nie úpravou
  starého, ktorý už funguje. Tým sa výrazne znižuje riziko zanesenia nových chýb do existujúceho systému.

***L - Liskov Substitution Principle (Liskovovej princíp substitúcie)***

- Čo to je? Podtypy musia byť zameniteľné za svoje bázové typy bez toho, aby sa narušila správnosť programu.

1. `Product interface:` Všade tam, kde náš kód očakáva objekt typu Product (napríklad v `OrderItem`), môžeme bez
   problémov
   podstrčiť inštanciu Food alebo Drink. Metóda `product.getCena()` bude fungovať správne pre oba typy.
2. `DeliveryCostStrategy interface:` Trieda `Order` pracuje s rozhraním `DeliveryCostStrategy`. Je jej úplne jedno, či
   je konkrétna implementácia `FixedFeeStrategy` alebo `ThresholdDeliveryStrategy`. Vždy iba zavolá metódu
   `strategy.calculate( this)` a očakáva, že dostane platný `BigDecimal`.

- ***Prečo?*** Toto je základný kameň polymorfizmu. Umožňuje nám písať flexibilný kód, ktorý pracuje s abstrakciami a
  nemusí riešiť konkrétne detaily jednotlivých implementácií.

***I - Interface Segregation Principle (Princíp segregácie rozhraní)***

- ***Čo to je?*** Je lepšie mať viacero malých, špecifických rozhraní, ako jedno veľké, všeobecné. Klienti by nemali byť
  nútení závisieť od metód, ktoré nepoužívajú.
-

1. Naše rozhrania sú malé: `ProductRepository` definuje iba operácie pre produkty. `OrderRepository` iba pre objednávky.
   `Observer` má iba jednu metódu update. Nevytvorili sme jedno obrovské rozhranie IDatabase so všetkými možnými
   metódami.
2. Oddelenie `Subject` a `Observer:` Namiesto toho, aby sme mali jedno rozhranie `NotificationManager`, máme dve malé,
   cielené rozhrania, z ktorých každé popisuje jednu rolu v komunikácii.

- ***Prečo?*** Udržuje to náš kód čistý a závislosti minimálne. Trieda, ktorá potrebuje iba ukladať produkty, nemusí
  vedieť nič o metódach na prácu s objednávkami.

***D - Dependency Inversion Principle (Princíp inverzie závislostí)***

- ***Čo to je?*** Moduly vyššej úrovne by nemali závisieť od modulov nižšej úrovne. Obidva by mali závisieť od
  abstrakcií. Abstrakcie by nemali závisieť od detailov, ale detaily by mali závisieť od abstrakcií.

1. `OrderServiceImpl` a repozitáre: Toto je náš najlepší príklad. `OrderServiceImpl` (modul vyššej úrovne) nezávisí od
   konkrétnej triedy `InMemoryOrderRepository` (detail, modul nižšej úrovne). Namiesto toho závisí od rozhrania
   `OrderRepository (abstrakcia)`.

```java
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository; // Závislosť na ABSTRAKCII

    public OrderServiceImpl(OrderRepository orderRepository) { // ...
        this.orderRepository = orderRepository;
    }
}
```

- ***Prečo?*** Toto je kľúč k flexibilite a testovateľnosti. Umožňuje nám "vstreknúť" (inject) do servisu akúkoľvek
implementáciu repozitára. Dnes je to InMemory..., zajtra to môže byť PostgresRepository a pri testovaní
MockOrderRepository. Servis o tejto zmene vôbec nemusí vedieť, čo ho robí extrémne znovupoužiteľným a oddeleným od
detailov ukladania dát.