package einstein.subtle_effects.mixin.client.entity;

import einstein.subtle_effects.data.FluidDefinition;
import einstein.subtle_effects.init.ModConfigs;
import einstein.subtle_effects.init.ModDamageListeners;
import einstein.subtle_effects.init.ModParticles;
import einstein.subtle_effects.util.ClientUtil;
import einstein.subtle_effects.util.accesssors.FluidLogicAccessor;
import einstein.subtle_effects.util.ParticleSpawnUtil;
import einstein.subtle_effects.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

import static einstein.subtle_effects.util.MathUtil.nextDouble;

@Mixin(Entity.class)
public abstract class ClientEntityMixin implements FluidLogicAccessor {

    @Unique
    private final Entity subtleEffects$me = (Entity) (Object) this;

    @Unique
    private double subtleEffects$nextCobwebSound = 0.5;

    @Unique
    private Vec3 subtleEffects$lastPos = Vec3.ZERO;

    @Shadow
    protected abstract boolean isInvulnerableToBase(DamageSource source);

    @Shadow
    public abstract Level level();

    @Shadow
    protected boolean firstTick;

    @Shadow
    @Final
    protected EntityFluidInteraction fluidInteraction;

    @Unique
    @Nullable
    private FluidDefinition subtleEffects$lastTouchedFluid;

    @Unique
    private boolean subtleEffects$cancelWaterSplash = false;

    @Inject(method = "playEntityOnFireExtinguishedSound", at = @At("TAIL"))
    private void addExtinguishParticles(CallbackInfo ci) {
        Level level = subtleEffects$me.level();

        if (level.isClientSide() && ModConfigs.ENTITIES.burning.extinguishSteam) {
            AABB boundingBox = subtleEffects$me.getBoundingBox();
            RandomSource random = subtleEffects$me.getRandom();

            for (int x = Mth.floor(boundingBox.minX); x < Mth.ceil(boundingBox.maxX); x++) {
                for (int y = Mth.floor(boundingBox.minY); y < Mth.ceil(boundingBox.maxY); y++) {
                    for (int z = Mth.floor(boundingBox.minZ); z < Mth.ceil(boundingBox.maxZ); z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState state = level.getBlockState(pos);
                        FluidState fluidState = level.getFluidState(pos);
                        double fluidHeight = Math.max(Util.getCauldronFillHeight(state), fluidState.getHeight(level, pos));

                        if (fluidHeight > 0 && (fluidState.is(Fluids.WATER) || state.is(Blocks.WATER_CAULDRON))) {
                            BlockPos abovePos = pos.above();

                            if (!Util.isSolidOrNotEmpty(level, abovePos)) {

                                // More particles than 5 will be displayed, due to this method being called by multiple ticks
                                for (int i = 0; i < 5; i++) {
                                    level.addParticle(ModParticles.STEAM.get(),
                                            pos.getX() + random.nextDouble(),
                                            pos.getY() + fluidHeight + nextDouble(random, 0.5),
                                            pos.getZ() + random.nextDouble(),
                                            0, 0, 0
                                    );
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Inject(method = "onInsideBlock", at = @At("HEAD"))
    private void inside(BlockState state, BooleanSupplier insideCheck, CallbackInfo ci) {
        if (subtleEffects$me.level().isClientSide()) {
            if (ModConfigs.BLOCKS.cobwebMovementSounds) {
                if (subtleEffects$me.flyDist > subtleEffects$nextCobwebSound && state.is(Blocks.COBWEB)) {
                    if (subtleEffects$lastPos.distanceToSqr(subtleEffects$me.position()) > 0.5) {
                        subtleEffects$nextCobwebSound += 0.5;
                        subtleEffects$lastPos = subtleEffects$me.position();

                        BlockSoundSet sounds = state.getSounds(subtleEffects$me.level());
                        sounds.stepSound().ifPresent(sound -> ClientUtil.playClientSound(subtleEffects$me, sound.value(), subtleEffects$me.getSoundSource(), sounds.volume() * 0.15F, sounds.pitch()));
                    }
                }
            }
        }
    }

    @Inject(method = "hurtOrSimulate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtClient(Lnet/minecraft/world/damagesource/DamageSource;)Z"))
    public void hurtClient(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (level().isClientSide() && !isInvulnerableToBase(source) && damage > 0) {
            if (source.getEntity() instanceof LivingEntity entity && entity.isAlive() && entity.hurtTime == 0) {
                ModDamageListeners.spawnParticles(subtleEffects$me, level(), entity.getRandom());
            }
        }
    }

    @Inject(method = "updateFluidInteraction", at = @At("HEAD"))
    private void clearFluidDefinitionHeight(CallbackInfoReturnable<Boolean> cir) {
        subtleEffects$getFluidDefinitionHeight().clear();
    }

    // 26.4: updateFluidInteraction no longer stores an inWater local (vanilla splashes per entered fluid now),
    // so run right after the fluid update and do the same water check 26.3 stored in that local
    @Inject(method = "updateFluidInteraction", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityFluidInteraction;update(Lnet/minecraft/world/entity/Entity;Z)Z", shift = At.Shift.AFTER))
    private void preformSplash(CallbackInfoReturnable<Boolean> cir) {
        boolean inWater = fluidInteraction.isInFluid(FluidTags.WATER);
        subtleEffects$setLastTouchedFluid(ParticleSpawnUtil.preformSplash(inWater, false, subtleEffects$me, firstTick, isWater -> {
            if (isWater) {
                subtleEffects$cancelNextWaterSplash();
            }
        }, subtleEffects$me.getDeltaMovement().y(), subtleEffects$me.getY(), subtleEffects$me.blockPosition()));
    }

    // 26.4: the splash surface height is now Mth.floor(float) of the fluid position (Mth.floor(double) of getY() before)
    @Inject(method = "doWaterSplashEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;floor(F)I"), cancellable = true)
    private void cancelWaterSplash(CallbackInfo ci) {
        if (level().isClientSide() && subtleEffects$cancelWaterSplash) {
            ci.cancel();
        }
        subtleEffects$cancelWaterSplash = false;
    }

    @Nullable
    @Override
    public FluidDefinition subtleEffects$getLastTouchedFluid() {
        return subtleEffects$lastTouchedFluid;
    }

    @Override
    public void subtleEffects$setLastTouchedFluid(@Nullable FluidDefinition fluidDefinition) {
        subtleEffects$lastTouchedFluid = fluidDefinition;
    }

    @Override
    public void subtleEffects$cancelNextWaterSplash() {
        subtleEffects$cancelWaterSplash = true;
    }
}
