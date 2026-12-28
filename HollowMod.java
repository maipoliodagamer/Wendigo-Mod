package dev.hollow;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;

public class HollowMod implements ModInitializer {
    public static EntityType<Wendigo> WENDIGO;
    public static final SimpleParticleType HOOFPRINT = FabricParticleTypes.simple(true);

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("hollowwendigo", path);
    }

    @Override
    public void onInitialize() {
        Config.load();
        WENDIGO = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("wendigo"),
                EntityType.Builder.of(Wendigo::new, MobCategory.MONSTER)
                        .sized(0.9f, 2.9f).clientTrackingRange(10).build("wendigo"));
        FabricDefaultAttributeRegistry.register(WENDIGO, Wendigo.attributes());

        Item egg = Registry.register(BuiltInRegistries.ITEM, id("wendigo_spawn_egg"),
                new SpawnEggItem(WENDIGO, 0x2b211c, 0xd8cfb8, new Item.Properties()));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(e -> e.accept(egg));

        Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("hoofprint"), HOOFPRINT);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Spawner.reset());
        ServerTickEvents.END_WORLD_TICK.register(Spawner::tick);
    }
}
