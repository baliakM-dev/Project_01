package sk.projekt.Factory;

import sk.projekt.model.Drink;
import sk.projekt.model.Product;

/**
 * Konkrétna továreň zodpovedná za vytváranie objektov triedy Drink.
 */
public class DrinkFactory implements IProductFactory{

    @Override
    public Product createProduct(ProductCreationParameters params) {
        // A tu si zoberieme tie svoje
        return new Drink(
                params.getId(),
                params.getNazov(),
                params.getCena(),
                params.getObjemVMl()
        );
    }
}