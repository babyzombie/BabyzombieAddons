/*!stonecutter-disabled
package top.babyzombie.addons.mixin.window;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.babyzombie.addons.module.chat.containerchat.ContainerChatHelper;

/^*
 * 26.3 专用：SDL 没有可注册的输入回调，只能在 {@code Window.handleEvent} 入口旁听；
 * 聊天层消费掉的事件直接取消原版处理。
 ^/
@Mixin(Window.class)
public abstract class WindowSdlEventMixin {

    @Inject(method = "handleEvent", at = @At("HEAD"), cancellable = true)
    private void bza$onSdlEvent(org.lwjgl.sdl.SDL_Event event, CallbackInfo ci) {
        if (ContainerChatHelper.onSdlEvent(event)) {
            ci.cancel();
        }
    }
}
*/