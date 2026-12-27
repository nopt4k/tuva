package com.tuvachronicles.item;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public enum TuvaArmorMaterial implements ArmorMaterial {
    MAMMOTH_HIDE("mammoth_hide", 16, new int[]{2, 4, 5, 2}, 14, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, 0.5f, 0.04f),
    BATYR_LAMELLAR("batyr_lamellar", 22, new int[]{2, 5, 6, 3}, 15, SoundEvents.ITEM_ARMOR_EQUIP_IRON, 1.0f, 0.06f),
    TUVA_DEEL("tuva_deel", 28, new int[]{3, 6, 7, 3}, 18, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, 1.5f, 0.08f),
    TNR_1941("tnr_1941", 30, new int[]{3, 6, 7, 3}, 14, SoundEvents.ITEM_ARMOR_EQUIP_IRON, 1.8f, 0.10f),
    IMPERIAL_GOLD("imperial_gold", 35, new int[]{3, 7, 8, 4}, 20, SoundEvents.ITEM_ARMOR_EQUIP_GOLD, 2.4f, 0.12f),
    CYBER_EXO("cyber_exo", 40, new int[]{4, 7, 9, 4}, 18, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 2.8f, 0.14f),
    SAYAN_SPACESUIT("sayan_spacesuit", 44, new int[]{4, 8, 9, 4}, 20, SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE, 3.2f, 0.16f),
    CELESTIAL_GUARDIAN("celestial_guardian", 52, new int[]{5, 8, 10, 5}, 24, SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE, 4.0f, 0.22f);

    private static final int[] BASE_DURABILITY = {13, 15, 16, 11};
    private final String name;
    private final int durabilityMultiplier;
    private final int[] protectionAmounts;
    private final int enchantability;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;

    TuvaArmorMaterial(String name, int durabilityMultiplier, int[] protectionAmounts, int enchantability,
                      SoundEvent equipSound, float toughness, float knockbackResistance) {
        this.name = name; this.durabilityMultiplier = durabilityMultiplier;
        this.protectionAmounts = protectionAmounts; this.enchantability = enchantability;
        this.equipSound = equipSound; this.toughness = toughness; this.knockbackResistance = knockbackResistance;
    }

    @Override public int getDurability(ArmorItem.Type type) { return BASE_DURABILITY[type.getEquipmentSlot().getEntitySlotId()] * durabilityMultiplier; }
    @Override public int getProtection(ArmorItem.Type type) { return protectionAmounts[type.getEquipmentSlot().getEntitySlotId()]; }
    @Override public int getEnchantability() { return enchantability; }
    @Override public SoundEvent getEquipSound() { return equipSound; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.ofItems(Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND); }
    @Override public String getName() { return name; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockbackResistance; }
}
