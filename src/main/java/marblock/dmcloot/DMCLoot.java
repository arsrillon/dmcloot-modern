package marblock.dmcloot;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import marblock.dmcloot.Configuration.ClientConfiguration;
import marblock.dmcloot.Configuration.CommonConfiguration;
import marblock.dmcloot.Registry.AttributeRegistry;
import marblock.dmcloot.Registry.ItemRegistry;
import marblock.dmcloot.Util.ItemModifierAutoRandomizer;

import java.util.Random;

@Mod(DMCLoot.MODID)
public class DMCLoot {

    public static final String MODID = "dmcloot";
    public static final Logger LOGGER = LogManager.getLogger();
    public static final Random randomInstance = new Random();
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DMCLoot.MODID);
    public static final RegistryObject<CreativeModeTab> CREATIVE_TAB = CREATIVE_TABS.register(DMCLoot.MODID, () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + DMCLoot.MODID))
            .icon(() -> new ItemStack(ItemRegistry.ESSENCE_MYTHIC.get()))
            .displayItems((parameters, output) -> ItemRegistry.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
            .build());

    public DMCLoot() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ItemRegistry.init(modEventBus);
        Events.init();
        AttributeRegistry.init(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        ItemModifierAutoRandomizer.init();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CommonConfiguration.COMMONCONFIG);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfiguration.CLIENTCONFIG);
    }
}
