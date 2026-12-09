package top.babyzombie.addons.mixin.render;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.babyzombie.addons.util.render.SecondCameraRenderer;

/// 第二相机捕获期间,把玩家实体追加进提取列表(26.2:提取逻辑在 LevelExtractor)。
/// 原版规则:LocalPlayer 只在相机实体 == 玩家时渲染(第一人称看不到自己);
/// 第二相机的相机实体是虚拟 Marker,玩家实体会被剔除,这里手动补上。
@Mixin(LevelExtractor.class)
public class ExtractVisibleEntitiesMixin {

    @Inject(method = "extractVisibleEntities", at = @At("RETURN"))
    private void babyzombieaddons$extractPlayer(Camera camera, Frustum frustum, DeltaTracker deltaTracker,
                                                LevelRenderState output, CallbackInfo ci) {
        if (!SecondCameraRenderer.capturing) return;
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null) return;
        Vec3 camPos = camera.position();
        LevelExtractor self = (LevelExtractor) (Object) this;
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        //? if >=26.3 {
        /*if (!self.isEntityVisible(player, frustum, camPos.x, camPos.y, camPos.z, partialTick, 0L)) return;
        *///?} else {
        if (!self.isEntityVisible(player, frustum, camPos.x, camPos.y, camPos.z)) return;
        //?}
        output.entityRenderStates.add(((LevelExtractorInvoker) self).invokeExtractEntity(player, partialTick));
    }
}
