/*!stonecutter-disabled
package top.babyzombie.addons.mixin.window;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/^*
 * 26.3 专用：SDL 下没有 GLFW 的 setWindowShouldClose，
 * 只能直接改写 Window 的私有关闭状态与回调。
 ^/
@Mixin(Window.class)
public interface WindowCloseAccessor {

    @Accessor("shouldClose")
    void bza$setShouldClose(boolean shouldClose);

    @Accessor("closeCallback")
    void bza$setCloseCallback(Runnable callback);
}
*/