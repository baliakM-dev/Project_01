package sk.projekt.strategy;

import sk.projekt.model.Order;

import java.math.BigDecimal;

public class FreeDeliveryStrategy implements DeliveryCostStrategy{
    @Override
    public BigDecimal calculate(Order order) {
        return BigDecimal.ZERO;
    }
}
