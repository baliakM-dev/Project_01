package sk.projekt.repository;

import sk.projekt.model.Order;
import sk.projekt.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

// Trieda implementuje kontrakt (metody) zadefinovane v rozhrani
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> orders = new HashMap<>();

    @Override
    public void save(Order order) {
        orders.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(String id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order> findByUser(User user) {
        // Logická oprava:
        // Prejdeme všetky hodnoty v mape (všetky objednávky)
        // a vyfiltrujeme iba tie, ktorých ID používateľa sa zhoduje s ID hľadaného používateľa.
        return orders.values().stream()
                .filter(order -> order.getUser().getId().equals(user.getId()))
                .collect(Collectors.toList());
    }
}
