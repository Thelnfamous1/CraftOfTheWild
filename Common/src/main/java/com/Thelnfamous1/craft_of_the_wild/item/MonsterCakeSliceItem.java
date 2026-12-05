package com.Thelnfamous1.craft_of_the_wild.item;

import com.Thelnfamous1.craft_of_the_wild.recipe.PotionInfusionRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A slice cut from a placed Monster Cake. Carries the cake's infused potion and applies it when eaten.
 */
public class MonsterCakeSliceItem extends Item {

    public MonsterCakeSliceItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack usedItemStack, Level level, LivingEntity entity) {
        Potion infusedPotion = PotionInfusionRecipe.getInfusedPotion(usedItemStack);
        ItemStack result = super.finishUsingItem(usedItemStack, level, entity);
        PotionInfusionRecipe.applyPotionEffects(level, entity, infusedPotion);
        return result;
    }

    @Override
    public Component getName(ItemStack stack) {
        if (PotionInfusionRecipe.hasInfusedPotion(stack)) {
            Potion infusedPotion = PotionInfusionRecipe.getInfusedPotion(stack);
            return Component.translatable(PotionInfusionRecipe.extendDescriptionIdWithInfused(stack), Component.translatable(PotionInfusionRecipe.getPotionDescriptionId(infusedPotion)));
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        PotionInfusionRecipe.addInfusedPotionTooltip(stack, tooltip, 1.0F);
    }
}
