package com.maletea.back.service;

import com.maletea.model.ItemRule;

import java.util.List;

/** Las categorías y los elementos con los que se genera la lista de cada viaje nuevo. */
public interface RuleService {

    /** Categorías en el orden en que se muestran. Siempre hay al menos una. */
    List<String> getCategories();

    void addCategory(String name);

    /** Cambia el nombre de la categoría y el de sus elementos predeterminados. */
    void renameCategory(String name, String newName);

    /** Solo se llama con categorías que no tienen elementos predeterminados. */
    void deleteCategory(String name);

    List<ItemRule> getRules();

    void addRule(ItemRule rule);

    void replaceRule(ItemRule rule, ItemRule newRule);

    void deleteRule(ItemRule rule);
}
