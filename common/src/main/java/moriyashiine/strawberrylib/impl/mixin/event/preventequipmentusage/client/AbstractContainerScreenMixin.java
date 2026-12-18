package moriyashiine.strawberrylib.impl.mixin.event.preventequipmentusage.client;

import com.llamalad7.mixinextras.sugar.Local;
import moriyashiine.strawberrylib.impl.common.component.entity.StoredEquipmentComponent;
import moriyashiine.strawberrylib.impl.common.init.StrawberryLibEntityComponents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
	@Unique
	private static final Identifier BLOCKED_SPRITE = Identifier.withDefaultNamespace("textures/item/barrier.png");

	@Inject(method = "extractSlots", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;updateQuickCrafting(Lnet/minecraft/client/gui/components/inventory/SlotWidget;)V"))
	private void slib$preventEquipmentUsage(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local(name = "slotWidget") SlotWidget slotWidget) {
		Container container = slotWidget.slot().container;
		Slot slot = slotWidget.slot();
		if (slotWidget.slot() instanceof CreativeModeInventoryScreen.SlotWrapper wrapper) {
			container = wrapper.target.container;
			slot = wrapper.target;
		}
		if (container instanceof Inventory inventory) {
			StoredEquipmentComponent storedEquipment = StrawberryLibEntityComponents.STORED_EQUIPMENT.get(inventory.player);
			for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
				if (equipmentSlot != EquipmentSlot.MAINHAND && (equipmentSlot == EquipmentSlot.OFFHAND ? Inventory.SLOT_OFFHAND : equipmentSlot.getIndex(Inventory.INVENTORY_SIZE)) == slot.getContainerSlot()) {
					ItemStack storedStack = storedEquipment.getStoredStack(equipmentSlot);
					if (!storedStack.isEmpty()) {
						renderBlocked(graphics, slotWidget, storedStack);
					}
				}
			}
			if (storedEquipment.getHotbarIndex() == slot.getContainerSlot()) {
				renderBlocked(graphics, slotWidget, storedEquipment.getStoredStack(EquipmentSlot.MAINHAND));
			}
		}
	}

	@Unique
	private static void renderBlocked(GuiGraphicsExtractor graphics, SlotWidget slotWidget, ItemStack stack) {
		graphics.item(stack, slotWidget.getX() + 1, slotWidget.getY() + 1);
		graphics.blit(GuiPipeline.TEXTURED, BLOCKED_SPRITE, slotWidget.getX() + 1, slotWidget.getY() + 1, 0, 0, 16, 16, 16, 16, 16, 16, 0x7FFFFFFF);
	}
}
