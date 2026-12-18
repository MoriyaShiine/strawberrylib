package moriyashiine.strawberrylib.api.module;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.NonNull;

public final class SLibClientRegistries {
	public static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(BlockEntityType<T> type, BlockEntityRendererProvider<T, S> renderer) {
		BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, type, renderer);
	}

	public static <T extends ConditionalItemModelProperty> MapCodec<T> registerConditionalItemModelProperty(Identifier id, MapCodec<T> codec) {
		return Registry.register(BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, id, codec);
	}

	public static <T extends Entity> EntityRendererProvider<T> registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
		return EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, renderer);
	}

	public static <T extends AbstractContainerMenu, S extends Screen & MenuAccess<T>> void registerMenuScreen(MenuType<T> type, MenuScreens.ScreenConstructor<T, @NonNull S> factory) {
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, type, factory);
	}

	public static <T extends RangeSelectItemModelProperty> MapCodec<T> registerRangeSelectItemModelPropertyType(Identifier id, MapCodec<T> codec) {
		return Registry.register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, id, codec);
	}
}
