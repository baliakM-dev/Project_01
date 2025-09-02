package sk.projekt.observer;

import sk.projekt.model.Order;

/**
 * Konkrétny Observer, ktorý simuluje odoslanie emailovej notifikácie
 * pri zmene stavu objednávky.
 */
public class EmailNotificationObserver implements Observer {
    @Override
    public void update(Order order) {
        // Simulácia odoslania emailu
        System.out.printf(
                "EMAIL NOTIFIKÁCIA: Stav objednávky %s pre zákazníka %s sa zmenil na: %s%n",
                order.getId().substring(0, 8),
                order.getUser().getName(),
                order.getStatus()
        );
    }
}
