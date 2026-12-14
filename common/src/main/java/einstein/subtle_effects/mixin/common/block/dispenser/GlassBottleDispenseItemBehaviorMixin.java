package einstein.subtle_effects.mixin.common.block.dispenser;

import einstein.subtle_effects.networking.clientbound.ClientBoundDispenseBucketPayload;
import einstein.subtle_effects.networking.PayloadSender;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.FillBottleDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 26.4: dispenser behaviours are classes now; the glass bottle one (26.3 DispenseItemBehavior$9) is FillBottleDispenseBehavior
@Mixin(FillBottleDispenseBehavior.class)
public class GlassBottleDispenseItemBehaviorMixin {

    @Inject(method = "execute", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/alchemy/PotionContents;createItemStack(Lnet/minecraft/world/item/Item;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/item/ItemStack;"))
    private void execute(BlockSource source, ItemStack stack, CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir) {
        BlockPos pos = source.pos();
        PayloadSender.sendToClientsTracking(source.level(), pos, new ClientBoundDispenseBucketPayload(new ItemStack(Items.WATER_BUCKET), pos, false));
    }
}
