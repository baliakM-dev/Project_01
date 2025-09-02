package sk.projekt.Factory;

import sk.projekt.model.Food;
import sk.projekt.model.Product;

/**
 * Konkrétna továreň zodpovedná za vytváranie objektov triedy Food.
 */
public class FoodFactory implements IProductFactory{

    @Override
    public Product createProduct(ProductCreationParameters params) {
        // Zoberieme si iba relevantné parametre
        return new Food(
                params.getId(),
                params.getNazov(),
                params.getCena(),
                params.getGramaz(),
                params.getAlergeny(),
                params.getFoodType()
        );
    }
}
