/*!stonecutter-disabled
package top.babyzombie.addons.mixin.render;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

/^*
 * 26.3 专用兜底：{@code InputConstants.isKeyDown(int)} 直接用 key 索引 SDL 键盘状态（512 项），
 * 任何越界键码都会抛 {@code IndexOutOfBoundsException}（例如配置里遗留的旧键码）。
 * 这里把越界值当作"未按下"，每个键码只警告一次。
 ^/
@Mixin(InputConstants.class)
public class InputConstantsGuardMixin {

    private static final int SDL_SCANCODE_COUNT = 512;
    private static final Set<Integer> WARNED = new HashSet<>();

    @Inject(method = "isKeyDown(I)Z", at = @At("HEAD"), cancellable = true)
    private static void bza$guardKeyIndex(int key, CallbackInfoReturnable<Boolean> cir) {
        if (key < 0 || key >= SDL_SCANCODE_COUNT) {
            boolean first;
            synchronized (WARNED) {
                first = WARNED.add(key);
            }
            if (first) {
                org.slf4j.LoggerFactory.getLogger("BZA-KEYGUARD")
                        .warn("[BZA] 越界键码 {}（应为旧配置遗留），按未按下处理", key);
            }
            cir.setReturnValue(false);
        }
    }
}
*/