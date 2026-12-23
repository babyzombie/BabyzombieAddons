package top.babyzombie.addons.util.render;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import top.babyzombie.addons.config.ModConfig.WorldRenderPhase;
import top.babyzombie.addons.config.ModConfigManager;

import java.util.function.Consumer;

public final class RenderPhaseRegister {
    private RenderPhaseRegister() {}

    public static void register(Consumer<WorldRenderContext> renderer) {
        // 26.3 的 AFTER_TRANSLUCENT_FEATURES 在主 RenderPass 内触发；RenderPearl 不允许此时写顶点缓冲，
        // 而 WorldRenderUtils 需要自建 RenderPass，所以 26.3 改到主 Pass 关闭后的 AFTER_RENDER_PASS。
        // 26.2 保持原事件不变。
        //? if >=26.3 {
        /*LevelRenderEvents.AFTER_RENDER_PASS.register(ctx -> {
            if (ModConfigManager.get().misc.renderPhase != WorldRenderPhase.AFTER_ENTITIES) return;
            renderer.accept(WorldRenderContext.from(ctx));
        });
        *///?} else {
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(ctx -> {
            if (ModConfigManager.get().misc.renderPhase != WorldRenderPhase.AFTER_ENTITIES) return;
            renderer.accept(WorldRenderContext.from(ctx));
        });
        //?}
        LevelRenderEvents.END_MAIN.register(ctx -> {
            if (ModConfigManager.get().misc.renderPhase != WorldRenderPhase.END_MAIN) return;
            renderer.accept(WorldRenderContext.from(ctx));
        });
    }
}
