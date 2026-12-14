package einstein.subtle_effects.mixin.common.block.dispenser;

import einstein.subtle_effects.networking.clientbound.ClientBoundDispenseBucketPayload;
import einstein.subtle_effects.networking.PayloadSender;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.EmptyBucketDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 26.4: dispenser behaviours are classes now; the filled bucket one (26.3 DispenseItemBehavior$3) is EmptyBucketDispenseBehavior
@Mixin(EmptyBucketDispenseBehavior.class)
public class FilledBucketDispenseItemBehaviorMixin {

    @Inject(method = "execute", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/dispenser/DispenseBehavior;consumeWithRemainder(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/dispenser/DispenseBehavior$DispenseResult;"))
    private void execute(BlockSource source, ItemStack stack, CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir) {
        ItemStack stackCopy = stack.copy();
        if (!stackCopy.isEmpty()) {
            BlockPos pos = source.pos();
            PayloadSender.sendToClientsTracking(source.level(), pos, new ClientBoundDispenseBucketPayload(stackCopy, pos, false));
        }
    }
}
