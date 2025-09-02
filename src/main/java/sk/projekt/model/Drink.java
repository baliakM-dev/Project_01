package sk.projekt.model;

import java.math.BigDecimal;

/**
 * Reprezentuje produkt typu Nápoj. Je to nemenný (immutable) dátový objekt.
 */
public final class Drink implements Product{
    private final String id;
    private final String nazov;
    private final BigDecimal cena;
    private final int objemVMl;

    /**
     * Konštruktor pre vytvorenie inštancie Nápoja.
     * @param id unikátny identifikátor
     * @param nazov názov nápoja
     * @param cena cena nápoja
     * @param objemVMl objem nápoja v mililitroch
     */
    public Drink(String id, String nazov, BigDecimal cena, int objemVMl) {
        this.id = id;
        this.nazov = nazov;
        this.cena = cena;
        this.objemVMl = objemVMl;
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getNazov() { return this.nazov; }

    @Override
    public BigDecimal getCena() { return this.cena; }

    public int getObjemVMl() { return objemVMl; }

    @Override
    public String toString() {
        return "Drink{" +
                "id='" + id + '\'' +
                ", nazov='" + nazov + '\'' +
                ", cena=" + cena +
                ", objemVMl=" + objemVMl +
                '}';
    }
}
