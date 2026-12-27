package com.tuvachronicles.item;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Portable 27-Slot Tuvan Nomad Backpack («Тувинский Кочевой Рюкзак»).
 * Given to every player at the start of the adventure so they can store armor sets,
 * weapons, relics and Tuvan food across all 20 eras!
 */
public class TuvaBackpackItem extends Item {
    private static final int SLOTS = 27;

    public TuvaBackpackItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack bagStack = user.getStackInHand(hand);
        if (!world.isClient) {
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.PLAYERS, 1.0f, 1.15f);

            SimpleInventory inv = new SimpleInventory(SLOTS) {
                @Override
                public boolean isValid(int slot, ItemStack stack) {
                    // Prevent placing a backpack inside another backpack!
                    return !(stack.getItem() instanceof TuvaBackpackItem);
                }

                @Override
                public void markDirty() {
                    super.markDirty();
                    saveInventoryToStack(bagStack, this);
                }

                @Override
                public void onClose(PlayerEntity player) {
                    super.onClose(player);
                    saveInventoryToStack(bagStack, this);
                    player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.PLAYERS, 0.8f, 0.9f);
                }
            };
            loadInventoryFromStack(bagStack, inv);

            user.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (syncId, playerInv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, playerInv, inv),
                    Text.literal("§6Тувинский Кочевой Рюкзак (27 слотов)")
            ));
        }
        return TypedActionResult.success(bagStack, world.isClient());
    }

    private static void loadInventoryFromStack(ItemStack bagStack, SimpleInventory inv) {
        NbtCompound nbt = bagStack.getNbt();
        if (nbt != null && nbt.contains("BackpackItems")) {
            DefaultedList<ItemStack> items = DefaultedList.ofSize(SLOTS, ItemStack.EMPTY);
            Inventories.readNbt(nbt.getCompound("BackpackItems"), items);
            for (int i = 0; i < SLOTS; i++) {
                inv.setStack(i, items.get(i));
            }
        }
    }

    private static void saveInventoryToStack(ItemStack bagStack, SimpleInventory inv) {
        if (bagStack.isEmpty()) return;
        DefaultedList<ItemStack> items = DefaultedList.ofSize(SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < SLOTS; i++) {
            ItemStack st = inv.getStack(i);
            if (st.getItem() instanceof TuvaBackpackItem) continue;
            items.set(i, st);
        }
        NbtCompound tag = new NbtCompound();
        Inventories.writeNbt(tag, items);
        bagStack.getOrCreateNbt().put("BackpackItems", tag);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Переносной кожаный рюкзак на 27 слотов!").formatted(Formatting.GOLD));
        tooltip.add(Text.literal("ПКМ — открыть (удобно носить броню, оружие и реликвии 20 эпох)").formatted(Formatting.AQUA));
        int used = 0;
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains("BackpackItems")) {
            DefaultedList<ItemStack> items = DefaultedList.ofSize(SLOTS, ItemStack.EMPTY);
            Inventories.readNbt(nbt.getCompound("BackpackItems"), items);
            for (ItemStack s : items) if (!s.isEmpty()) used++;
        }
        tooltip.add(Text.literal("Занято слотов: " + used + " / " + SLOTS).formatted(Formatting.GRAY));
    }
}
