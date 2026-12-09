package top.babyzombie.addons.module.chat.containerchat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.platform.InputConstants;
//? if <26.3 {
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallbackI;
import org.lwjgl.glfw.GLFWMouseButtonCallbackI;
import org.lwjgl.glfw.GLFWScrollCallbackI;
//?}
import top.babyzombie.addons.mixin.chat.ChatScreenAccessor;
import top.babyzombie.addons.config.ModConfigManager;
import top.babyzombie.addons.util.ItemUtils;
import org.jetbrains.annotations.Nullable;

public final class ContainerChatHelper {

    private ContainerChatHelper() {}

    static ChatScreen overlay;
    static Screen host;
    static boolean inputFocused;

    //? if <26.3 {
    private static GLFWCharCallbackI previousCharCallback;
    private static GLFWScrollCallbackI previousScrollCallback;
    private static GLFWMouseButtonCallbackI previousMouseButtonCallback;
    //?}

    public static boolean isActive() { return overlay != null; }
    public static boolean isInputFocused() { return inputFocused; }

    /**
     * 26.3：键盘/输入法产生的字符交给 overlay 的聊天输入框。
     *
     * @return 是否已消费（消费后调用方应取消原版分发）
     */
    public static boolean handleCharTyped(CharacterEvent event) {
        if (!inputFocused || overlay == null) return false;
        overlay.charTyped(event);
        return true;
    }
    public static ChatScreen getOverlay() { return overlay; }

    /**
     * 按「发送物品格式」配置生成分享文本。容器物品、REI/RRV 悬停物品都走这里：
     * neuName 从 Skyblocker / custom_data 解析，拿不到（非 SkyBlock 物品）时回退为物品名。
     * 结果以 [物品] 方括号包裹，方便接收端识别边界。
     */
    public static String buildSendText(ItemStack stack) {
        String name = stack.getHoverName().getString();
        if (stack.getCount() > 1) name += " x" + stack.getCount();
        return "[" + applySendMode(ItemUtils.getNeuName(stack), name) + "]";
    }

    /**
     * 把物品分享文本插进聊天栏，并把焦点交回聊天输入框（分享完的下一步是继续编辑 / 发送）。
     * <p>两条分享路径的这次点击都被上层抢先消费掉，谁都不会替我们聚焦：
     * 容器物品走 {@code AbstractContainerScreen.mouseClicked}，其 HEAD 注入按「点没点聊天框」
     * 把焦点设成了 false；REI/RRV 物品在系统输入层就被拦下，根本不进 mouseClicked /
     * afterMouseAction。所以插入文本后必须在这里补一次聚焦，
     * 否则焦点留在背包 / REI 页面上，接着打字没反应。
     */
    public static void insertShareText(ItemStack stack) {
        if (overlay == null) return;
        ((ChatScreenAccessor) overlay).getInput().insertText(buildSendText(stack) + " ");
        setInputFocused(true);
    }

    private static String applySendMode(@Nullable String skyblockId, String name) {
        var mode = ModConfigManager.get().general.chat.chatSendItemMode;
        return switch (mode) {
            case ID -> skyblockId != null ? skyblockId : name;
            case ID_NAME -> skyblockId != null ? skyblockId + " " + name : name;
            default -> name;
        };
    }

    public static boolean isBlocklistedContainer(AbstractContainerScreen<?> screen) {
        String name = screen.getClass().getName();
        return name.contains("AnvilScreen") || name.contains("CreativeModeInventoryScreen");
    }

    public static boolean isBlocklistedScreen(Screen screen) {
        if (screen instanceof AbstractContainerScreen<?> c) return isBlocklistedContainer(c);
        String name = screen.getClass().getName();
        return name.contains("SignEdit") || name.contains("BookEdit") || name.contains("CommandBlock");
    }

    public static void setInputFocused(boolean focused) {
        inputFocused = focused;
        if (overlay != null) {
            var input = ((ChatScreenAccessor) overlay).getInput();
            input.setFocused(focused);
            input.setEditable(focused);
        }
    }

