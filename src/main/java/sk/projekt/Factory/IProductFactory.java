package sk.projekt.Factory;

import sk.projekt.model.Product;

/**
 * Spoločné rozhranie pre všetky továrne na produkty.
 * Definuje jednotný spôsob, ako vytvárať produkty, pričom ako vstup slúži Parameter Object.
 */
public interface IProductFactory {
    /**
     * Vytvorí inštanciu produktu.
     * @param params Objekt obsahujúci všetky potrebné dáta na vytvorenie produktu.
     * @return Nová inštancia triedy implementujúcej Product.
     */
    Product createProduct(ProductCreationParameters params);
}
