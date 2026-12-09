/*!stonecutter-disabled
package top.babyzombie.addons.mixin.entity;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/^*
 * 26.3 专用：取出 {@code LivingEntity} 私有的挥手状态。
 ^/
@Mixin(LivingEntity.class)
public interface LivingEntitySwingAccessor {

    @Accessor("swingState")
    LivingEntity.SwingState bza$getSwingState();
}
*/