package sk.projekt.observer;

import sk.projekt.model.Order;

/**
 * Rozhranie pre "subjekt", ktorý je pozorovaný.
 * Definuje metódy na registráciu, odobratie a notifikáciu pozorovateľov.
 */
public interface Subject {
    /**
     * Zaregistruje nového pozorovateľa.
     * @param observer Pozorovateľ, ktorý bude prihlásený na odber notifikácií.
     */
    void registerObserver(Observer observer);

    /**
     * Odstráni existujúceho pozorovateľa.
     * @param observer Pozorovateľ, ktorý bude odhlásený z odberu.
     */
    void removeObserver(Observer observer);

    /**
     * Informuje všetkých zaregistrovaných pozorovateľov o zmene.
     * @param order Objekt, ktorého stav sa zmenil a o ktorom treba informovať.
     */
    void notifyObservers(Order order);
}
