package de.kybe.autoregear;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;

public class AutoRegearItem {
    @SerializedName("item")
    public String item;

    @SerializedName("enchantments")
    public List<String> enchantments;

    public AutoRegearItem(String item) {
        this.item = item;
        this.enchantments = null;
    }

    public AutoRegearItem(ItemStack stack) {
        this.item = stack.getItem().getDescriptionId();
        this.enchantments = Utils.itemStackToEnchants(stack);
    }

    public boolean matches(ItemStack otherStack, boolean ignoreEnchants, boolean onlySpecificEnchantsMatterToggled, String onlySpecificEnchantsMatter) {
        if (otherStack == null) return false;
        if (!this.item.equals(otherStack.getItem().getDescriptionId())) return false;
        if (ignoreEnchants) return true;

        Set<String> otherEnchants = Set.copyOf(Utils.itemStackToEnchants(otherStack));
        Set<String> requiredEnchants = Set.copyOf(enchantments);

        if (onlySpecificEnchantsMatterToggled) {
            if (onlySpecificEnchantsMatter != null && !onlySpecificEnchantsMatter.isEmpty()) {
                return otherEnchants.contains(onlySpecificEnchantsMatter);
            } else {
                return requiredEnchants.equals(otherEnchants);
            }
        } else {
            return requiredEnchants.equals(otherEnchants);
        }
    }

    public boolean isAir() {
        return this.item.equals("block.minecraft.air");
    }

    @Override
    public String toString() {
        String enchants = (enchantments != null && !enchantments.isEmpty())
                ? String.join(", ", enchantments)
                : "None";
        return "AutoKitItem[item=" + item + ", enchantments=" + enchants + "]";
    }
}
