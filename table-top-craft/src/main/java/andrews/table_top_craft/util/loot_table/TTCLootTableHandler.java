package andrews.table_top_craft.util.loot_table;

import andrews.table_top_craft.util.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

import java.util.Map;

/** NeoForge port: LootTable#addPool replaces the 1.20.1 pools mixin, and loot tables are keyed by ResourceKey. */
@EventBusSubscriber(modid = Reference.MODID)
public class TTCLootTableHandler
{
    private static final Map<ResourceLocation, String> INJECTIONS = Map.of(
            BuiltInLootTables.JUNGLE_TEMPLE.location(), "injections/chess_piece_jungle_temple",
            BuiltInLootTables.DESERT_PYRAMID.location(), "injections/chess_piece_desert_pyramid",
            BuiltInLootTables.ABANDONED_MINESHAFT.location(), "injections/chess_piece_abandoned_mineshaft",
            BuiltInLootTables.SIMPLE_DUNGEON.location(), "injections/chess_piece_simple_dungeon",
            BuiltInLootTables.NETHER_BRIDGE.location(), "injections/chess_piece_nether_bridge"
    );

    @SubscribeEvent
    public static void onInjectLoot(LootTableLoadEvent event)
    {
        String injection = INJECTIONS.get(event.getName());
        if(injection == null)
            return;
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(Reference.MODID, injection));
        event.getTable().addPool(LootPool.lootPool().name(Reference.MODID + ":" + injection).add(NestedLootTable.lootTableReference(key)).build());
    }
}
