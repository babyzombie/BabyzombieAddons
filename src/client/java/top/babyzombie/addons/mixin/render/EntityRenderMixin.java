package top.babyzombie.addons.mixin.render;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.babyzombie.addons.event.EntityRenderEvents;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderMixin {

    //? if >=26.3 {
    /*@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void onRender(E entity, Frustum frustum, double d, double e, double f, float g,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (EntityRenderEvents.BEFORE_RENDER.invoker().beforeRender(entity)) {
            cir.cancel();
        }
    }
    *///?} else {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void onRender(E entity, Frustum frustum, double d, double e, double f,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (EntityRenderEvents.BEFORE_RENDER.invoker().beforeRender(entity)) {
            cir.cancel();
        }
    }
    //?}
}
