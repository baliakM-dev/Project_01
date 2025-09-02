//package sk.projekt.Factory;
//
//import sk.projekt.model.Drink;
//import sk.projekt.model.Food;
//import sk.projekt.model.Product;
//
//import java.math.BigDecimal;
//import java.util.Set;
//
//public class ProduktFactory {
//
//    public static Product createProduct(String type, String id, String nazov, BigDecimal cena, int gramaz, int objemVMl, Set<String> alergeny) {
//        if ("food".equalsIgnoreCase(type)) {
//            return new Food(id, nazov, cena, gramaz, alergeny);
//        } else if ("drink".equalsIgnoreCase(type)) {
//            return new Drink(id, nazov, cena, objemVMl);
//        }
//        throw  new IllegalArgumentException("Invalid type");
//    }
//}