package top.babyzombie.addons.config;

import com.mojang.blaze3d.platform.InputConstants;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 键位配置（存 {@link InputConstants.Key}，序列化为 {@code key.keyboard.y} 这类名字，
 * 与原版 options.txt 一致，跨版本稳定）。配套编辑器见
 * {@code top.babyzombie.addons.config.gui.GuiOptionEditorInputConstantsKey}。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ConfigEditorKeyMapping {
    int defaultKey() default -1;

    InputConstants.Type type() default InputConstants.Type.KEYSYM;
}
