package com.example.demonblades;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class DemonBladesMod implements ModInitializer {
    public static final String MOD_ID = "demonblades";

    public static final Item WATER_BLADE   = reg("water_blade",   BreathingBladeItem.Style.WATER);
    public static final Item FLAME_BLADE   = reg("flame_blade",   BreathingBladeItem.Style.FLAME);
    public static final Item THUNDER_BLADE = reg("thunder_blade", BreathingBladeItem.Style.THUNDER);
    public static final Item WIND_BLADE    = reg("wind_blade",    BreathingBladeItem.Style.WIND);

    private static Item reg(String name, BreathingBladeItem.Style style) {
        return Registry.register(Registries.ITEM, new Identifier(MOD_ID, name),
                new BreathingBladeItem(style, new Item.Settings().maxCount(1)));
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(WATER_BLADE); e.add(FLAME_BLADE); e.add(THUNDER_BLADE); e.add(WIND_BLADE);
        });
    }
}
