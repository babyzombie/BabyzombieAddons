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

    /** 用当前版本的 {@code InputConstants.KEY_*} 常量注册键位；负数等表示未绑定。 */
    public static KeyMapping register(String translationKey, int defaultKey) {
        InputConstants.Key key = defaultKey < 0
                ? InputConstants.UNKNOWN
                : InputConstants.Type.KEYSYM.getOrCreate(defaultKey);
        return register(translationKey, key);
    }

    public static KeyMapping register(String translationKey, InputConstants.Key defaultKey) {
        var km = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(translationKey, defaultKey.getType(), defaultKey.getValue(), CATEGORY));
        all.add(km);
        return km;
    }

    public static List<KeyMapping> getAll() { return all; }

    /** 把配置里的键位同步到 KeyMapping。 */
    public static void syncToKeyMapping(KeyMapping km, InputConstants.Key key) {
        km.setKey(key);
    }

    /** 读取 KeyMapping 当前绑定值（与配置同为 {@link InputConstants.Key}）。 */
    public static InputConstants.Key keyFrom(KeyMapping km) {
        return ((KeyMappingAccessor) (Object) km).getBoundKey();
    }
}
