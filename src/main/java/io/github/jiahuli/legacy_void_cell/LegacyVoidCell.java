package io.github.jiahuli.legacy_void_cell;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * 旧版虚空元件（Void Cell）
 *
 * <p>把 ExtendedAE 的 ME 虚空元件（ME Void Cell）FE → 奇点进度换算倍率回调到削弱前的水平。</p>
 *
 * <p>ExtendedAE 从 {@code 1.21-2.2.43} 起，把 {@code VoidCellInventory#insert} 中的除数
 * 从 {@code AEKey#getAmountPerUnit()} 换成了 {@code AEKey#getAmountPerOperation()}，
 * 导致 AppFlux 的 FE 键换算倍率被放大 16384 倍（1 FE 只有 1/16384 点进度）。</p>
 *
 * <p>本 mod 不新增任何物品、方块或配置，只通过 Mixin 把该方法在
 * {@code VoidCellInventory#insert} 中的两处调用重定向回 {@code getAmountPerUnit()}，
 * 从而逐字还原削弱前的行为。</p>
 *
 * <p>补丁实现见 {@link io.github.jiahuli.legacy_void_cell.mixin.VoidCellInventoryMixin}。</p>
 */
@Mod(LegacyVoidCell.MODID)
public class LegacyVoidCell {

    /** 必须与 gradle.properties 中的 mod_id 及 neoforge.mods.toml 中的 modId 保持一致。 */
    public static final String MODID = "legacy_void_cell";

    public static final Logger LOGGER = LogUtils.getLogger();

    public LegacyVoidCell() {
        LOGGER.info("[Legacy Void Cell] 旧版虚空元件已加载：虚空元件 FE 换算回退为 1 FE = 1 点进度（256,000 FE / 奇点）");
    }
}
