package marblock.dmcloot.Util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import marblock.dmcloot.Configuration.CommonConfiguration;
import marblock.dmcloot.DMCLoot;
import marblock.dmcloot.Modifier.IModifier;
import marblock.dmcloot.Modifier.ModifierBase;
import marblock.dmcloot.Modifier.ModifierRarity;
import marblock.dmcloot.Registry.ModifierRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ModifierHelper {

	public static ModifierRarity getRandomWeightedRarity(Random rand) {
		int total = 0;
		for (ModifierRarity rarity : ModifierRarity.values()) {
			total += ModifierRarity.getWeight(rarity);
		}
		int random = rand.nextInt(total) + 1;
		for (ModifierRarity rarity : ModifierRarity.values()) {
			random -= ModifierRarity.getWeight(rarity);
			if (random <= 0) {
				return rarity;
			}
		}
		return null;
	}

	public static ModifierRarity getRandomRarityWithWeights(Random rand, int[] weights) {
		if (weights.length != ModifierRarity.values().length) {
			DMCLoot.LOGGER.error("(dmcloot.randomize): (dmcloot.rarity_weights): Rarity values and given weights do not correlate!");
			return null;
		}

		int total = 0;
		int index = 0;
		for (ModifierRarity ignored : ModifierRarity.values()) {
			total += weights[index];
			index++;
		}
		int random = rand.nextInt(total) + 1;
		index = 0;
		for (ModifierRarity rarity : ModifierRarity.values()) {
			random -= weights[index];
			if (random <= 0) {
				return rarity;
			}
			index++;
		}
		return null;
	}

	public static ModifierBase getRandomModifierFor(IModifier.Affix type, ItemStack stack, boolean useEmpty) {
		if (useEmpty) {
			if (CommonConfiguration.EMPTY_AFFIX_CHANCE.get() != 0.0D && (CommonConfiguration.EMPTY_AFFIX_CHANCE.get() == 1.0D || DMCLoot.randomInstance.nextDouble() <= CommonConfiguration.EMPTY_AFFIX_CHANCE.get())) {
				return null;
			}
		}

		int total = 0;
		for (ModifierRegistry.MODIFIERS mod : ModifierRegistry.MODIFIERS.values()) {
			if (mod.get().canApply(stack)) {
				if (mod.get().getModifierAffix() == type) {
					total += mod.get().getWeight();
				}
			}
		}
		if (total == 0) {
			return null;
		}
		int random = DMCLoot.randomInstance.nextInt(total) + 1;
		for (ModifierRegistry.MODIFIERS mod : ModifierRegistry.MODIFIERS.values()) {
			if (mod.get().getModifierAffix() == type) {
				if (mod.get().canApply(stack)) {
					random -= mod.get().getWeight();
					if (random <= 0) {
						return mod.get();
					}
				}
			}
		}
		return null;
	}

	public static void applyRandomModifiersTo(ItemStack item, ModifierRarity rarity) {

		ModifierBase prefix = getRandomModifierFor(IModifier.Affix.Prefix, item, true);
		ModifierBase suffix = getRandomModifierFor(IModifier.Affix.Suffix, item, true);

		if (prefix != null) {
			prefix.applyWithRarity(item, rarity);
		}
		if (suffix != null) {
			suffix.applyWithRarity(item, rarity);
		}

		if (renameItemFromModifiers(item, rarity)) {
			CompoundTag tag = item.getOrCreateTag();
			tag.putString("dmcloot.rarity", rarity.toString());
			item.setTag(tag);
		}
	}

	public static boolean renameItemFromModifiers(ItemStack item, ModifierRarity rarity) {
		MutableComponent originalName = item.getHoverName().copy();
		MutableComponent newName = null;
		ModifierBase prefix = null;
		ModifierBase suffix = null;

		for (ModifierRegistry.MODIFIERS modifier : ModifierHelper.getAllModifiers(item)) {
			if (prefix == null && modifier.get().getModifierAffix() == IModifier.Affix.Prefix) {
				prefix = modifier.get();
			}

			if (suffix == null && modifier.get().getModifierAffix() == IModifier.Affix.Suffix) {
				suffix = modifier.get();
			}
		}

		if (prefix == null && suffix == null) {
			return false;
		}

		if (prefix != null && suffix == null) {
			newName = prefix.getTranslationComponent().append(" ").append(originalName);
		}

		if (suffix != null && prefix == null) {
			newName = originalName.append(" ").append(suffix.getTranslationComponent());
		}

		if (prefix != null && suffix != null) {
			newName = prefix.getTranslationComponent().append(" ").append(originalName).append(" ").append(suffix.getTranslationComponent());
		}

		item.getOrCreateTag().putString("dmcloot.rarity", rarity.toString());
		item.setHoverName(newName.withStyle(Style.EMPTY.withColor(rarity.getColor()).withItalic(false)));
		return true;
	}

	public static ModifierRarity getItemRarity(ItemStack item) {
		if (item.hasTag() && item.getTag().contains("dmcloot.rarity") && item.getTag().getString("dmcloot.rarity") != null) {
			for (ModifierRarity r : ModifierRarity.values()) {
				if (r.toString().equals(item.getTag().getString("dmcloot.rarity"))) {
					return r;
				}
			}
		}
		return ModifierRarity.COMMON;
	}

	public static boolean hasAnyModifier(ItemStack item) {
		for (ModifierRegistry.MODIFIERS modifier : ModifierRegistry.MODIFIERS.values()) {
			if (modifier.get().itemHasModifier(item)) {
				return true;
			}
		}
		return false;
	}

	public static boolean hasApplicableModifier(ItemStack item) {
		for (ModifierRegistry.MODIFIERS modifier : ModifierRegistry.MODIFIERS.values()) {
			if (modifier.get().canApply(item)) {
				return true;
			}
		}
		return false;
	}

	public static List<ModifierRegistry.MODIFIERS> getAllModifiers(ItemStack item) {
		List<ModifierRegistry.MODIFIERS> mods = new ArrayList<>();
		for (ModifierRegistry.MODIFIERS modifier : ModifierRegistry.MODIFIERS.values()) {
			if (modifier.get().itemHasModifier(item)) {
				mods.add(modifier);
			}
		}
		return mods;
	}
}
