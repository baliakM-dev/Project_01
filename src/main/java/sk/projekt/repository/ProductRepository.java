package sk.projekt.repository;

import sk.projekt.model.FoodType;
import sk.projekt.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    void save(Product product);
    Optional<Product> findById(String id);
    List<Product> findAll();
    /**
     * Nájde všetky produkty, ktoré sú typu Food a zhodujú sa s daným typom jedla.
     * @param type Typ jedla (napr. PIZZA), podľa ktorého sa filtruje.
     * @return Zoznam nájdených produktov.
     */
    List<Product> findByFoodType(FoodType type);
}
