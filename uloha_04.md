## Úloha č. 4: Menu ako Singleton

**Problém:**
Vo vašej aplikácii budete pravdepodobne potrebovať iba jednu jedinú inštanciu triedy `Menu`. Je to centrálny `katalóg`
všetkých vašich tovární. Vytvárať `new Menu()` na viacerých miestach by bolo zbytočné a mohlo by viesť k
nekonzistenciám.

**Riešenie:**
Použijeme návrhový vzor `Singleton`, ktorý zabezpečí, že trieda `Menu` bude mať vždy iba jednu inštanciu v celej
aplikácii.

Je to veľmi jednoduchá úprava:
1. Urobíme konštruktor Menu privátnym. 
2. Vytvoríme private static final inštanciu samej seba. 
3. Poskytneme public static metódu getInstance(), ktorá túto jedinú inštanciu vráti.
```java
/**
 * Trieda Menu funguje ako centrálny bod pre vytváranie všetkých typov produktov.
 * Je implementovaná ako Singleton, aby sa zabezpečilo, že v celej aplikácii
 * existuje iba jedna inštancia tohto centrálneho registra tovární.
 */
public final class Menu {

    // 2. Vytvoríme jednu, finálnu inštanciu priamo pri štarte.
    private static final Menu INSTANCE = new Menu();

    private final Map<String, IProductFactory> factories = new HashMap<>();

    // 1. Konštruktor je teraz PRIVÁTNY, nedá sa volať zvonku.
    private Menu() {
        // Zaregistrujeme si všetky naše továrne priamo tu
        factories.put("food", new FoodFactory());
        factories.put("drink", new DrinkFactory());
    }

    // 3. Poskytneme verejnú statickú metódu na získanie tejto jedinej inštancie.
    public static Menu getInstance() {
        return INSTANCE;
    }

    /**
     * Vytvorí produkt na základe typu a poskytnutých parametrov.
     * @param type Typ produktu (napr. "food", "drink")
     * @param params Objekt s parametrami pre vytvorenie
     * @return Vytvorený produkt
     */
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
public static void main(String[] args) {
    // Starý spôsob:
    // Menu menu = new Menu();

    // Nový, správny spôsob so Singletonom:
    Menu menu = Menu.getInstance();
}
```