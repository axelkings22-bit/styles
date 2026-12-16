package dev.mipack;

import java.util.List;

/** Un color; "border" agrega un marco brillante (solo se nota bien en bloques). */
public record Style(String id, String name, int rgb, boolean border) {
    public static final List<Style> ALL = List.of(
            new Style("default", "Normal", 0, false),
            new Style("red", "Rojo", 0xE0303A, false),
            new Style("orange", "Naranja", 0xF28C28, false),
            new Style("yellow", "Oro", 0xF2D024, false),
            new Style("lime", "Lima", 0x8CD62C, false),
            new Style("mint", "Menta", 0x52D9A5, false),
            new Style("aqua", "Aqua", 0x28C8D8, false),
            new Style("blue", "Azul", 0x3A62E8, false),
            new Style("purple", "Morado", 0x8E4AE0, false),
            new Style("pink", "Rosa", 0xF070B8, false),
            new Style("silver", "Plata", 0xB8C0CC, false),
            new Style("dark", "Negro", 0x45454F, false),
            new Style("red_b", "Rojo+", 0xE0303A, true),
            new Style("aqua_b", "Aqua+", 0x28C8D8, true),
            new Style("purple_b", "Mora+", 0x8E4AE0, true),
            new Style("lime_b", "Lima+", 0x8CD62C, true));

    public static Style byId(String id) {
        return ALL.stream().filter(s -> s.id.equals(id)).findFirst().orElse(ALL.get(0));
    }
}
