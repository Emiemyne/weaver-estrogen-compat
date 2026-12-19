package xox.compat.weaverestrogen;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(WeaverEstrogenCompat.MOD_ID)
public class WeaverEstrogenCompat {
    public static final String MOD_ID = "weaverestrogencompat";

    public WeaverEstrogenCompat(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, CompatConfig.SPEC);
    }
}
