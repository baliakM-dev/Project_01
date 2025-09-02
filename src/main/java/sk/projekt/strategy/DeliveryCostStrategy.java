package sk.projekt.strategy;

import sk.projekt.model.Order;

import java.math.BigDecimal;

public interface DeliveryCostStrategy {
    BigDecimal calculate(Order order);
}
