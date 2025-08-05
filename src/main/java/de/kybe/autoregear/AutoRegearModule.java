package de.kybe.autoregear;

import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.StringSetting;

public class AutoRegearModule extends ToggleableModule {
	StringSetting kit = new StringSetting("Kit", "Kit Name", "");
	private final NumberSetting<Integer> inventoryMoveDelay = new NumberSetting<>("InventoryMoveDelay", 5, 0, 20);

	private final BooleanSetting enchantSensitive = new BooleanSetting("EnchantSensitive", false);
	private final BooleanSetting onlySpecificEnchantsMatterToggled = new BooleanSetting("OnlySpecificEnchantsMatterToggled", "Makes it so it only checks if the given enchant matches", true);
	private final StringSetting onlySpecificEnchantsMatter = new StringSetting("OnlySpecificEnchantsMatter", "minecraft:fortune,minecraft:silk_touch");
	private final NumberSetting<Integer> afterOpenDelay = new NumberSetting<>("AfterOpenDelay", 5, 0, 20);

	private final BooleanSetting grimFix = new BooleanSetting("GrimFix", "Blocks Syncs after the first one", true);

	public AutoRegearModule() {
		super("AutoRegear", "Auto Regear", ModuleCategory.CLIENT);

		this.registerSettings(kit, inventoryMoveDelay, enchantSensitive, onlySpecificEnchantsMatterToggled, onlySpecificEnchantsMatter, afterOpenDelay, grimFix);
	}

	@SuppressWarnings("unused")
	@Subscribe(stage = Stage.PRE)
	private void onPacketReceive(EventPacket.Receive event) {
		if (event.getPacket() instanceof ClientboundContainerSetContentPacket packet) {
			if (mc.player == null) return;
			if (grimFix.getValue() && packet.getStateId() != 1 && packet.getContainerId() == mc.player.containerMenu.containerId)
				event.setCancelled(true);
		} else if (event.getPacket() instanceof ClientboundOpenScreenPacket) {
			ticks = afterOpenDelay.getValue();
		}
	}

	int ticks = 0;
	@Subscribe
	private void onUpdate(EventUpdate event) {
		if (mc.player == null || mc.level == null || mc.getConnection() == null || mc.gameMode == null) return;

		if (kit.getValue().isEmpty()) {
			ChatUtils.print("Please set a kit via the kit setting");
			ChatUtils.print("Use *auto-regear add-kit <name> to create a kit");
			this.setToggled(false);
			return;
		}

		AutoRegearInventory regearInventory = KitManager.load(kit.getValue());
		if (regearInventory == null) {
			ChatUtils.print("Kit not found");
			ChatUtils.print("Use *auto-regear add-kit " + kit.getValue() + " to create the kit");
			this.setToggled(false);
			return;
		}

		if (ticks > 0) {
			ticks--;
			return;
		}

		if (mc.player.containerMenu instanceof ChestMenu inventory) {
			int size = inventory.getContainer().getContainerSize();

			ItemStack offhand = mc.player.getInventory().offhand.getFirst();
			AutoRegearItem autoRegearOffhandItem = regearInventory.offhand;
			for (int upperSlot = 0; upperSlot < size; upperSlot++) {
				ItemStack innerInventoryItem = inventory.slots.get(upperSlot).getItem();
				if (!autoRegearOffhandItem.matches(offhand, !enchantSensitive.getValue(), onlySpecificEnchantsMatterToggled.getValue(), onlySpecificEnchantsMatter.getValue()) && autoRegearOffhandItem.matches(innerInventoryItem, !enchantSensitive.getValue(), onlySpecificEnchantsMatterToggled.getValue(), onlySpecificEnchantsMatter.getValue())) {
					mc.gameMode.handleInventoryMouseClick(inventory.containerId, upperSlot, 40, ClickType.SWAP, mc.player);
					ticks = inventoryMoveDelay.getValue();
					return;
				}
			}

			for (int inventorySlot = size; inventorySlot < size + 4 * 9; inventorySlot++) {
				AutoRegearItem autoRegearItem = regearInventory.getSafe(inventorySlot - size);
				if (autoRegearItem.isAir()) continue;
				ItemStack inventoryItem = inventory.slots.get(inventorySlot).getItem();

				for (int upperSlot = 0; upperSlot < size; upperSlot++) {
					ItemStack innerInventoryItem = inventory.slots.get(inventorySlot).getItem();

					if (!autoRegearItem.matches(inventory.slots.get(upperSlot).getItem(), !enchantSensitive.getValue(), onlySpecificEnchantsMatterToggled.getValue(), onlySpecificEnchantsMatter.getValue()))
						continue;
					if (!inventoryItem.isEmpty() && !ItemStack.isSameItemSameComponents(inventoryItem, innerInventoryItem))
						continue;
					if (inventoryItem.getMaxStackSize() == inventoryItem.getCount()) continue;
					mc.gameMode.handleInventoryMouseClick(inventory.containerId, upperSlot, 0, ClickType.PICKUP, mc.player);
					mc.gameMode.handleInventoryMouseClick(inventory.containerId, inventorySlot, 0, ClickType.PICKUP, mc.player);
					mc.gameMode.handleInventoryMouseClick(inventory.containerId, upperSlot, 0, ClickType.PICKUP, mc.player);
					ticks = inventoryMoveDelay.getValue();
					return;
				}
			}
		}
	}
}
