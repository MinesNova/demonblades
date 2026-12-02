package com.example.demonblades;

import net.minecraft.item.Items;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;

public class BladeMaterial implements ToolMaterial {
    public static final BladeMaterial INSTANCE = new BladeMaterial();
    public int getDurability() { return 1800; }
    public float getMiningSpeedMultiplier() { return 6.0f; }
    public float getAttackDamage() { return 3.0f; }
    public int getMiningLevel() { return 3; }
    public int getEnchantability() { return 18; }
    public Ingredient getRepairIngredient() { return Ingredient.ofItems(Items.IRON_INGOT); }
}
