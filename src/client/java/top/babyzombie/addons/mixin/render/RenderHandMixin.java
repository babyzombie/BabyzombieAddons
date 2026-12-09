package top.babyzombie.addons.mixin.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
//? if >=26.3 {
/*import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
*///?} else {
import net.minecraft.client.renderer.ItemInHandRenderer;
//?}
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.babyzombie.addons.config.ModConfigManager;
import top.babyzombie.addons.util.AlphaSubmitNodeCollector;

//? if >=26.3 {
/*@Mixin(FirstPersonHandsAndItemsRenderer.class)
*///?} else {
@Mixin(ItemInHandRenderer.class)
//?}
public class RenderHandMixin {

    /// ---- 手臂/物品透明度 ----

    //? if >=26.3 {
    /*@ModifyVariable(method = "submitHandsWithItems", at = @At("HEAD"), argsOnly = true)
    private SubmitNodeCollector wrapHandCollector(SubmitNodeCollector submitNodeCollector) {
        float alpha = ModConfigManager.get().general.handRender.alpha;
        if (alpha >= 1.0f) return submitNodeCollector;
        return new AlphaSubmitNodeCollector(submitNodeCollector, alpha);
    }
    *///?} else {
    @ModifyVariable(method = "submitHandsWithItems", at = @At("HEAD"), argsOnly = true, name = "submitNodeCollector")
    private SubmitNodeCollector wrapHandCollector(SubmitNodeCollector submitNodeCollector) {
        float alpha = ModConfigManager.get().general.handRender.alpha;
        if (alpha >= 1.0f) return submitNodeCollector;
        return new AlphaSubmitNodeCollector(submitNodeCollector, alpha);
    }
    //?}

    /// ---- disableAll ----

    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void disableHandRender(CallbackInfo ci) {
        if (ModConfigManager.get().general.handRender.disableAll) {
            ci.cancel();
        }
    }

    // 26.3 的手持缩放/手臂缩放：26.3 把双手数据收进 FirstPersonHandsAndItemsRenderState，
    // 物品提交走 ItemStackRenderState.submit，因此缩放在 submit 调用前施加位姿变换。
    // 注意：26.3 的 swapHands 暂未移植 —— mainHandRenderState/offHandRenderState 在
    // FirstPersonHandsAndItemsRenderState 里是 final，无法像 26.2 那样直接对调；
    // 需要改在提取阶段交换，待单独处理。
    //? if >=26.3 {
    /*// 换手时物品已在提取阶段互换，但手臂侧别仍按 mainArm 决定，
    // 这里在渲染单只手前后临时翻转 AvatarRenderState.mainArm，让手臂跟物品同侧。
    @Unique
    private static HumanoidArm bza$savedMainArm;

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void bza$flipArmSide(net.minecraft.client.renderer.state.level.PlayerRenderState playerState,
                                 net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState handState,
                                 float f1, float f2, InteractionHand hand, float f3, ItemStack stack,
                                 float f4, PoseStack poseStack, SubmitNodeCollector collector, int light,
                                 CallbackInfo ci) {
        bza$savedMainArm = null;
        if (!ModConfigManager.get().general.handRender.swapHands) return;
        var avatar = playerState.avatarRenderState;
        if (avatar != null) {
            bza$savedMainArm = avatar.mainArm;
            avatar.mainArm = avatar.mainArm.getOpposite();
        }
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void bza$restoreArmSide(net.minecraft.client.renderer.state.level.PlayerRenderState playerState,
                                    net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState handState,
                                    float f1, float f2, InteractionHand hand, float f3, ItemStack stack,
                                    float f4, PoseStack poseStack, SubmitNodeCollector collector, int light,
                                    CallbackInfo ci) {
        if (bza$savedMainArm == null) return;
        var avatar = playerState.avatarRenderState;
        if (avatar != null) {
            avatar.mainArm = bza$savedMainArm;
        }
        bza$savedMainArm = null;
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit"
                    + "(Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V",
            ordinal = 0))
    private void applyItemScaleMain(net.minecraft.client.renderer.state.level.PlayerRenderState playerState,
                                    net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState handState,
                                    float f1, float f2, InteractionHand hand, float f3, ItemStack stack,
                                    float f4, PoseStack poseStack, SubmitNodeCollector collector, int light,
                                    CallbackInfo ci) {
        applyItemScale(playerState, hand, poseStack);
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit"
                    + "(Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V",
            ordinal = 1))
    private void applyItemScaleOff(net.minecraft.client.renderer.state.level.PlayerRenderState playerState,
                                   net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState handState,
                                   float f1, float f2, InteractionHand hand, float f3, ItemStack stack,
                                   float f4, PoseStack poseStack, SubmitNodeCollector collector, int light,
                                   CallbackInfo ci) {
        applyItemScale(playerState, hand, poseStack);
    }

    @Unique
    private static void applyItemScale(net.minecraft.client.renderer.state.level.PlayerRenderState playerState,
                                       InteractionHand hand, PoseStack poseStack) {
        var cfg = ModConfigManager.get().general.handRender;
        HumanoidArm arm = playerState.avatarRenderState != null
                ? playerState.avatarRenderState.mainArm : HumanoidArm.RIGHT;
        float inv = hand == InteractionHand.MAIN_HAND
                ? (arm == HumanoidArm.RIGHT ? 1.0F : -1.0F)
                : (arm == HumanoidArm.RIGHT ? -1.0F : 1.0F);
        poseStack.translate(inv * cfg.itemOffsetX, cfg.itemOffsetY, 0.0F);
        poseStack.scale(cfg.itemScale, cfg.itemScale, cfg.itemScale);
    }

    // 26.3 的 renderPlayerArm 只有两处 translate：ordinal 0 是手臂基座（屏幕右下的锚点），
    // ordinal 1 是手臂局部偏移（在它之后缩放会让手臂飞到右上）。
    // 26.2 的补偿公式在这里会产生 +0.5 的上移（缩小=悬空），这里只做纯缩放。
    @Inject(method = "renderPlayerArm", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V",
            ordinal = 0, shift = At.Shift.AFTER))
    private void applyArmScale(PoseStack poseStack, SubmitNodeCollector collector, int light,
                               float f1, float f2, HumanoidArm arm,
                               net.minecraft.client.renderer.state.level.PlayerRenderState playerState,
                               CallbackInfo ci) {
        float s = ModConfigManager.get().general.handRender.itemScale;
        poseStack.scale(s, s, s);
    }
    *///?}

