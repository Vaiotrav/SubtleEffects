package einstein.subtle_effects.mixin.common.block.dispenser;

import com.llamalad7.mixinextras.sugar.Local;
import einstein.subtle_effects.networking.clientbound.ClientBoundDispenseBucketPayload;
import einstein.subtle_effects.networking.PayloadSender;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.FillBucketDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 26.4: dispenser behaviours are classes now; the empty bucket one (26.3 DispenseItemBehavior$4) is FillBucketDispenseBehavior
@Mixin(FillBucketDispenseBehavior.class)
public class EmptyBucketDispenseItemBehaviorMixin {

    @Inject(method = "execute", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/dispenser/DispenseBehavior;consumeWithRemainder(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/dispenser/DispenseBehavior$DispenseResult;"))
    private void execute(BlockSource source, ItemStack stack, CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir, @Local(ordinal = 1) ItemStack pickedUpStack) {
        ItemStack pickupStack = new ItemStack(pickedUpStack.getItem());
        if (!pickupStack.isEmpty()) {
            BlockPos pos = source.pos();
            PayloadSender.sendToClientsTracking(source.level(), pos, new ClientBoundDispenseBucketPayload(pickupStack, pos, false));
        }
    }
}
