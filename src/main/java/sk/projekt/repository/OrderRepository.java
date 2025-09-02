package sk.projekt.repository;

import sk.projekt.model.Order;
import sk.projekt.model.User;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(String id);
    List<Order> findByUser(User user);
}
