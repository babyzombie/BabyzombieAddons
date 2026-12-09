package top.babyzombie.addons.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import top.babyzombie.addons.mixin.screen.KeyMappingAccessor;

import java.util.ArrayList;
import java.util.List;

public final class KeyBindingUtil {

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("babyzombieaddons", "main"));
    private static final List<KeyMapping> all = new ArrayList<>();

    private KeyBindingUtil() {}

    public static KeyMapping register(String translationKey, int defaultKey) {
        // defaultKey 是当前版本 InputConstants 常量（26.3 已是 scancode），不能再做旧码转换；
        // 负数（-1）在 26.3 要用 UNKNOWN 的值，否则 KeyMapping.setAll 会越界
        int code = defaultKey < 0 ? InputConstants.UNKNOWN.getValue() : defaultKey;
        var km = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(translationKey, InputConstants.Type.KEYSYM, code, CATEGORY));
        all.add(km);
        return km;
    }

    public static List<KeyMapping> getAll() { return all; }

    /**
     * 将配置中的 int 键码同步到 KeyMapping 对象。
     */
    public static void syncToKeyMapping(KeyMapping km, int configKeyCode) {
        km.setKey(toKey(configKeyCode));
    }

    /**
     * 按 MC 惯例把配置中的裸键码（26.2/GLFW 语义）转换为 Key：
     * 0-7 为鼠标按键，其余为键盘键。26.3 的换算交给 {@link KeyCodeCompat}。
     */
    public static InputConstants.Key toKey(int configKeyCode) {
        return KeyCodeCompat.keyFromLegacy(configKeyCode);
    }

    /**
     * 从 KeyMapping 读取当前键码，统一换算回配置使用的 GLFW 语义。
     */
    public static int keyCodeFrom(KeyMapping km) {
        return KeyCodeCompat.legacyCodeFrom(((KeyMappingAccessor) (Object) km).getBoundKey());
    }
}
