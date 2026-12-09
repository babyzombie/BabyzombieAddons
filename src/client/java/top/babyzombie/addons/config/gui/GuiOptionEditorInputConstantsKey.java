package top.babyzombie.addons.config.gui;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.notenoughupdates.moulconfig.GuiTextures;
import io.github.notenoughupdates.moulconfig.common.IMinecraft;
import io.github.notenoughupdates.moulconfig.common.RenderContext;
import io.github.notenoughupdates.moulconfig.common.text.StructuredText;
import io.github.notenoughupdates.moulconfig.gui.GuiComponent;
import io.github.notenoughupdates.moulconfig.gui.GuiImmediateContext;
import io.github.notenoughupdates.moulconfig.gui.KeyboardEvent;
import io.github.notenoughupdates.moulconfig.gui.MouseEvent;
import io.github.notenoughupdates.moulconfig.gui.editors.ComponentEditor;
import io.github.notenoughupdates.moulconfig.internal.Warnings;
import io.github.notenoughupdates.moulconfig.processor.ProcessedOption;

import java.util.List;

/**
 * {@code @ConfigEditorKeyMapping} 的编辑器：读写 {@link InputConstants.Key}，
 * 显示用键名（和原版控制界面一致），因此不受键码空间变化影响。
 * <p>结构参照 SkyHanni 的 {@code GuiOptionEditorInputConstantsKey}。</p>
 */
public class GuiOptionEditorInputConstantsKey extends ComponentEditor {

    private boolean editingKeycode;
    private final GuiComponent component;

    public GuiOptionEditorInputConstantsKey(ProcessedOption option, InputConstants.Key defaultKey) {
        super(option);
        if (option.getType() != InputConstants.Key.class) {
            Warnings.warn("@ConfigEditorKeyMapping 只能用于 InputConstants.Key 字段");
        }

        this.component = wrapComponent(new GuiComponent() {
            @Override
            public int getWidth() {
                return 0;
            }

            @Override
            public int getHeight() {
                return 30;
            }

            @Override
            public void render(GuiImmediateContext context) {
                int height = getHeight();
                RenderContext renderContext = context.getRenderContext();
                int width = getWidth();

                renderContext.drawTexturedRect(GuiTextures.BUTTON, width / 6f - 24f, height - 21f, 48f, 16f);

                InputConstants.Key key = currentKey();
                StructuredText keyName = StructuredText.of(displayName(key));
                StructuredText text = editingKeycode
                        ? StructuredText.of("> ").append(keyName).append(" <")
                        : keyName;
                renderContext.drawStringCenteredScaledMaxWidth(text,
                        IMinecraft.INSTANCE.getDefaultFontRenderer(),
                        width / 6f, height - 13f, false, 38, 0xFF303030);

                int resetX = width / 6 - 24 + 48 + 3;
                int resetY = height - 7 - 14 + 3;
                renderContext.drawTexturedRect(GuiTextures.RESET, resetX, resetY, 10f, 11f);

                int mouseX = context.getMouseX();
                int mouseY = context.getMouseY();
                if (mouseX >= resetX && mouseX < resetX + 10 && mouseY >= resetY && mouseY < resetY + 11) {
                    renderContext.scheduleDrawTooltip(mouseX, mouseY,
                            List.of(StructuredText.of("Reset to Default").red()));
                }
            }

            @Override
            public boolean mouseEvent(MouseEvent event, GuiImmediateContext context) {
                if (!(event instanceof MouseEvent.Click click) || !click.getMouseState()) return false;

                int button = click.getMouseButton();
                if (editingKeycode && button != InputConstants.UNKNOWN.getValue()) {
                    editingKeycode = false;
                    setKey(InputConstants.Type.MOUSE.getOrCreate(button));
                    return true;
                }

                if (button != IMinecraft.INSTANCE.getMouseConstants().left()) return false;

                int height = getHeight();
                int width = getHeight();
                int mouseX = context.getMouseX();
                int mouseY = context.getMouseY();
                if (mouseX > width / 6 - 24 && mouseX < width / 6 + 16
                        && mouseY > height - 7 - 14 && mouseY < height - 7 + 2) {
                    editingKeycode = true;
                    return true;
                }
                if (mouseX > width / 6 - 24 + 48 - 3 && mouseX < width / 6 - 24 + 48 + 13 - 5
                        && mouseY > height - 7 - 14 + 3 && mouseY < height - 7 - 14 + 3 + 11) {
                    setKey(defaultKey);
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyboardEvent(KeyboardEvent event, GuiImmediateContext context) {
                if (!(event instanceof KeyboardEvent.KeyPressed pressed)) return editingKeycode;
                if (!editingKeycode) return false;
                if (pressed.getPressed()) return true;

                editingKeycode = false;
                //? if >=26.3 {
                /*InputConstants.Key key = InputConstants.getKey(new net.minecraft.client.input.KeyEvent(
                        pressed.getKeycode(), pressed.getScancode(), 0));
                *///?} else {
                InputConstants.Key key = InputConstants.Type.KEYSYM.getOrCreate(pressed.getKeycode());
                //?}
                setKey(key == InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_ESCAPE)
                        ? InputConstants.UNKNOWN : key);
                return true;
            }
        });
    }

    @Override
    public GuiComponent getDelegate() {
        return component;
    }

    private InputConstants.Key currentKey() {
        Object value = getOption().get();
        return value instanceof InputConstants.Key key ? key : InputConstants.UNKNOWN;
    }

    private void setKey(InputConstants.Key key) {
        getOption().set(key);
    }

    /** 把 {@code key.keyboard.w} / {@code key.mouse.left} 转成简短显示名。 */
    private static String displayName(InputConstants.Key key) {
        if (key == null || key == InputConstants.UNKNOWN) return "NONE";
        String name = key.getName();
        if (name.startsWith("key.mouse.")) {
            String button = name.substring("key.mouse.".length());
            return "Button " + button;
        }
        if (name.startsWith("key.keyboard.")) {
            String keyName = name.substring("key.keyboard.".length());
            if (keyName.equals("unknown")) return "NONE";
            if (keyName.length() == 1) return keyName.toUpperCase();
            return keyName.substring(0, 1).toUpperCase() + keyName.substring(1);
        }
        return name;
    }
}
