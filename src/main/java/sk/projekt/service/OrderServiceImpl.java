package sk.projekt.service;

import sk.projekt.model.Order;
import sk.projekt.model.OrderItem;
import sk.projekt.model.OrderStatus;
import sk.projekt.model.User;
import sk.projekt.observer.Observer;
import sk.projekt.repository.OrderRepository;
import sk.projekt.repository.ProductRepository;
import sk.projekt.strategy.DeliveryCostStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class OrderServiceImpl implements OrderService {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    // Zoznam všetkých, ktorí počúvajú na zmeny
    private final List<Observer> observers = new ArrayList<>();

    public OrderServiceImpl(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // ---Implementácia metód zo Subject rozhrania---
    @Override
    public void registerObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Order order) {
        // Jednoducho prejdeme všetkých prihlásených observerov a pošleme im aktualizáciu
        for (Observer observer : observers) {
            observer.update(order);
        }
    }

    /**
     * Implementácia základnej metódy. Volá detailnejšiu metódu s `notes` ako null.
     */
    @Override
    public Order placeOrder(User user, List<OrderItem> items, DeliveryCostStrategy deliveryStrategy) {
        return this.placeOrder(user, items, null, deliveryStrategy);
    }

    /**
     * Implementácia hlavnej metódy, ktorá robí všetku prácu.
     */
    @Override
    public Order placeOrder(User user, List<OrderItem> items, String notes, DeliveryCostStrategy deliveryStrategy) {
        if (user == null) throw new IllegalArgumentException("User can't be null");
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Items can't be empty");
        if (deliveryStrategy == null) throw new IllegalArgumentException("Delivery strategy can't be null");

        // Vytvoríme builder a posunieme mu VŠETKY potrebné informácie
        Order.OrderBuilder builder = Order.builder()
                .forUser(user)
                .withAddress(user.getAddress())
                .withDeliveryStrategy(deliveryStrategy) // <-- TOTO CHÝBALO
                .withNotes(notes);

        for (OrderItem item : items) {
            builder.addItem(item);
        }

        Order novaObjednavka = builder.build();
        orderRepository.save(novaObjednavka);

        System.out.println("Objednávka bola úspešne vytvorená a uložená.");
        notifyObservers(novaObjednavka);

        return novaObjednavka;
    }

    // ---Nová biznis metóda na zmenu stavu---
    @Override
    public Order updateOrderStatus(String orderId, OrderStatus newStatus) {
        // 1. Nájdi existujúcu objednávku, inak vyhoď chybu
        Order existingOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Objednávka s ID " + orderId + " nebola nájdená."));

        // 2. Vytvor novú inštanciu s upraveným stavom (kvôli nemennosti)
        // Použijeme builder, ale najprv ho naplníme dátami z existujúcej objednávky
        Order updatedOrder = Order.builder()
                .fromExisting(existingOrder) // Pomocná metóda na skopírovanie dát
                .withStatus(newStatus)
                .build();

        // 3. Ulož upravenú objednávku (prepíše tú pôvodnú)
        orderRepository.save(updatedOrder);

        // 4. A TERAZ TO PRICHÁDZA: Notifikuj všetkých, čo sa stalo!
        System.out.println("\n--- Notifikujem pozorovateľov o zmene stavu ---");
        notifyObservers(updatedOrder);

        // 5. Vráť upravenú objednávku
        return updatedOrder;
    }
}