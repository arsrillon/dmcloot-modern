package marblock.dmcloot.Registry;

import net.minecraft.world.entity.ai.attributes.Attribute;
import marblock.dmcloot.DMCLoot;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class AttributeRegistry {

	public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, DMCLoot.MODID);

	public static void init(IEventBus modEventBus) {
		ATTRIBUTES.register(modEventBus);
	}
}
