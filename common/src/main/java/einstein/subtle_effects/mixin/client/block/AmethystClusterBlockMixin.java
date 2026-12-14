package einstein.subtle_effects.mixin.client.block;

import einstein.subtle_effects.util.accesssors.AmethystClusterBlockAccessor;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 26.4: the height and width fields are gone (the constructor values only build the shape now), so keep them here
@Mixin(AmethystClusterBlock.class)
public class AmethystClusterBlockMixin implements AmethystClusterBlockAccessor {

    @Unique
    private float subtleEffects$height;

    @Unique
    private float subtleEffects$width;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void storeSize(float height, float width, BlockBehaviour.Properties properties, CallbackInfo ci) {
        subtleEffects$height = height;
        subtleEffects$width = width;
    }

    @Override
    public float getHeight() {
        return subtleEffects$height;
    }

    @Override
    public float getAABBOffset() {
        return subtleEffects$width;
    }
}
