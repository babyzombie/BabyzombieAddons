package top.babyzombie.addons.util.render;

//? if <26.3
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.BiFunction;

/** 深度测试 outline 的 RenderType 工厂（实体 submitModel 与方块 BlockModelRenderState 共用）。 */
public final class GlowRenderTypes {
    private GlowRenderTypes() {}

    private static final BiFunction<Identifier, Boolean, RenderType> OUTLINE_DEPTH = Util.memoize(
        (tex, cull) -> {
            var setup = RenderSetup.builder(cull
                    ? DepthTestRenderPipelines.OUTLINE_CULL : DepthTestRenderPipelines.OUTLINE_NO_CULL)
                    .withTexture("Sampler0", tex);
            // 26.3 起 RenderSetup 不再携带输出目标，outline 目标由 LevelTargetBundle 统一管理
            //? if <26.3
            setup.setOutputTarget(OutputTarget.OUTLINE_TARGET);
            return RenderType.create("bz_outline_depth",
                    setup.setOutline(RenderSetup.OutlineProperty.IS_OUTLINE).createRenderSetup());
        });

    public static RenderType depthOutline(Identifier tex, boolean cull) {
        return OUTLINE_DEPTH.apply(tex, cull);
    }
}
