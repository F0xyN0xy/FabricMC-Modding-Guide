package com.example.fabricguide.block;

// ============================================================
//  ModBlocks.java — Block registry helper
//
//  BEGINNER EXPLANATION — The Minecraft Registry System
//
//  Minecraft uses a central registry to keep track of every
//  type of block, item, entity, sound, etc. Before your content
//  can appear in-game it must be *registered* — think of it as
//  adding a row to a global lookup table that maps a ResourceLocation
//  (namespace:path, e.g. "fabricguide:custom_block") to your object.
//
//  We do all registration in a dedicated helper class so the main
//  entrypoint (ExampleMod.java) stays clean.
// ============================================================

import com.example.fabricguide.ExampleMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Registers all blocks added by this mod.
 *
 * <h2>Pattern explained</h2>
 * <ol>
 *   <li>Declare a {@code public static final Block} field for each block.
 *   <li>In {@link #registerBlocks()}, call {@link #registerBlock} which:
 *       <ul>
 *         <li>Registers the {@link Block} in Minecraft's block registry.
 *         <li>Creates and registers a {@link BlockItem} so the block has an
 *             inventory item form (the thing you see in your hotbar).
 *       </ul>
 *   <li>Call {@link #registerBlocks()} from {@link ExampleMod#onInitialize()}.
 * </ol>
 */
public class ModBlocks {

    // ── Block declarations ───────────────────────────────────────────────────
    //
    // Each field is declared BEFORE registerBlocks() is called so that other
    // classes can reference them (e.g. ModItems.CUSTOM_BLOCK_ITEM could wrap one).
    //
    // "public static final" means:
    //   public — accessible from any class
    //   static — belongs to the class, not to an instance; there's only ONE
    //   final  — cannot be reassigned after initialisation
    public static final Block CUSTOM_BLOCK = new CustomBlock();

    // ── Registration ────────────────────────────────────────────────────────

    /**
     * Registers every block in this class. Must be called from the mod initialiser.
     */
    public static void registerBlocks() {
        ExampleMod.LOGGER.info("Registering blocks for " + ExampleMod.MOD_ID);

        // Register our custom block and its corresponding item
        registerBlock("custom_block", CUSTOM_BLOCK);
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    /**
     * Registers a {@link Block} and its {@link BlockItem} in the game's registries,
     * then adds the BlockItem to the Building Blocks creative tab.
     *
     * @param name  the registry path (e.g. {@code "custom_block"})
     * @param block the Block instance to register
     */
    private static void registerBlock(String name, Block block) {
        // Step 1 — Register the Block itself.
        //
        // ResourceLocation is the unique "namespace:path" identifier.
        // MOD_ID + ":" + name → "fabricguide:custom_block"
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ExampleMod.MOD_ID, name);
        Registry.register(BuiltInRegistries.BLOCK, id, block);

        // Step 2 — Create and register a BlockItem.
        //
        // A BlockItem is an Item that, when used, places the associated block.
        // Without this step the block cannot appear in inventories or be crafted.
        Item.Properties itemProps = new Item.Properties();
        BlockItem blockItem = new BlockItem(block, itemProps);
        Registry.register(BuiltInRegistries.ITEM, id, blockItem);

        // Step 3 — Add to the Building Blocks creative tab.
        //
        // ItemGroupEvents.modifyEntriesEvent fires when the creative tab is built,
        // giving us a chance to inject our item. This keeps tab modification
        // decoupled from item/block registration.
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
                .register(entries -> entries.accept(blockItem));
    }
}
