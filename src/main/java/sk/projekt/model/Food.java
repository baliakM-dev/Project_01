package sk.projekt.model;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

/**
 * Reprezentuje produkt typu Jedlo. Je to nemenný (immutable) dátový objekt.
 * Jeho stav je nastavený pri vytváraní a neskôr sa nemôže zmeniť.
 */
public final class Food implements Product {
    private final String id;
    private final String nazov;
    private final BigDecimal cena;
    private final int gramaz;
    private final Set<String> alergeny;
    private final FoodType foodType;

    /**
     * Konštruktor pre vytvorenie inštancie Jedla.
     * @param id unikátny identifikátor
     * @param nazov názov jedla
     * @param cena cena jedla
     * @param gramaz hmotnosť v gramoch
     * @param alergeny nemenný set alergénov
     * @param foodType povinný typ jedla (napr. PIZZA)
     */
    public Food(String id, String nazov, BigDecimal cena, int gramaz, Set<String> alergeny, FoodType foodType) {
        this.id = id;
        this.nazov = nazov;
        this.cena = cena;
        this.gramaz = gramaz;
        this.alergeny = Set.copyOf(alergeny);
        this.foodType = foodType; // Priame priradenie
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getNazov() {
        return this.nazov;
    } // Vracia skutočný názov

    @Override
    public BigDecimal getCena() {
        return this.cena;
    } // Vracia skutočnú cenu

    public int getGramaz() {
        return gramaz;
    }

    public Set<String> getAlergeny() {
        return alergeny;
    }

    // Getter teraz vracia priamo typ, ale v rozhraní je definovaný ako Optional
    // Aha, tu je dôležitý detail. Musíme zosúladiť návratové typy.
    // Metóda v triede Food musí tiež vracať Optional<FoodType>.
    @Override
    public Optional<FoodType> getFoodType() {
        return Optional.of(this.foodType);
    }

    /**
     * Poskytuje textovú reprezentáciu objektu Food.
     */
    @Override
    public String toString() {
        return "Food{" +
                "id='" + id + '\'' +
                ", nazov='" + nazov + '\'' +
                ", cena=" + cena +
                ", gramaz=" + gramaz +
                ", alergeny=" + alergeny +
                ", foodType=" + foodType.name() + // <-- OPRAVENÉ: Použijeme .name() priamo na enume
                '}';
    }
}
