package sk.projekt.service;

import sk.projekt.model.Order;
import sk.projekt.model.OrderItem;
import sk.projekt.model.OrderStatus;
import sk.projekt.model.User;
import sk.projekt.observer.Subject;
import sk.projekt.strategy.DeliveryCostStrategy;

import java.util.List;

// Rozhranie teraz rozširuje aj Subject, takže každý OrderService musí vedieť pracovať s observermi
public interface OrderService extends Subject {
    /**
     * Vytvorí a uloží novú objednávku s použitím špecifikovanej stratégie pre dopravu.
     * @param user Zákazník, ktorý vytvára objednávku.
     * @param items Zoznam položiek v objednávke.
     * @param deliveryStrategy Stratégia na výpočet ceny dopravy.
     * @return Vytvorená a uložená objednávka.
     */
    Order placeOrder(User user, List<OrderItem> items, DeliveryCostStrategy deliveryStrategy);

    /**
     * Preťažená metóda, ktorá navyše umožňuje pridať poznámku k objednávke.
     * @param user Zákazník, ktorý vytvára objednávku.
     * @param items Zoznam položiek v objednávke.
     * @param notes Voliteľná poznámka k objednávke.
     * @param deliveryStrategy Stratégia na výpočet ceny dopravy.
     * @return Vytvorená a uložená objednávka.
     */
    Order placeOrder(User user, List<OrderItem> items, String notes, DeliveryCostStrategy deliveryStrategy);

    /**
     * Nová metóda na zmenu stavu
     * @param orderId identifikátor objednávky
     * @param newStatus nový status zmena stavu objednávky
     * @return zmenený stav objednávky
     */
    Order updateOrderStatus(String orderId, OrderStatus newStatus);
}
