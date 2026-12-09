/*!stonecutter-disabled
package top.babyzombie.addons.mixin.chat;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.CharacterEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.babyzombie.addons.module.chat.containerchat.ContainerChatHelper;

/^*
 * 26.3 的文本输入不再经过 {@code Window.handleEvent}，而是
 * {@code SDLEventHandler.handleTextInputEvent → KeyboardHandler.textInput → charTyped}。
 * 容器内聊天 overlay 不是当前 Screen，所以在这里把字符转给 overlay。
 ^/
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerCharTypedMixin {

    @Inject(method = "charTyped(JLnet/minecraft/client/input/CharacterEvent;)V", at = @At("HEAD"), cancellable = true)
    private void bza$routeCharToOverlay(long window, CharacterEvent event, CallbackInfo ci) {
        if (ContainerChatHelper.handleCharTyped(event)) {
            ci.cancel();
        }
    }
}
*/