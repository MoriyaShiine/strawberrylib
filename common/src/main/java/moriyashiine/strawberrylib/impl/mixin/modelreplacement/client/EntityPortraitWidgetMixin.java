package moriyashiine.strawberrylib.impl.mixin.modelreplacement.client;

import moriyashiine.strawberrylib.api.module.SLibUtils;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityPortraitWidget.class)
public class EntityPortraitWidgetMixin {
	@ModifyVariable(method = "extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFLnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), argsOnly = true)
	private static Entity slib$modelReplacement(Entity entity) {
		if (entity instanceof Player player && SLibUtils.getModelReplacement(player) instanceof LivingEntity replacement) {
			return replacement;
		}
		return entity;
	}
}
