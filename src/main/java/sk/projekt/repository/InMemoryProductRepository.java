package sk.projekt.repository;

import sk.projekt.model.FoodType;
import sk.projekt.model.Product;

import java.util.*;
import java.util.stream.Collectors;

// Trieda implementuje kontrakt (metódy) zadefinovaný v rozhraní
public class InMemoryProductRepository implements ProductRepository {

    // Naša „databáza“ v pamäti. HashMap je ideálna pre rýchle vyhľadávanie podľa kľúča (ID).
    private final Map<String, Product> products = new HashMap<>();

    @Override
    public void save(Product product) {
        // Jednoducho vložíme produkt do mapy. Ak už existuje, prepíše sa.
        products.put(product.getId(), product);
        System.out.println("Produkt uložený: " + product.getNazov());
    }

    @Override
    public Optional<Product> findById(String id) {
        // Vrátime produkt z mapy. Optional.ofNullable sa postará o to,
        // že ak produkt neexistuje (mapa vráti null), výsledok bude Optional.empty().
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        // Vrátime všetky hodnoty z mapy ako nový ArrayList.
        return new ArrayList<>(products.values());
    }

    @Override
    public List<Product> findByFoodType(FoodType type) {
        return products.values().stream()
                .filter(product -> product.getFoodType() // 1. Zavoláme metódu priamo na rozhraní Product
                        .map(foodType -> foodType.equals(type)) // 2. Ak Optional nie je prázdny, porovnáme typ
                        .orElse(false)) // 3. Ak je Optional prázdny (pre Drink), vrátime false
                .collect(Collectors.toList());
    }
}
