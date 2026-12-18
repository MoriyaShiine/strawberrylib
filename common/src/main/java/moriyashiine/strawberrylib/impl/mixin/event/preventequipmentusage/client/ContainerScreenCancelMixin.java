package moriyashiine.strawberrylib.impl.mixin.event.preventequipmentusage.client;

import moriyashiine.strawberrylib.api.event.PreventEquipmentUsageEvent;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AbstractContainerScreen.class, CreativeModeInventoryScreen.class})
public class ContainerScreenCancelMixin {
	@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	private void slib$preventEquipmentUsage(SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
		if (slotWidget != null && slotId >= 0 && containerInput == ContainerInput.SWAP) {
			Container container = slotWidget.slot().container;
			ItemStack item = slotWidget.slot().getItem();
			if (slotWidget.slot() instanceof CreativeModeInventoryScreen.SlotWrapper wrapper) {
				container = wrapper.target.container;
				item = wrapper.target.getItem();
			}
			if (container instanceof Inventory inventory) {
				if (buttonNum == inventory.getSelectedSlot() && PreventEquipmentUsageEvent.cannotEquip(inventory.player, item, EquipmentSlot.MAINHAND)) {
					ci.cancel();
				}
				if (buttonNum == Inventory.SLOT_OFFHAND && PreventEquipmentUsageEvent.cannotEquip(inventory.player, item, EquipmentSlot.OFFHAND)) {
					ci.cancel();
				}
			}
		}
	}
}
