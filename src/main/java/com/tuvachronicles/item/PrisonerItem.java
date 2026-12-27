package com.tuvachronicles.item;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PrisonerItem extends Item {
    public PrisonerItem(Settings settings) {
        super(settings);
    }

    public static ItemStack createFor(String warriorName, String eraTitle) {
        ItemStack st = new ItemStack(ModItems.PRISONER_BOND, 1);
        NbtCompound nbt = st.getOrCreateNbt();
        nbt.putString("PrisonerName", warriorName);
        nbt.putString("PrisonerEra", eraTitle);
        return st;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        NbtCompound nbt = stack.getNbt();
        String name = (nbt != null && nbt.contains("PrisonerName")) ? nbt.getString("PrisonerName") : "Пленный воин";
        tooltip.add(Text.literal("Взятый в плен: " + name).formatted(Formatting.GOLD));
        tooltip.add(Text.literal("Продай Негативному NPC (врагам за 30 Акша) или в Магазин (за 20 Акша)!").formatted(Formatting.AQUA));
    }
}
