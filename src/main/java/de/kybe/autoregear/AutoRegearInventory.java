package de.kybe.autoregear;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

import static org.rusherhack.client.api.Globals.mc;

public class AutoRegearInventory {
    @SerializedName("items")
    public List<AutoRegearItem> items;

    @SerializedName("offhand")
    public AutoRegearItem offhand;

    public AutoRegearInventory() {
        this.items = fill(36);
        this.offhand = new AutoRegearItem("block.minecraft.air");
    }

    private static List<AutoRegearItem> fill(int count) {
        List<AutoRegearItem> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(new AutoRegearItem("block.minecraft.air"));
        }
        return list;
    }

    public AutoRegearItem getSafe(int slot) {
        return (slot >= 0 && slot < items.size()) ? items.get(slot) : null;
    }
}
