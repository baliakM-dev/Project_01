package sk.projekt.model;

/**
 * Reprezentuje možné stavy, v ktorých sa môže objednávka nachádzať.
 */
public enum OrderStatus {
    NEW,
    IN_PROGRESS,
    SHIPPED,
    DELIVERED,
    CANCELED;
}
