package top.babyzombie.addons.util;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * 配置里的裸键码是 26.2 时代（GLFW）的语义，26.3 换成 SDL3 scancode 后，
 * 直接用旧值会越界（{@code InputConstants.isKeyDown} 按 scancode 索引）。
 * <p>这里在 26.3 分支把旧码转换成 SDL scancode，配置格式保持不变；
 * 26.2 分支原样返回。</p>
 */
public final class KeyCodeCompat {
    private KeyCodeCompat() {}

    private static final int UNKNOWN = -1;

    /** 旧鼠标键（GLFW 0=左 1=右 2=中 3=侧1 4=侧2）转 SDL（1=左 2=中 3=右 4=侧1 5=侧2）。 */
    private static int legacyMouseToSdl(int legacyMouse) {
        return switch (legacyMouse) {
            case 0 -> 1;
            case 1 -> 3;
            case 2 -> 2;
            case 3 -> 4;
            case 4 -> 5;
            case 5 -> 6;
            case 6 -> 7;
            case 7 -> 8;
            default -> UNKNOWN;
        };
    }

    /** 旧键盘码（GLFW key）转 SDL scancode；无法映射返回 -1。 */
    private static int legacyKeyboardToSdl(int glfw) {
        // A-Z：GLFW 65..90 -> SDL 4..29
        if (glfw >= 65 && glfw <= 90) return glfw - 61;
        // 0-9：GLFW 48..57 -> SDL 30..39（1..9 在前，0 在 39）
        if (glfw >= 48 && glfw <= 57) return glfw == 48 ? 39 : glfw - 18;
        // F1-F12：GLFW 290..301 -> SDL 58..69
        if (glfw >= 290 && glfw <= 301) return glfw - 232;
        return switch (glfw) {
            case 32 -> 44;   // space
            case 39 -> 52;   // apostrophe
            case 44 -> 54;   // comma
            case 45 -> 45;   // minus
            case 46 -> 55;   // period
            case 47 -> 56;   // slash
            case 59 -> 51;   // semicolon
            case 61 -> 46;   // equal
            case 91 -> 47;   // left bracket
            case 92 -> 49;   // backslash
            case 93 -> 48;   // right bracket
            case 96 -> 53;   // grave
            case 256 -> 41;  // escape
            case 257 -> 40;  // enter
            case 258 -> 43;  // tab
            case 259 -> 42;  // backspace
            case 260 -> 73;  // insert
            case 261 -> 76;  // delete
            case 262 -> 79;  // right
            case 263 -> 80;  // left
            case 264 -> 81;  // down
            case 265 -> 82;  // up
            case 266 -> 75;  // page up
            case 267 -> 78;  // page down
            case 268 -> 74;  // home
            case 269 -> 77;  // end
            case 280 -> 57;  // caps lock
            case 281 -> 71;  // scroll lock
            case 282 -> 83;  // num lock
            case 283 -> 70;  // print screen
            case 284 -> 72;  // pause
            case 320 -> 98;  // kp 0
            case 321 -> 89;  // kp 1
            case 322 -> 90;  // kp 2
            case 323 -> 91;  // kp 3
            case 324 -> 92;  // kp 4
            case 325 -> 93;  // kp 5
            case 326 -> 94;  // kp 6
            case 327 -> 95;  // kp 7
            case 328 -> 96;  // kp 8
            case 329 -> 97;  // kp 9
            case 330 -> 99;  // kp period
            case 331 -> 84;  // kp divide
            case 332 -> 85;  // kp multiply
            case 333 -> 86;  // kp minus
            case 334 -> 87;  // kp plus
            case 335 -> 88;  // kp enter
            case 336 -> 103; // kp equal
            case 340 -> 225; // left shift
            case 341 -> 224; // left ctrl
            case 342 -> 226; // left alt
            case 343 -> 227; // left super
            case 344 -> 229; // right shift
            case 345 -> 228; // right ctrl
            case 346 -> 230; // right alt
            case 347 -> 231; // right super
            default -> UNKNOWN;
        };
    }

    /** 配置里的裸键码 → {@link InputConstants.Key}。 */
    public static InputConstants.Key keyFromLegacy(int legacyCode) {
        if (legacyCode < 0) return InputConstants.UNKNOWN;
        //? if >=26.3 {
        /*if (legacyCode <= 7) {
            int mouse = legacyMouseToSdl(legacyCode);
            return mouse == UNKNOWN ? InputConstants.UNKNOWN : InputConstants.Type.MOUSE.getOrCreate(mouse);
        }
        int scancode = legacyKeyboardToSdl(legacyCode);
        return scancode == UNKNOWN ? InputConstants.UNKNOWN : InputConstants.Type.KEYSYM.getOrCreate(scancode);
        *///?} else {
        if (legacyCode <= 7) {
            return InputConstants.Type.MOUSE.getOrCreate(legacyCode);
        }
        return InputConstants.Type.KEYSYM.getOrCreate(legacyCode);
        //?}
    }

