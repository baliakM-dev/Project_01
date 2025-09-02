package sk.projekt.Factory;

import sk.projekt.model.Product;

import java.util.HashMap;
import java.util.Map;

/**
 * Trieda Menu funguje, ako centrálny bod pre vytváranie všetkých typov produktov.
 * Je implementovaná, ako Singleton, aby sa zabezpečilo, že v celej aplikácii
 * existuje iba jedna inštancia tohto centrálneho registra tovární.
 */
public class Menu {

    // 2. Vytvoríme jednu, finálnu inštanciu priamo pri štarte.
    private static final Menu INSTANCE = new Menu();
    private final Map<String, IProductFactory> factories = new HashMap<>();

    // 1. Konštruktor je teraz PRIVÁTNY, nedá sa volať zvonku.
    private Menu() {
        // Zaregistrujeme si všetky naše továrne priamo tu
        factories.put("food", new FoodFactory());
        factories.put("drink", new DrinkFactory());
    }

    /**
     * Poskytuje globálny prístupový bod k jedinej inštancii triedy Menu.
     * @return Singleton inštancia triedy Menu.
     */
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
