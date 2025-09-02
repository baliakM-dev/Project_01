package sk.projekt.model;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Kontrakt, ktorý definuje základné vlastnosti každého produktu v systéme.
 * Každá trieda, ktorá chce byť považovaná za produkt, musí implementovať toto rozhranie.
 */
public interface Product {
    /**
     * @return Unikátny identifikátor produktu.
     */
    String getId();

    /**
     * @return Názov produktu.
     */
    String getNazov();

    /**
     * @return Cena produktu vo formáte BigDecimal pre finančnú presnosť.
     */
    BigDecimal getCena();

    /**
     * Vráti typ jedla, ak je tento produkt jedlo.
     * Pre produkty, ktoré nie sú jedlom (napr. Nápoj), vráti prázdny Optional.
     * @return Optional obsahujúci FoodType, alebo Optional.empty().
     */
    default Optional<FoodType> getFoodType() {
        return Optional.empty();
    }
}