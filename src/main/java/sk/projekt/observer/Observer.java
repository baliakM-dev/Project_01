package sk.projekt.observer;

import sk.projekt.model.Order;

/**
 * Rozhranie pre všetkých „pozorovateľov“ (alebo Listenerov).
 * Definuje jedinú metódu update, ktorá sa zavolá, keď Subjekt oznámi zmenu.
 */
public interface Observer {
    /**
     * Metóda, ktorú volá Subjekt, aby informoval Observera o zmene stavu.
     * @param order Objekt objednávky, ktorá prešla zmenou.
     */
    void update(Order order);
}
