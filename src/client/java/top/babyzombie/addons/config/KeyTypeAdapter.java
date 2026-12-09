package top.babyzombie.addons.config;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import com.mojang.blaze3d.platform.InputConstants;
import top.babyzombie.addons.util.KeyCodeCompat;

import java.io.IOException;

/**
 * {@link InputConstants.Key} 的 JSON 适配器：
 * 写出键名（{@code key.keyboard.y}，与原版 options.txt 一致、跨版本稳定）；
 * 读取时兼容旧配置里的数字（GLFW 码），一次性迁移成键名。
 */
public class KeyTypeAdapter extends TypeAdapter<InputConstants.Key> {

    private static final String UNKNOWN_NAME = "key.keyboard.unknown";
    private static final String LEGACY_UNKNOWN_NAME = "key.mouse.0";

    @Override
    public void write(JsonWriter out, InputConstants.Key value) throws IOException {
        out.value(isUnknown(value) ? UNKNOWN_NAME : value.getName());
    }

    @Override
    public InputConstants.Key read(JsonReader in) throws IOException {
        JsonToken token = in.peek();
        if (token == JsonToken.NULL) {
            in.nextNull();
            return InputConstants.UNKNOWN;
        }
        if (token == JsonToken.STRING) {
            return fromName(in.nextString());
        }
        if (token == JsonToken.NUMBER) {
            return KeyCodeCompat.keyFromLegacyNumber(in.nextInt());
        }
        throw new IOException("无法解析键位: " + token);
    }

    private static boolean isUnknown(InputConstants.Key key) {
        if (key == null || key == InputConstants.UNKNOWN) return true;
        String name = key.getName();
        // "key.mouse.0" 是早期版本序列化未绑定键时留下的值（26.3 鼠标键从 1 开始，0 无意义）
        return UNKNOWN_NAME.equals(name) || LEGACY_UNKNOWN_NAME.equals(name);
    }

    private static InputConstants.Key fromName(String name) {
        if (name == null || name.isEmpty() || UNKNOWN_NAME.equals(name) || LEGACY_UNKNOWN_NAME.equals(name)) {
            return InputConstants.UNKNOWN;
        }
        try {
            return InputConstants.getKey(name);
        } catch (Exception e) {
            return InputConstants.UNKNOWN;
        }
    }
}
