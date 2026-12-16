package dev.mipack;

import java.util.List;

/** Cada categoria cambia una o varias texturas originales del juego. */
public record Category(String id, String name, List<String> textures) {
    public static final List<Category> ALL = List.of(
            new Category("glowstone", "Glowstone", List.of("block/glowstone")),
            new Category("obsidian", "Obsidiana", List.of("block/obsidian")),
            new Category("stone", "Piedra", List.of("block/stone", "block/cobblestone")),
            new Category("apple", "Manzana", List.of("item/golden_apple")),
            new Category("pearl", "Perla", List.of("item/ender_pearl")),
            new Category("totem", "Totem", List.of("item/totem_of_undying")),
            new Category("sword", "Espada", List.of("item/diamond_sword", "item/netherite_sword")),
            new Category("pickaxe", "Pico", List.of("item/diamond_pickaxe", "item/netherite_pickaxe")),
            new Category("armor", "Armadura", List.of(
                    "item/diamond_chestplate", "item/diamond_helmet",
                    "item/diamond_leggings", "item/diamond_boots",
                    "entity/equipment/humanoid/diamond",
                    "entity/equipment/humanoid_leggings/diamond")));
}
