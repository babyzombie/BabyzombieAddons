/*!stonecutter-disabled
package top.babyzombie.addons.mixin.render;

import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.babyzombie.addons.config.ModConfigManager;

/^*
 * 26.3 的换手：{@code FirstPersonHandsAndItemsRenderState} 里的是 final 的
 * {@code ItemStackRenderState}，不能像 26.2 那样在渲染时对调。
 * 这里改在提取阶段、两个手持物品刚写入 state 之后交换 item，
 * 后面 {@code ItemModelResolver.updateForTopItem} 就会按交换后的物品生成模型。
 ^/
@Mixin(FirstPersonHandsAndItems.class)
public class FirstPersonHandsSwapMixin {

    @Inject(method = "extractRenderState", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;offHandItem"
                    + ":Lnet/minecraft/world/item/ItemStack;",
            opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void bza$swapHandItems(LocalPlayer player, float partialTick,
                                   FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        if (!ModConfigManager.get().general.handRender.swapHands) return;
        ItemStack main = state.mainHandItem;
        state.mainHandItem = state.offHandItem;
        state.offHandItem = main;
    }
}
*/