    /**
     * 配置里的裸键码 → KeyMapping 构造用的键盘码。
     * <p>注意 26.3 的"未绑定"是 {@code InputConstants.UNKNOWN}（value = 0），
     * 不是 -1：用 -1 构造的 KeyMapping 会在 {@code KeyMapping.setAll()} 里按 -1
     * 索引 SDL 键盘状态而崩端。</p>
     */
    public static int keyboardCodeFromLegacy(int legacyCode) {
        if (legacyCode < 0) return InputConstants.UNKNOWN.getValue();
        //? if >=26.3 {
        /*if (legacyCode <= 7) return InputConstants.UNKNOWN.getValue();
        int converted = legacyKeyboardToSdl(legacyCode);
        return converted == UNKNOWN ? InputConstants.UNKNOWN.getValue() : converted;
        *///?} else {
        return legacyCode;
        //?}
    }

    private static java.util.Map<Integer, Integer> buildInverse() {
        var map = new java.util.HashMap<Integer, Integer>();
        for (int glfw = 0; glfw <= 400; glfw++) {
            int sdl = legacyKeyboardToSdl(glfw);
            if (sdl != UNKNOWN) map.putIfAbsent(sdl, glfw);
        }
        return map;
    }

    private static final java.util.Map<Integer, Integer> SDL_TO_LEGACY = buildInverse();

    private static int sdlMouseToLegacy(int sdlMouse) {
        return switch (sdlMouse) {
            case 1 -> 0;
            case 3 -> 1;
            case 2 -> 2;
            case 4 -> 3;
            case 5 -> 4;
            case 6 -> 5;
            case 7 -> 6;
            case 8 -> 7;
            default -> UNKNOWN;
        };
    }

    /** {@link InputConstants.Key} → 配置里的裸键码（26.3 反向换算回 GLFW 语义）。 */
    public static int legacyCodeFrom(InputConstants.Key key) {
        if (key == null) return UNKNOWN;
        //? if >=26.3 {
        /*if (key.getType() == InputConstants.Type.MOUSE) {
            return sdlMouseToLegacy(key.getValue());
        }
        return SDL_TO_LEGACY.getOrDefault(key.getValue(), UNKNOWN);
        *///?} else {
        return key.getValue();
        //?}
    }

    // ── 配置编辑器（MoulConfig）与当前版本原生码之间的换算 ──
    // 26.3 的 MoulConfig 键盘监听给的是 SDL 码，而配置里统一存 GLFW 语义，
    // 所以在编辑器写入/显示两个边界做换算。

    /** 当前版本的键盘常量 → 配置用的 GLFW 语义（用于字段初始值）。 */
    public static int legacyDefault(int currentVersionKey) {
        return keyToLegacy(currentVersionKey);
    }

    /** 当前版本原生键盘码 → 配置用的 GLFW 语义（编辑器写入）。 */
    public static int keyToLegacy(int nativeKey) {
        if (nativeKey < 0) return UNKNOWN;
        //? if >=26.3 {
        /*return SDL_TO_LEGACY.getOrDefault(nativeKey, UNKNOWN);
        *///?} else {
        return nativeKey;
        //?}
    }

    /** 当前版本原生鼠标键 → 配置用的 GLFW 语义（编辑器写入）。 */
    public static int mouseToLegacy(int nativeMouse) {
        if (nativeMouse < 0) return UNKNOWN;
        //? if >=26.3 {
        /*return sdlMouseToLegacy(nativeMouse);
        *///?} else {
        return nativeMouse;
        //?}
    }

    /** 配置里的 GLFW 语义 → 当前版本原生键码（编辑器显示）。 */
    public static int legacyToNative(int legacyCode) {
        if (legacyCode < 0) return InputConstants.UNKNOWN.getValue();
        //? if >=26.3 {
        /*if (legacyCode <= 7) {
            int mouse = legacyMouseToSdl(legacyCode);
            return mouse == UNKNOWN ? InputConstants.UNKNOWN.getValue() : mouse;
        }
        int scancode = legacyKeyboardToSdl(legacyCode);
        return scancode == UNKNOWN ? InputConstants.UNKNOWN.getValue() : scancode;
        *///?} else {
        return legacyCode;
        //?}
    }
}
