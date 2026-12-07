package moriyashiine.strawberrylib.impl.common.component.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import moriyashiine.strawberrylib.api.module.SLibUtils;
import moriyashiine.strawberrylib.impl.common.StrawberryLib;
import moriyashiine.strawberrylib.impl.common.init.StrawberryLibEntityComponents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ModelReplacementComponent implements AutoSyncedComponent, CommonTickingComponent {
	public static final List<CopyFunction> COPY_FUNCTIONS = new ArrayList<>();
	public static final int AWAITING_ID = -1;
	private static final AtomicInteger REPLACEMENT_ENTITY_COUNTER = new AtomicInteger(AWAITING_ID);

	public static boolean disableAttack = false, disableTick = false;

	private final Player obj;
	private final List<ReplacementType> replacementTypes = new ArrayList<>();
	private boolean playsAmbientSound = false;
	private int ambientSoundTime = 0, replacementId = AWAITING_ID;

	@Nullable
	private LivingEntity replacement = null;

	public ModelReplacementComponent(Player obj) {
		this.obj = obj;
	}

	@Override
	public void readData(ValueInput input) {
		replacementTypes.clear();
		replacementTypes.addAll(input.read("ReplacementTypes", ReplacementType.CODEC.listOf()).orElse(List.of()));
		playsAmbientSound = input.getBooleanOr("PlaysAmbientSound", false);
		ambientSoundTime = input.getIntOr("AmbientSoundTime", 0);
		replacementId = input.getIntOr("ReplacementId", AWAITING_ID);
	}

	@Override
	public void writeData(ValueOutput output) {
		output.store("ReplacementTypes", ReplacementType.CODEC.listOf(), replacementTypes);
		output.putBoolean("PlaysAmbientSound", false);
		output.putInt("AmbientSoundTime", ambientSoundTime);
		output.putInt("ReplacementId", replacementId);
	}

	@Override
	public void tick() {
		if (obj.slib$exists()) {
			EntityType<?> replacementType = replacementTypes.isEmpty() ? null : replacementTypes.getFirst().type();
			if (replacement == null) {
				if (replacementType != null) {
					if (replacementType.create(obj.level(), new EntitySpawnRequest(EntitySpawnReason.LOAD, true)) instanceof LivingEntity living) {
						if (!obj.level().isClientSide()) {
							replacementId = REPLACEMENT_ENTITY_COUNTER.decrementAndGet();
							sync();
						}
						living.setId(AWAITING_ID);
						replacement = living;
						playsAmbientSound = replacementTypes.getFirst().playsAmbientSound();
						obj.refreshDimensions();
					} else {
						StrawberryLib.LOGGER.error("Entity Type '{}' is not a living entity, cannot replace player model.", replacementType);
					}
				}
			} else {
				if (replacementType == null || obj.level() != replacement.level() || replacement.getType() != replacementType) {
					replacement = null;
					playsAmbientSound = false;
					ambientSoundTime = 0;
					replacementId = AWAITING_ID;
					obj.refreshDimensions();
				} else {
					replacement.setId(replacementId);
					copyData(replacement);
				}
			}
		}
	}

	@Override
	public void clientTick() {
		tick();
		if (obj.slib$exists() && replacement != null) {
			disableTick = true;
			replacement.tick();
			disableTick = false;
		}
	}

	@Override
	public void serverTick() {
		tick();
		if (obj.slib$exists() && playsAmbientSound && replacement instanceof Mob mob && mob.getAmbientSound() != null && mob.getRandom().nextInt(1000) < ++ambientSoundTime) {
			resetAmbientSoundTime(mob);
			if (!obj.isSilent()) {
				SLibUtils.playAnchoredSound(obj, mob.getAmbientSound());
			}
		}
	}

	public void sync() {
		StrawberryLibEntityComponents.MODEL_REPLACEMENT.sync(obj);
	}

	public boolean hasReplacementType(EntityType<?> type) {
		return replacementTypes.stream().anyMatch(replacementType -> replacementType.type() == type);
	}

	public void addReplacementType(EntityType<?> type, boolean playsAmbientSound, int priority) {
		replacementTypes.add(new ReplacementType(type, playsAmbientSound, priority));
		replacementTypes.sort(Comparator.comparingInt(ReplacementType::priority));
	}

	public void removeReplacementType(EntityType<?> type) {
		for (int i = replacementTypes.size() - 1; i >= 0; i--) {
			if (replacementTypes.get(i).type() == type) {
				replacementTypes.remove(i);
			}
		}
	}

	public void resetAmbientSoundTime(Mob mob) {
		ambientSoundTime = -mob.getAmbientSoundInterval();
	}

	@Nullable
	public LivingEntity getReplacement() {
		return replacement;
	}

	private void copyData(LivingEntity replacement) {
		// Entity
		replacement.snapTo(obj.position(), obj.getYRot(), obj.getXRot());
		replacement.setShiftKeyDown(obj.isShiftKeyDown());
		replacement.setSprinting(obj.isSprinting());
		replacement.setSwimming(obj.isSwimming());
		replacement.setInvisible(obj.isInvisible());
		replacement.setGlowingTag(obj.hasGlowingTag());
		replacement.setAirSupply(obj.getAirSupply());
		replacement.setCustomName(obj.getCustomName());
		replacement.setCustomNameVisible(obj.isCustomNameVisible());
		replacement.setPose(obj.getPose());
		replacement.setTicksFrozen(obj.getTicksFrozen());
		if (obj.isPassenger()) {
			replacement.startRiding(obj.getVehicle(), true, false);
		} else {
			replacement.removeVehicle();
		}
		replacement.setOnGround(obj.onGround());
		replacement.horizontalCollision = obj.horizontalCollision;
		replacement.verticalCollision = obj.verticalCollision;
		replacement.verticalCollisionBelow = obj.verticalCollisionBelow;
		replacement.minorHorizontalCollision = obj.minorHorizontalCollision;
		replacement.tickCount = obj.tickCount;
		replacement.setSharedFlagOnFire(obj.isOnFire());
		replacement.setInvulnerableTime(obj.getInvulnerableTime());
		replacement.isInPowderSnow = obj.isInPowderSnow;
		replacement.wasInPowderSnow = obj.wasInPowderSnow;
		// LivingEntity
		replacement.setJumping(obj.isJumping() && !obj.getAbilities().flying);
		replacement.swingState = obj.swingState;
		replacement.hurtTime = obj.hurtTime;
		replacement.hurtDuration = obj.hurtDuration;
		replacement.deathTime = obj.deathTime;
		replacement.walkAnimation = obj.walkAnimation;
		replacement.yBodyRot = obj.yBodyRot;
		replacement.yBodyRotO = obj.yBodyRotO;
		replacement.yHeadRot = obj.yHeadRot;
		replacement.yHeadRotO = obj.yHeadRotO;
		replacement.swimAmount = obj.swimAmount;
		replacement.swimAmountO = obj.swimAmountO;
		replacement.startUsingItem(obj.getUsedItemHand());
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			replacement.setItemSlot(slot, obj.getItemBySlot(slot));
		}
		COPY_FUNCTIONS.forEach(copyFunction -> copyFunction.copyData(obj, replacement));
	}

	public interface CopyFunction {
		void copyData(Player player, LivingEntity replacement);
	}

	private record ReplacementType(EntityType<?> type, boolean playsAmbientSound, int priority) {
		private static final Codec<ReplacementType> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				EntityType.CODEC.fieldOf("entity_type").forGetter(ReplacementType::type),
				Codec.BOOL.fieldOf("plays_ambient_sound").forGetter(ReplacementType::playsAmbientSound),
				Codec.INT.fieldOf("priority").forGetter(ReplacementType::priority)
		).apply(instance, ReplacementType::new));
	}
}
