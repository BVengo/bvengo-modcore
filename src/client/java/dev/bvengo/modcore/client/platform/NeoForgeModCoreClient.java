package dev.bvengo.modcore.client.platform;

//? if neoforge {
/*import dev.bvengo.modcore.ModCore;
import dev.bvengo.modcore.client.config.ModCoreConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ModCore.MOD_ID, dist = Dist.CLIENT)
public final class NeoForgeModCoreClient {
    public NeoForgeModCoreClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (modContainer, parent) -> new ModCoreConfigScreen(parent));
    }
}
*///?}
