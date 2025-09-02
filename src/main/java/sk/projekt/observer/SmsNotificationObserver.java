package sk.projekt.observer;

import sk.projekt.model.Order;

/**
 * Konkrétny Observer, ktorý simuluje odoslanie SMS notifikácie
 * pri zmene stavu objednávky.
 */
public class SmsNotificationObserver implements Observer {
    @Override
    public void update(Order order) {
        // Simulácia odoslania SMS
        System.out.printf(
                "SMS NOTIFIKÁCIA: Vas stav obj. %s je teraz %s.%n",
                order.getId().substring(0, 8),
                order.getStatus()
        );
    }
}
