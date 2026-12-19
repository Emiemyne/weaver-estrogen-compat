package xox.compat.weaverestrogen;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CompatConfig {
    public enum CosplayChestMode {
        /** Only Estrogen's chest armor of the real chestplate is hidden; the bare chest is still drawn. */
        ARMOR_BOOBS_HIDDEN,
        /** No chest at all is drawn while a cosplay replaces the chest slot. */
        ALL_HIDDEN
    }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<CosplayChestMode> COSPLAY_CHEST_MODE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        COSPLAY_CHEST_MODE = builder
                .comment("What to do with Estrogen's chest while a Weavers Paradise cosplay replaces the chest armor.",
                        "ARMOR_BOOBS_HIDDEN: the real chestplate's armor chest is not drawn, the bare chest still is.",
                        "ALL_HIDDEN: no chest is drawn at all.")
                .defineEnum("cosplayChestMode", CosplayChestMode.ARMOR_BOOBS_HIDDEN);
        SPEC = builder.build();
    }

    private CompatConfig() {
    }
}
