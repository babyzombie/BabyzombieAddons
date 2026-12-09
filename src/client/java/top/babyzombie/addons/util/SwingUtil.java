package top.babyzombie.addons.util;

import net.minecraft.world.entity.LivingEntity;

/**
 * 挥手动画的跨版本封装。
 * <p>26.2 的 {@code swinging}/{@code swingTime}/{@code attackAnim} 是公开字段，直接写；
 * 26.3 把状态收进了私有的 {@code LivingEntity$SwingState}，通过
 * {@code LivingEntitySwingAccessor}/{@code SwingStateAccessor} 两个 @Accessor 清零。</p>
 */
public final class SwingUtil {
    private SwingUtil() {}

    /** 立刻把挥手动画清零（仅用于本地玩家）。 */
    public static void suppressSwing(LivingEntity entity) {
        //? if >=26.3 {
        /*Object state = ((top.babyzombie.addons.mixin.entity.LivingEntitySwingAccessor) entity).bza$getSwingState();
        if (state != null) {
            var accessor = (top.babyzombie.addons.mixin.entity.SwingStateAccessor) state;
            accessor.bza$setCurrentSwing(null);
            accessor.bza$setTicks(0);
            accessor.bza$setAnimation(0f);
            accessor.bza$setOldAnimation(0f);
        }
        *///?} else {
        entity.swingTime = 0;
        entity.swinging = false;
        entity.attackAnim = 0f;
        entity.oAttackAnim = 0f;
        //?}
    }

    /** 实体当前是否在挥手。 */
    public static boolean isSwinging(LivingEntity entity) {
        //? if >=26.3 {
        /*return entity.isSwinging();
        *///?} else {
        return entity.swinging;
        //?}
    }
}
