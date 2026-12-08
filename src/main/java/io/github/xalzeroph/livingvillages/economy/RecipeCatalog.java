package io.github.xalzeroph.livingvillages.economy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Host recipe registry indexed by resources it can produce in net quantities. */
public final class RecipeCatalog {
    private final Map<String, Recipe> recipes;
    private final Map<String, List<String>> producers;

    public RecipeCatalog(Map<String, Recipe> recipes) {
        this.recipes = Map.copyOf(recipes);
        var index = new HashMap<String, List<String>>();
        this.recipes.forEach((id, recipe) -> {
            for (var material : recipe.materials()) {
                if (material.net() > 0) {
                    index.computeIfAbsent(material.resource(), key -> new ArrayList<>()).add(id);
                }
            }
        });
        index.replaceAll((resource, ids) -> List.copyOf(ids));
        producers = Map.copyOf(index);
    }

    public Optional<Recipe> find(String id) {
        return Optional.ofNullable(recipes.get(id));
    }

    /** No full registry scan is required to find candidate production recipes. */
    public List<String> producersOf(String resource) {
        return producers.getOrDefault(resource, List.of());
    }

    public Map<String, Recipe> recipes() {
        return recipes;
    }
}
