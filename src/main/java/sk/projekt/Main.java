package sk.projekt;

import sk.projekt.Factory.Menu;
import sk.projekt.Factory.ProductCreationParameters;
import sk.projekt.model.*;
import sk.projekt.observer.EmailNotificationObserver;
import sk.projekt.observer.Observer;
import sk.projekt.observer.SmsNotificationObserver;
import sk.projekt.repository.InMemoryOrderRepository;
import sk.projekt.repository.InMemoryProductRepository;
import sk.projekt.repository.OrderRepository;
import sk.projekt.repository.ProductRepository;
import sk.projekt.service.OrderService;
import sk.projekt.service.OrderServiceImpl;
import sk.projekt.strategy.DeliveryCostStrategy;
import sk.projekt.strategy.FixedFeeStrategy;
import sk.projekt.strategy.FreeDeliveryStrategy;
import sk.projekt.strategy.ThresholdDeliveryStrategy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
//      ========1. PRÍPRAVA A KONFIGURÁCIA========
        ProductRepository productRepository = new InMemoryProductRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        OrderService orderService = new OrderServiceImpl(productRepository, orderRepository);
        Menu menu = Menu.getInstance(); // SINGLETON MENU

//      ========2. PRÍPRAVA OBSERVEROV========
        Observer emailObserver = new EmailNotificationObserver();
        Observer smsObserver = new SmsNotificationObserver();

//      ========3. REGISTRÁCIA OBSERVEROV DO SERVISU========
        orderService.registerObserver(emailObserver);
        orderService.registerObserver(smsObserver);

//      ========4. VYTVORENIE USERA (ZÁKAZNÍKA)========
        User jano = new User("user1", "Jano Novak", "Hlavna 1, Bratislava");
        User viki = new User("user2", "Viki viki", "Spajza 1, Presov");

//      ========5. VYTVORENIE JEDLA PIZZA A NAPOJA COCA COLA========
        ProductCreationParameters pizzaParams = new ProductCreationParameters.Builder("Quatro formagi",
                new BigDecimal(9.90))
                .withGramaz(500)
                .withAlergeny(Set.of("lepok", "mlieko"))
                .withFoodType(FoodType.PIZZA)
                .build();

        ProductCreationParameters soupParams = new ProductCreationParameters.Builder("Slepačí vývar",
                new BigDecimal("3.50"))
                .withGramaz(300)
                .withAlergeny(Set.of("zeler"))
                .withFoodType(FoodType.SOUP) // <<< Nastavíme typ
                .build();

        ProductCreationParameters colaParams = new ProductCreationParameters.Builder(
                "Coca-Cola",
                new BigDecimal("1.50"))
                .withObjemVMl(500)
                .build();

//      ========6. POŽIADAME MENU, ABY NÁM VYTVORILO PRODUKT TYPU FOOD A DRINK========
        Product pizza = menu.createProduct("food", pizzaParams);
        Product soup = menu.createProduct("food", soupParams);
        Product cola = menu.createProduct("drink", colaParams);

        System.out.println("======= VYTVORENÉ MENU =======");
        System.out.println("Vytvorené: " + pizza.getNazov() + " " + pizza.getFoodType().map(Enum::name).orElse(""));
        System.out.println("Vytvorené: " + soup.getNazov() + " " + soup.getFoodType().map(Enum::name).orElse(""));
        System.out.println("Vytvorené: " + cola.getNazov() + " " + cola.getFoodType().map(Enum::name).orElse(""));

        System.out.println("\n");

//      ========7. PRIPRAVIME SI POCET POLOZIEK KTORE SI CHCE USER OBJEDNAT========
        List<OrderItem> janovePolozky = List.of(
                new OrderItem(pizza, 2),
                new OrderItem(soup, 2),
                new OrderItem(cola, 2)
        );

