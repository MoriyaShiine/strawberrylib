package moriyashiine.strawberrylib.impl.client.gui.hud;

import moriyashiine.strawberrylib.api.event.client.ReplaceContextualInfoEvent;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.world.entity.player.Player;

public class ReplaceContextualInfoHudElement implements HudElement {
	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		Player player = Minecraft.getInstance().player;
		if (player != null) {
			ReplaceContextualInfoEvent.ContextualInfo contextualInfo = ReplaceContextualInfoEvent.EVENT.invoker().getInfo(player);
			if (contextualInfo != null) {
				int x = graphics.guiWidth() / 2 - 91, y = graphics.guiHeight() - 29;
				graphics.blitSprite(GuiPipeline.TEXTURED, contextualInfo.backgroundTexture(), x, y, 182, 5);
				graphics.blitSprite(GuiPipeline.TEXTURED, contextualInfo.progressTexture(), 182, 5, 0, 0, x, y, (int) (182 * contextualInfo.progress()), 5);
			}
		}
	}
}
