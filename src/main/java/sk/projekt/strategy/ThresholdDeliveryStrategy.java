package sk.projekt.strategy;

import sk.projekt.model.Order;

import java.math.BigDecimal;

public class ThresholdDeliveryStrategy implements DeliveryCostStrategy {
    private final BigDecimal threshold; // Hranica pre dopravu zdarma
    private final BigDecimal deliveryFee; // Poplatok, ak je cena pod hranicou

    // Konštruktor upravíme, aby bol jasnejší
    public ThresholdDeliveryStrategy(BigDecimal threshold, BigDecimal deliveryFee) {
        this.threshold = threshold;
        this.deliveryFee = deliveryFee;
    }

    @Override
    public BigDecimal calculate(Order order) {
        // ZÍSKAME IBA CENU POLOŽIEK - TÝMTO PRERUŠÍME CYKLUS
        BigDecimal cenaPoloziek = order.vypocitajCenuPoloziek();

        // OPRAVENÁ LOGIKA:
        // Ak je cena položiek väčšia alebo rovná ako prahová hodnota...
        if (cenaPoloziek.compareTo(threshold) >= 0) {
            return BigDecimal.ZERO; // ... doprava je zadarmo.
        } else {
            return deliveryFee; // … inak platí bežný poplatok.
        }
    }

    @Override
    public String toString() {
        return String.format(
                "Doprava zdarma je nad: %.2f EUR | Cena dopravy je: %.2f EUR",
                threshold,
                deliveryFee
                );
    }
}