    public static void activate(Screen screen, ChatScreen chatScreen) {
        // 已激活时直接忽略：点击聊天消息时 vanilla 会 setScreen(ChatScreen) 想重设主屏幕，
        // 重复 activate 会再次 init() 重建输入框（丢输入）并重复安装输入回调（回调链自指/断链）
        if (overlay != null) return;
        host = screen;
        overlay = chatScreen;
        inputFocused = true;
        overlay.init(screen.width, screen.height);

        // 26.3 走 SDL：不向 MC 申请文本输入焦点就不会有 TEXT_INPUT 事件，聊天栏打不进字
        //? if >=26.3 {
        /*Minecraft.getInstance().onTextInputFocusChange(chatScreen, true);
        *///?}

        //? if <26.3 {
        long window = Minecraft.getInstance().getWindow().handle();
        previousCharCallback = GLFW.glfwSetCharCallback(window, (w, codepoint) -> {
            if (inputFocused) {
                overlay.charTyped(new CharacterEvent(codepoint));
            } else if (previousCharCallback != null) {
                previousCharCallback.invoke(w, codepoint);
            }
        });
        previousScrollCallback = GLFW.glfwSetScrollCallback(window, (w, xOffset, yOffset) -> {
            if (overlay != null) {
                // 26.1 的 MouseHandler.xpos/ypos 是物理像素，ChatScreen.mouseScrolled 期望 GUI 缩放坐标
                double scale = Minecraft.getInstance().getWindow().getGuiScale();
                double mx = Minecraft.getInstance().mouseHandler.xpos() / scale;
                double my = Minecraft.getInstance().mouseHandler.ypos() / scale;
                overlay.mouseScrolled(mx, my, xOffset, yOffset);
            } else if (previousScrollCallback != null) {
                previousScrollCallback.invoke(w, xOffset, yOffset);
            }
        });
        // ALT+左键 REI / RRV 物品：GLFW 层拦截，mods 参数直接给到，无需查询
        previousMouseButtonCallback = GLFW.glfwSetMouseButtonCallback(window, (w, button, action, mods) -> {
            if (action == InputConstants.PRESS && button == InputConstants.MOUSE_BUTTON_LEFT
                    && (mods & InputConstants.MOD_ALT) != 0) {
                ItemStack hovered = ReiHelper.getHoveredEntryStack();
                if (hovered == null) hovered = RrvHelper.getHoveredEntryStack();
                if (hovered != null) {
                    insertShareText(hovered);
                    return;
                }
            }
            if (previousMouseButtonCallback != null) {
                previousMouseButtonCallback.invoke(w, button, action, mods);
            }
        });
        //?}
    }

    public static void deactivate() {
        if (overlay != null) {
            //? if >=26.3 {
            /*Minecraft.getInstance().onTextInputFocusChange(overlay, false);
            *///?}
            //? if <26.3 {
            long window = Minecraft.getInstance().getWindow().handle();
            var cb = GLFW.glfwSetCharCallback(window, previousCharCallback);
            var scb = GLFW.glfwSetScrollCallback(window, previousScrollCallback);
            var mcb = GLFW.glfwSetMouseButtonCallback(window, previousMouseButtonCallback);
            if (cb != null) cb.free();
            if (scb != null) scb.free();
            if (mcb != null) mcb.free();
            previousCharCallback = null;
            previousScrollCallback = null;
            previousMouseButtonCallback = null;
            //?}

            overlay.removed();
            overlay = null;
            host = null;
            inputFocused = false;
        }
    }

    //? if >=26.3 {
    /*// SDL 事件入口（由 WindowSdlEventMixin 在 Window.handleEvent 头部调用）。
    // 返回 true 表示事件已被聊天层消费，mixin 会取消原版处理，
    // 等价于 26.2 下「回调链里不再调用上一个回调」的行为。
    public static boolean onSdlEvent(org.lwjgl.sdl.SDL_Event event) {
        if (overlay == null) return false;
        int type = event.type();
        if (type == org.lwjgl.sdl.SDLEvents.SDL_EVENT_TEXT_INPUT) {
            if (!inputFocused) return false;
            String text = event.text().textString();
            for (int i = 0; i < text.length(); ) {
                int codepoint = text.codePointAt(i);
                overlay.charTyped(new CharacterEvent(codepoint));
                i += Character.charCount(codepoint);
            }
            return true;
        }
        if (type == org.lwjgl.sdl.SDLEvents.SDL_EVENT_MOUSE_WHEEL) {
            var wheel = event.wheel();
            double scale = Minecraft.getInstance().getWindow().getGuiScale();
            double mx = Minecraft.getInstance().mouseHandler.xpos() / scale;
            double my = Minecraft.getInstance().mouseHandler.ypos() / scale;
            overlay.mouseScrolled(mx, my, wheel.x(), wheel.y());
            return true;
        }
        if (type == org.lwjgl.sdl.SDLEvents.SDL_EVENT_MOUSE_BUTTON_DOWN) {
            var button = event.button();
            boolean alt = InputConstants.isKeyDown(InputConstants.KEY_LALT)
                    || InputConstants.isKeyDown(InputConstants.KEY_RALT);
            if (button.button() == InputConstants.MOUSE_BUTTON_LEFT && alt) {
                ItemStack hovered = ReiHelper.getHoveredEntryStack();
                if (hovered == null) hovered = RrvHelper.getHoveredEntryStack();
                if (hovered != null) {
                    insertShareText(hovered);
                    return true;
                }
            }
        }
        return false;
    }
    *///?}
}
