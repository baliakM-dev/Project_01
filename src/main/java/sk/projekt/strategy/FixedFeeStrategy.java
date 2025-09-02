package sk.projekt.strategy;

import sk.projekt.model.Order;

import java.math.BigDecimal;

public class FixedFeeStrategy implements DeliveryCostStrategy {
    private final BigDecimal fixedFee;

    public FixedFeeStrategy(BigDecimal fixedFee) {
        // OPRAVA: Priraďte hodnotu z parametra, nie napevno
        this.fixedFee = fixedFee;
    }

    @Override
    public BigDecimal calculate(Order order) {
        return fixedFee;
    }
}