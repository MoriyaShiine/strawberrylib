package moriyashiine.strawberrylib.impl.mixin.event.preventequipmentusage.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import moriyashiine.strawberrylib.impl.common.component.entity.StoredEquipmentComponent;
import moriyashiine.strawberrylib.impl.common.init.StrawberryLibEntityComponents;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
	@Shadow
	public abstract Slot slot();

	@ModifyExpressionValue(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;getNoItemIcon()Lnet/minecraft/resources/Identifier;"))
	private Identifier slib$preventEquipmentUsage(Identifier original) {
		Container container = slot().container;
		Slot slot = slot();
		if (slot instanceof CreativeModeInventoryScreen.SlotWrapper wrapper) {
			container = wrapper.target.container;
			slot = wrapper.target;
		}
		if (container instanceof Inventory inventory) {
			StoredEquipmentComponent storedEquipment = StrawberryLibEntityComponents.STORED_EQUIPMENT.get(inventory.player);
			for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
				if (equipmentSlot != EquipmentSlot.MAINHAND && (equipmentSlot == EquipmentSlot.OFFHAND ? Inventory.SLOT_OFFHAND : equipmentSlot.getIndex(Inventory.INVENTORY_SIZE)) == slot.getContainerSlot()) {
					ItemStack storedStack = storedEquipment.getStoredStack(equipmentSlot);
					if (!storedStack.isEmpty()) {
						return null;
					}
				}
			}
		}
		return original;
	}
}
