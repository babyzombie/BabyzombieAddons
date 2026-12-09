package top.babyzombie.addons.mixin.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.babyzombie.addons.util.PlayerScaleState;

@Mixin(LivingEntityRenderer.class)
public abstract class PlayerScaleMixin {

    // 26.3 的 LivingEntityRenderer 有两个 extractRenderState 重载，写全描述符避免歧义
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("HEAD"))
    private void onExtractState(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        if (entity == Minecraft.getInstance().player) {
            state.setData(PlayerScaleState.IS_LOCAL_PLAYER_STATE, true);
        }
    }
}