    //? if <26.3 {
    /// ---- swapHands ----

    @ModifyArg(method = "submitHandsWithItems",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
                    ordinal = 0),
            index = 3)
    private InteractionHand swapMainHand(InteractionHand hand) {
        if (ModConfigManager.get().general.handRender.swapHands) {
            return InteractionHand.OFF_HAND;
        }
        return hand;
    }

    @ModifyArg(method = "submitHandsWithItems",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
                    ordinal = 1),
            index = 3)
    private InteractionHand swapOffHand(InteractionHand hand) {
        if (ModConfigManager.get().general.handRender.swapHands) {
            return InteractionHand.MAIN_HAND;
        }
        return hand;
    }

    @Redirect(method = "submitArmWithItem",
            at = @At(value = "FIELD",
                    target = "Lnet/minecraft/world/InteractionHand;MAIN_HAND:Lnet/minecraft/world/InteractionHand;", opcode = Opcodes.GETSTATIC))
    private InteractionHand redirectMainHand() {
        if (ModConfigManager.get().general.handRender.swapHands) {
            return InteractionHand.OFF_HAND;
        }
        return InteractionHand.MAIN_HAND;
    }

    @Redirect(method = "submitArmWithItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/player/AbstractClientPlayer;getMainArm()Lnet/minecraft/world/entity/HumanoidArm;"))
    private HumanoidArm redirectMainArm(AbstractClientPlayer player) {
        if (ModConfigManager.get().general.handRender.swapHands) {
            return player.getMainArm().getOpposite();
        }
        return player.getMainArm();
    }

    /// ---- item scale ----

    @Inject(method = "submitArmWithItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
                    ordinal = 0))
    private void applyItemScale0(AbstractClientPlayer player, float frameInterp, float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci) {
        var cfg = ModConfigManager.get().general;
        float inv = hand == InteractionHand.MAIN_HAND
                ? (player.getMainArm() == HumanoidArm.RIGHT ? 1.0F : -1.0F)
                : (player.getMainArm() == HumanoidArm.RIGHT ? -1.0F : 1.0F);
        poseStack.translate(inv * cfg.handRender.itemOffsetX, cfg.handRender.itemOffsetY, 0.0F);
        poseStack.scale(cfg.handRender.itemScale, cfg.handRender.itemScale, cfg.handRender.itemScale);
    }

    @Inject(method = "submitArmWithItem",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
                    ordinal = 1))
    private void applyItemScale1(AbstractClientPlayer player, float frameInterp, float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci) {
        var cfg = ModConfigManager.get().general;
        float inv = hand == InteractionHand.MAIN_HAND
                ? (player.getMainArm() == HumanoidArm.RIGHT ? 1.0F : -1.0F)
                : (player.getMainArm() == HumanoidArm.RIGHT ? -1.0F : 1.0F);
        poseStack.translate(inv * cfg.handRender.itemOffsetX, cfg.handRender.itemOffsetY, 0.0F);
        poseStack.scale(cfg.handRender.itemScale, cfg.handRender.itemScale, cfg.handRender.itemScale);
    }

    @Inject(method = "renderPlayerArm",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V",
                    ordinal = 2,
                    shift = At.Shift.AFTER))
    private void applyArmScale(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, float inverseArmHeight, float attackValue, HumanoidArm arm, CallbackInfo ci) {
        float s = ModConfigManager.get().general.handRender.itemScale;
        float inv = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        float t = 1.0F / s - 1.0F;
        poseStack.scale(s, s, s);
        poseStack.translate(inv * -0.2F * t, 0.5F * t, 0.0F);
    }
    //?}
}
