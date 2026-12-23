package com.maletea.back.service;

import com.maletea.model.ItemRule;
import com.maletea.model.QuantityMode;
import com.maletea.model.Season;
import com.maletea.model.TripType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static com.maletea.model.QuantityMode.PER_DAY;
import static com.maletea.model.QuantityMode.PER_PERSON;
import static com.maletea.model.QuantityMode.PER_TRIP;

/**
 * REGLAS DE EJEMPLO en memoria, para poder trabajar en las pantallas sin base de datos.
 * Las cantidades son inventadas: las sustituirán las reglas reales del grupo.
 */
public class DemoRuleService implements RuleService {

    private static final String CLOTHES = "Ropa";
    private static final String TOILETRIES = "Aseo";
    private static final String DOCUMENTS = "Documentación";
    private static final String ELECTRONICS = "Electrónica";
    private static final String FIRST_AID = "Botiquín";

    private static final Set<TripType> ANY_TYPE = EnumSet.allOf(TripType.class);
    private static final Set<Season> ANY_SEASON = EnumSet.allOf(Season.class);

    private final List<String> categories =
            new ArrayList<>(List.of(CLOTHES, TOILETRIES, DOCUMENTS, ELECTRONICS, FIRST_AID));
    private final List<ItemRule> rules = new ArrayList<>();

    public DemoRuleService() {
        add("Camisetas", CLOTHES, PER_DAY, 1);
        add("Ropa interior", CLOTHES, PER_DAY, 1);
        add("Calcetines", CLOTHES, PER_DAY, 1);
        add("Pantalones", CLOTHES, PER_PERSON, 2);
        add("Bañador", CLOTHES, PER_PERSON, 2, Set.of(TripType.BEACH), ANY_SEASON);
        add("Chanclas", CLOTHES, PER_PERSON, 1, Set.of(TripType.BEACH), ANY_SEASON);
        add("Toalla de playa", CLOTHES, PER_PERSON, 1, Set.of(TripType.BEACH), ANY_SEASON);
        add("Calzado cómodo", CLOTHES, PER_PERSON, 1, Set.of(TripType.CITY), ANY_SEASON);
        add("Botas de montaña", CLOTHES, PER_PERSON, 1, Set.of(TripType.MOUNTAIN), ANY_SEASON);
        add("Chubasquero", CLOTHES, PER_PERSON, 1, Set.of(TripType.MOUNTAIN), ANY_SEASON);
        add("Abrigo", CLOTHES, PER_PERSON, 1, ANY_TYPE, Set.of(Season.WINTER));
        add("Gorro y guantes", CLOTHES, PER_PERSON, 1, ANY_TYPE, Set.of(Season.WINTER));
        add("Cepillo de dientes", TOILETRIES, PER_PERSON, 1);
        add("Pasta de dientes", TOILETRIES, PER_TRIP, 1);
        add("Desodorante", TOILETRIES, PER_PERSON, 1);
        // Dos reglas para el mismo elemento: a la playa siempre, y a los demás sitios solo en verano.
        add("Protector solar", TOILETRIES, PER_TRIP, 1, Set.of(TripType.BEACH), ANY_SEASON);
        add("Protector solar", TOILETRIES, PER_TRIP, 1,
                Set.of(TripType.CITY, TripType.MOUNTAIN), Set.of(Season.SUMMER));
        add("DNI o pasaporte", DOCUMENTS, PER_PERSON, 1);
        add("Tarjeta sanitaria", DOCUMENTS, PER_PERSON, 1);
        add("Billetes y reservas", DOCUMENTS, PER_TRIP, 1);
        add("Cargador del móvil", ELECTRONICS, PER_PERSON, 1);
        add("Batería externa", ELECTRONICS, PER_TRIP, 1);
        add("Medicación habitual", FIRST_AID, PER_PERSON, 1);
        add("Tiritas", FIRST_AID, PER_TRIP, 1);
    }

    private void add(String name, String category, QuantityMode mode, int amount) {
        add(name, category, mode, amount, ANY_TYPE, ANY_SEASON);
    }

    private void add(String name, String category, QuantityMode mode, int amount,
                     Set<TripType> types, Set<Season> seasons) {
        rules.add(new ItemRule(name, category, types, seasons, mode, amount));
    }

    @Override
    public List<String> getCategories() {
        return categories;
    }

    @Override
    public void addCategory(String name) {
        categories.add(name);
    }

    @Override
    public void renameCategory(String name, String newName) {
        categories.set(categories.indexOf(name), newName);
        rules.replaceAll(rule -> rule.category().equals(name)
                ? new ItemRule(rule.name(), newName, rule.types(), rule.seasons(), rule.mode(), rule.amount())
                : rule);
    }

    @Override
    public void deleteCategory(String name) {
        categories.remove(name);
    }

    @Override
    public List<ItemRule> getRules() {
        return rules;
    }

    @Override
    public void addRule(ItemRule rule) {
        rules.add(rule);
    }

    @Override
    public void replaceRule(ItemRule rule, ItemRule newRule) {
        rules.set(rules.indexOf(rule), newRule);
    }

    @Override
    public void deleteRule(ItemRule rule) {
        rules.remove(rule);
    }
}
