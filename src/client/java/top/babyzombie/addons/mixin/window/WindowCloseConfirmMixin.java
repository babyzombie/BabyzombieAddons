package top.babyzombie.addons.mixin.window;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
//? if <26.3
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.babyzombie.addons.config.ModConfigManager;
import top.babyzombie.addons.module.misc.ExitConfirmScreen;

/**
 * 窗口关闭二次确认。
 * <p>
 * 所有窗口关闭请求（点 × / Alt+F4 / 系统菜单）都走 Window 的 closeCallback。
 * 这里接管 {@code setWindowCloseCallback} 的注册：开关打开时改为弹确认界面并取消关闭，
 * 关闭时执行原回调。
 */
@Mixin(Window.class)
public abstract class WindowCloseConfirmMixin {

    @Inject(method = "setWindowCloseCallback", at = @At("HEAD"), cancellable = true)
    private void babyzombieAddons$ownWindowCloseCallback(Runnable task, CallbackInfo ci) {
        ci.cancel();

        //? if >=26.3 {
        /*Window self = (Window) (Object) this;
        ((WindowCloseAccessor) (Object) self).bza$setCloseCallback(() -> {
            if (ModConfigManager.get().general.pauseScreen.confirmWindowClose) {
                ExitConfirmScreen.onWindowClose(Minecraft.getInstance(), 0L);
            } else if (task != null) {
                task.run();
            }
        });
        *///?} else {
        long handle = ((Window) (Object) this).handle();
        GLFW.glfwSetWindowCloseCallback(handle, id -> {
            if (ModConfigManager.get().general.pauseScreen.confirmWindowClose) {
                ExitConfirmScreen.onWindowClose(Minecraft.getInstance(), id);
            } else if (task != null) {
                task.run();
            }
        });
        //?}
    }
}
