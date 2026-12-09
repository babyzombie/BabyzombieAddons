/*!stonecutter-disabled
package top.babyzombie.addons.mixin.entity;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/^*
 * 26.3 专用：直接清空 {@code LivingEntity$SwingState} 的字段，
 * 等价于 26.2 里把 {@code swinging}/{@code swingTime}/{@code attackAnim} 写回 0。
 ^/
@Mixin(targets = "net.minecraft.world.entity.LivingEntity$SwingState")
public interface SwingStateAccessor {

    @Accessor("currentSwing")
    void bza$setCurrentSwing(LivingEntity.SwingDescription swing);

    @Accessor("ticks")
    void bza$setTicks(int ticks);

    @Accessor("animation")
    void bza$setAnimation(float animation);

    @Accessor("oldAnimation")
    void bza$setOldAnimation(float oldAnimation);
}
*/