//     ========8. VYTVORENIE KONKRÉTNUYCH STRATÉGIÍ========
        DeliveryCostStrategy standardnaDoprava = new FixedFeeStrategy(new BigDecimal("3.50"));
        DeliveryCostStrategy dopravaZdarmaNad50 = new ThresholdDeliveryStrategy(new BigDecimal("50.00"), new BigDecimal("7.00"));
        DeliveryCostStrategy dopravaZdarma = new FreeDeliveryStrategy();

//      ========9. PRVÁ OBJEDNÁVKA========
        System.out.println("======= Vytváram malú objednávku pre Jana ======= \n");
        /*
         * Jano si objednal dve pizze teda 2 x 9.90 = 19,80
         * a jednu colu 1.5
         * spolu 21,30
         */
        List<OrderItem> janovaObjednavka = List.of(new OrderItem(pizza, 2),
                new OrderItem(cola, 1));

        Order malaObjednavka = orderService.placeOrder(jano, janovaObjednavka, null, dopravaZdarmaNad50);

        System.out.println("\n");
        System.out.println("======= Detail Janovej objednávky ======= \n");
        System.out.printf("Cena položiek: %.2f EUR%n", malaObjednavka.vypocitajCenuPoloziek());
        System.out.println(dopravaZdarmaNad50);
        System.out.printf("Finálna cena s dopravou: %.2f EUR%n", malaObjednavka.vypocitajFinalnuCenu());
        System.out.println(malaObjednavka);

//      ========9. SIMULACIA OBSERVER NOTIFIKACIE========
        System.out.println("\n");
        System.out.println("======= Kuchyňa začala pripravovať objednávku zmena stavu IN_PROGRESS ======= \n");
        Order vPriprave = orderService.updateOrderStatus(malaObjednavka.getId(), OrderStatus.IN_PROGRESS);
        System.out.println(vPriprave);

        System.out.println("\n");
        System.out.println("======= Kuriér prevzal objednávku ======= \n");
        Order odoslana = orderService.updateOrderStatus(vPriprave.getId(), OrderStatus.SHIPPED);
        System.out.println(odoslana);

        System.out.println("\n");
        System.out.println("======= Kuriér doručil objednávku ======= \n");
        Order dorucena = orderService.updateOrderStatus(vPriprave.getId(), OrderStatus.DELIVERED);
        System.out.println(dorucena);

//      ========10. DRUHÁ OBJEDNÁVKA========
        System.out.println("======= Vytváram veľkú objednávku pre Viki ======= \n");
        List<OrderItem> vikinaObjednavka = List.of(
                new OrderItem(pizza, 7),
                new OrderItem(cola, 10),
                new OrderItem(soup, 5));

        Order velkaObjednavka = orderService.placeOrder(viki, vikinaObjednavka, "Prosim bez cibule a chleba", dopravaZdarmaNad50);

        System.out.println("\n");
        System.out.println("======= Detail Vikinej objednávky ======= \n");
        System.out.printf("Cena položiek: %.2f EUR%n", velkaObjednavka.vypocitajCenuPoloziek());
        System.out.println(dopravaZdarmaNad50);
        System.out.printf("Finálna cena s dopravou: %.2f EUR%n", velkaObjednavka.vypocitajFinalnuCenu());
        System.out.println(velkaObjednavka);

//      ========9. SIMULACIA OBSERVER NOTIFIKACIE========
        System.out.println("\n");
        System.out.println("======= Kuchyňa začala pripravovať objednávku zmena stavu IN_PROGRESS ======= \n");
        Order vPriprave2 = orderService.updateOrderStatus(velkaObjednavka.getId(), OrderStatus.IN_PROGRESS);
        System.out.println(vPriprave);

        System.out.println("\n");
        System.out.println("======= Kuriér prevzal objednávku ======= \n");
        Order odoslana2 = orderService.updateOrderStatus(vPriprave2.getId(), OrderStatus.SHIPPED);
        System.out.println(odoslana);

        System.out.println("\n");
        System.out.println("======= Kuriér doručil objednávku ======= \n");
        Order dorucena2 = orderService.updateOrderStatus(vPriprave2.getId(), OrderStatus.DELIVERED);
        System.out.println(dorucena2);

    }
}