/*!stonecutter-disabled
package top.babyzombie.addons.mixin.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.babyzombie.addons.util.render.GlowController;
import top.babyzombie.addons.util.render.GlowDepthRenderer;
import top.babyzombie.addons.util.render.SecondCameraRenderer;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;

/^*
 * 26.3 的发光描边没有独立深度附件：{@code LevelRenderer.executeOutline} 创建 RenderPass 时
 * 深度传的是 null。这里在创建 outline pass 前把主场景深度拷进 {@link GlowDepthRenderer} 的纹理，
 * 再把该纹理作为深度附件传入，从而恢复"被墙挡住的描边"。
 *
 * <p>第二相机捕获期间不能用主画面尺寸的 glow 深度纹理（和子相机 outline 目标尺寸不一致），
 * 改用子相机 outline 目标自身的深度附件并清成 1.0：深度测试描边在子相机里等同于"全部可见"，
 * 但管线要求的深度附件存在，不会触发驱动层崩溃。</p>
 ^/
@Mixin(LevelRenderer.class)
public class GlowOutlinePassMixin {

    @Redirect(
            method = "executeOutline(Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;)V",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/CommandEncoder;createRenderPass"
                            + "(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/textures/GpuTextureView;"
                            + "Ljava/util/Optional;Lcom/mojang/blaze3d/textures/GpuTextureView;"
                            + "Ljava/util/OptionalDouble;)Lcom/mojang/blaze3d/systems/RenderPass;"))
    private RenderPass bza$outlinePassWithGlowDepth(CommandEncoder encoder, Supplier<String> name,
                                                    GpuTextureView colorView, Optional<Vector4fc> clearColor,
                                                    GpuTextureView depthView, OptionalDouble depthClear) {
        // 没有深度测试发光时保持原版（深度为 null）
        if (!GlowController.isAnyDepthTestRequested()) {
            return encoder.createRenderPass(name, colorView, clearColor, depthView, depthClear);
        }

        if (SecondCameraRenderer.capturing) {
            // 用子相机场景目标的深度做遮挡判定：第二相机里同样只画"被墙挡住"的描边。
            // 不清深度（场景 pass 先执行，GPU 执行到 outline 时深度已就绪）。
            GpuTextureView captureDepth = SecondCameraRenderer.captureDepthView();
            if (captureDepth == null) {
                RenderTarget outlineTarget = ((LevelRendererAccessor) (Object) this).getEntityOutlineTarget();
                captureDepth = outlineTarget != null ? outlineTarget.getDepthTextureView() : depthView;
            }
            return encoder.createRenderPass(name, colorView, clearColor, captureDepth, OptionalDouble.empty());
        }

        GlowDepthRenderer.INSTANCE.updateGlowDepthTexDepth();
        return encoder.createRenderPass(name, colorView, clearColor,
                GlowDepthRenderer.INSTANCE.getGlowDepthTexture(), OptionalDouble.empty());
    }
}
*/