package io.github.jiahuli.legacy_void_cell.mixin;

import appeng.api.stacks.AEKey;
import com.glodblock.github.extendedae.common.inventory.VoidCellInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 把 {@code VoidCellInventory#insert} 内的 {@code AEKey#getAmountPerOperation()} 调用
 * 重定向为 {@code AEKey#getAmountPerUnit()}，还原 ExtendedAE 1.21-2.2.42 的换算倍率。
 *
 * <p>目标方法签名注意：{@code getAmountPerOperation()} 返回 <b>int</b>，描述符是 {@code ()I}，
 * 不是 {@code ()J}。写错描述符会导致注入点匹配失败、游戏启动崩溃。</p>
 *
 * <p>{@code insert} 里存在 <b>两处</b> 调用，且语义不同，因此必须分别处理：</p>
 * <pre>
 * // A：单次插入上限   2147483647L * key.getAmountPerOperation()
 * // B：进度累加除数   voidEnergy += (double) safeAmount / (double) key.getAmountPerOperation()
 * </pre>
 * <p>只改 B 会导致倍率回退但上限仍按 16384 倍放大，两者不自洽，所以两处都改。
 * 用 ordinal 显式指定，避免依赖 Mixin 对多匹配点的默认行为。</p>
 */
@Mixin(VoidCellInventory.class)
public class VoidCellInventoryMixin {

    /** 调用点 A：safeAmount 的上限计算。 */
    @Redirect(
            method = "insert",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/api/stacks/AEKey;getAmountPerOperation()I",
                    ordinal = 0
            )
    )
    private int voidCell$perUnitForCap(AEKey key) {
        return key.getAmountPerUnit();
    }

    /** 调用点 B：voidEnergy 的除数。 */
    @Redirect(
            method = "insert",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/api/stacks/AEKey;getAmountPerOperation()I",
                    ordinal = 1
            )
    )
    private int voidCell$perUnitForEnergy(AEKey key) {
        return key.getAmountPerUnit();
    }
}
