package sk.projekt.Factory;

import sk.projekt.model.FoodType;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;

/**
 * Kontajner pre parametre potrebné na vytvorenie akéhokoľvek produktu.
 * Používa sa ako DTO (Data Transfer Object) pre Factory vzor.
 * Je to nemenný objekt vytváraný pomocou vnoreného Builder-a.
 */
public final class ProductCreationParameters {
    private final String id;
    private final String nazov;
    private final BigDecimal cena;
    private final int gramaz;
    private final int objemVMl;
    private final Set<String> alergeny;
    private final FoodType foodType;

    private ProductCreationParameters(Builder builder) {
        this.id = builder.id;
        this.nazov = builder.nazov;
        this.cena = builder.cena;
        this.gramaz = builder.gramaz;
        this.objemVMl = builder.objemVMl;
        this.alergeny = builder.alergeny;
        this.foodType = builder.foodType;
    }

    // Gettery pre všetky parametre...
    public String getId() { return id; }
    public String getNazov() { return nazov; }
    public BigDecimal getCena() { return cena; }
    public int getGramaz() { return gramaz; }
    public int getObjemVMl() { return objemVMl; }
    public Set<String> getAlergeny() { return alergeny; }
    public FoodType getFoodType() { return foodType; }

    /**
     * Builder pre pohodlné a čitateľné vytváranie inštancií ProductCreationParameters.
     */
    public static class Builder {
        private String id;
        private final String nazov;
        private final BigDecimal cena;
        private int gramaz = 0;
        private int objemVMl = 0;
        private Set<String> alergeny = Collections.emptySet();
        private FoodType foodType;

        public Builder(String nazov, BigDecimal cena) {
            this.id = UUID.randomUUID().toString(); // ID si môžeme generovať tu
            this.nazov = nazov;
            this.cena = cena;
        }

        public Builder withGramaz(int gramaz) {
            this.gramaz = gramaz;
            return this;
        }

        public Builder withObjemVMl(int objemVMl) {
            this.objemVMl = objemVMl;
            return this;
        }

        public Builder withAlergeny(Set<String> alergeny) {
            this.alergeny = alergeny;
            return this;
        }
        public Builder withFoodType(FoodType foodType) {
            this.foodType = foodType;
            return this;
        }

        public ProductCreationParameters build() {
            return new ProductCreationParameters(this);
        }
    }
}