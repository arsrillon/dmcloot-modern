package marblock.dmcloot.Modifier;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import marblock.dmcloot.DMCLoot;

import java.util.List;

public interface IModifier {

    enum Affix {
        Prefix,
        Suffix
    }

    Affix getModifierAffix();

    default MutableComponent getTranslationComponent() {
        return Component.translatable("modifier.name." + getModifierName());
    }

    default float getMultiplierFromRarity(ModifierRarity rarity) {
        float randomDifference = DMCLoot.randomInstance.nextInt(6) - 5;
        return switch (rarity) {
            default -> 1f;
            case COMMON -> Math.max(5f, (5f + randomDifference));
            case UNCOMMON -> (10f + randomDifference);
            case RARE -> (20f + randomDifference);
            case EPIC -> (40f + randomDifference);
            case LEGENDARY -> (70f + randomDifference);
            case MYTHIC -> Math.min(100f, (100f + randomDifference));
        };
    }

    String getModifierName();

    List<Attribute> getAttribute();

    default EquipmentSlot[] getValidSlotTypes(ItemStack item) {
        return new EquipmentSlot[]{EquipmentSlot.MAINHAND};
    }

    default List<Class<? extends Item>> getValidItemClasses() {
        return null;
    }

    default int getValue(ItemStack stack) {
        if (itemHasModifier(stack)) {
            return stack.getTag().getInt(getModifierName());
        }
        return 0;
    }

    default int getValue(ItemStack stack, Attribute a) {
        return getValue(stack);
    }

    default boolean itemHasModifier(ItemStack stack) {
        if (stack.hasTag()) {
            return stack.getTag().contains(getModifierName());
        }
        return false;
    }

    default void handleEventRegistry() {

    }

}
