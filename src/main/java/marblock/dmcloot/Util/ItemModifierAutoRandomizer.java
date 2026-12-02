package marblock.dmcloot.Util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import marblock.dmcloot.Configuration.CommonConfiguration;
import marblock.dmcloot.DMCLoot;
import marblock.dmcloot.Modifier.ModifierRarity;

public class ItemModifierAutoRandomizer {

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(ItemModifierAutoRandomizer::onItemCrafted);
        MinecraftForge.EVENT_BUS.addListener(ItemModifierAutoRandomizer::onItemToss);
        MinecraftForge.EVENT_BUS.addListener(ItemModifierAutoRandomizer::onLivingDrops);
        MinecraftForge.EVENT_BUS.addListener(ItemModifierAutoRandomizer::onContainerOpen);

    }

    private static void onContainerOpen(PlayerContainerEvent.Open e) {
        if (!e.getEntity().level().isClientSide()) {
            for (ItemStack stack : e.getContainer().getItems()) {
                processRandomize(stack);
            }
        }
    }

    private static void onLivingDrops(LivingDropsEvent e) {
        if (!e.getEntity().level().isClientSide()) {
            for (ItemEntity itementity : e.getDrops()) {
                processRandomize(itementity.getItem());
            }
        }
    }

    private static void onItemCrafted(PlayerEvent.ItemCraftedEvent e) {
        if (!e.getEntity().level().isClientSide()) {
            processRandomize(e.getCrafting());
        }
    }

    private static void onItemToss(ItemTossEvent e) {
        if (!e.getPlayer().level().isClientSide()) {
            processRandomize(e.getEntity().getItem());
        }
    }

    public static void processRandomize(ItemStack stack) {
        CompoundTag itemtag = stack.getTag();
        if (itemtag != null && itemtag.contains("rpgloot.randomize") && !itemtag.getBoolean("rpgloot.randomize")) {
            return;
        }

        boolean shouldRandomize = (itemtag != null && itemtag.getBoolean("rpgloot.randomize"))
                || CommonConfiguration.MODIFY_ALL.get();
        if (!shouldRandomize || stack.isEmpty() || !ModifierHelper.hasApplicableModifier(stack)) {
            return;
        }

        itemtag = stack.getOrCreateTag();
        itemtag.putBoolean("rpgloot.randomize", false);
        stack.setTag(itemtag);

        ModifierRarity rarity = null;

        if (itemtag.contains("rpgloot.rarity")) {
            String tagRarity = itemtag.getString("rpgloot.rarity");
            for (ModifierRarity r : ModifierRarity.values()) {
                if (r.toString().equals(tagRarity)) {
                    rarity = r;
                    break;
                }
            }
            if (rarity == null) {
                rarity = ModifierRarity.COMMON;
                DMCLoot.LOGGER.error("(rpgloot.randomize): (rpgloot.rarity): Rarity specified in itemstack NBT does not exist!");
            }

            itemtag.remove("rpgloot.rarity");
        } else {
            if (itemtag.contains("rpgloot.rarity_weights")) {
                String[] split = itemtag.getString("rpgloot.rarity_weights").split(",");
                int[] weights = new int[split.length];
                for (int i = 0; i < split.length; i++) {
                    try {
                        weights[i] = Integer.parseInt(split[i]);
                    } catch (NumberFormatException nfe) {
                        weights[i] = 0;
                    }
                }
                rarity = ModifierHelper.getRandomRarityWithWeights(DMCLoot.randomInstance, weights);

                itemtag.remove("rpgloot.rarity_weights");
            }
        }

        if (rarity == null) {
            rarity = ModifierHelper.getRandomWeightedRarity(DMCLoot.randomInstance);
        }

        ModifierHelper.applyRandomModifiersTo(stack, rarity);
    }
}
