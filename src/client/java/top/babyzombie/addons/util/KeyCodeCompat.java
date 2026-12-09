package top.babyzombie.addons.util;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * 配置键位与当前版本键码的换算。
 * <p>配置里存的键位是「当前版本原生语义」：26.2 是 GLFW 码（0-7 鼠标，其余键盘），
 * 26.3 是 SDL（1-3 鼠标，&gt;=4 为 scancode）。跨版本升级时用 {@link KeybindMigration}
 * 把旧值一次性迁移过来，之后不再做双向换算。</p>
 */
public final class KeyCodeCompat {
    private KeyCodeCompat() {}

    /** 旧鼠标键（GLFW 0=左 1=右 2=中 3=侧1 4=侧2）转 SDL（1=左 2=中 3=右 4=侧1 5=侧2）。 */
    static int legacyMouseToSdl(int legacyMouse) {
        return switch (legacyMouse) {
            case 0 -> 1;
            case 1 -> 3;
            case 2 -> 2;
            case 3 -> 4;
            case 4 -> 5;
            case 5 -> 6;
            case 6 -> 7;
            case 7 -> 8;
            default -> -1;
        };
    }

    /** 旧键盘码（GLFW key）转 SDL scancode；无法映射返回 -1。 */
    static int legacyKeyboardToSdl(int glfw) {
        // A-Z：GLFW 65..90 -> SDL 4..29
        if (glfw >= 65 && glfw <= 90) return glfw - 61;
        // 0-9：GLFW 48..57 -> SDL 39（0）、30..38（1..9）
        if (glfw >= 48 && glfw <= 57) return glfw == 48 ? 39 : glfw - 19;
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
            default -> -1;
        };
    }

    /** 配置值 → {@link InputConstants.Key}（按当前版本原生语义解释）。 */
    public static InputConstants.Key keyFromConfig(int code) {
        if (code < 0) return InputConstants.UNKNOWN;
        //? if >=26.3 {
        /*if (code <= 3) {
            return InputConstants.Type.MOUSE.getOrCreate(code);
        }
        return InputConstants.Type.KEYSYM.getOrCreate(code);
        *///?} else {
        if (code <= 7) {
            return InputConstants.Type.MOUSE.getOrCreate(code);
        }
        return InputConstants.Type.KEYSYM.getOrCreate(code);
        //?}
    }

    /** 配置值 → KeyMapping 构造用的键盘码（鼠标键回退为 UNKNOWN）。 */
    public static int keyboardCodeFromConfig(int code) {
        if (code < 0) return InputConstants.UNKNOWN.getValue();
        //? if >=26.3 {
        /*if (code <= 3) return InputConstants.UNKNOWN.getValue();
        return code;
        *///?} else {
        return code;
        //?}
    }

    /** 旧版数字键码 → {@link InputConstants.Key}（用于配置反序列化的兼容路径）。 */
    public static InputConstants.Key keyFromLegacyNumber(int legacy) {
        if (legacy < 0) return InputConstants.UNKNOWN;
        //? if >=26.3 {
        /*if (legacy <= 7) {
            int mouse = legacyMouseToSdl(legacy);
            return mouse < 0 ? InputConstants.UNKNOWN : InputConstants.Type.MOUSE.getOrCreate(mouse);
        }
        int scancode = legacyKeyboardToSdl(legacy);
        return scancode < 0 ? InputConstants.UNKNOWN : InputConstants.Type.KEYSYM.getOrCreate(scancode);
        *///?} else {
        if (legacy <= 7) return InputConstants.Type.MOUSE.getOrCreate(legacy);
        return InputConstants.Type.KEYSYM.getOrCreate(legacy);
        //?}
    }
}
