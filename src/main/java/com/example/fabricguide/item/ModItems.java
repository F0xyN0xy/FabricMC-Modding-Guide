package com.example.fabricguide.item;

// ============================================================
//  ModItems.java — Item registry helper
//
//  BEGINNER EXPLANATION — Why a separate registry class?
//
//  You could register items directly in ExampleMod.onInitialize(),
//  but as your mod grows that method becomes unmanageable.
//  Keeping registrations in dedicated classes (ModItems, ModBlocks,
//  ModSounds, …) keeps code organised and testable.
//
//  Java concepts demonstrated here:
//    • static fields         — shared across the whole program
//    • static methods        — called on the class, not an instance
//    • generic types         — Registry<T>, Item.Properties
//    • method chaining       — new Item.Properties().stacksTo(1).fireResistant()
// ============================================================

import com.example.fabricguide.ExampleMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

/**
 * Registers all standalone items (non-block items) added by this mod.
 *
 * <h2>How to add a new item</h2>
 * <ol>
 *   <li>Declare a new {@code public static final Item} field.
 *   <li>Register it inside {@link #registerItems()} using {@link #registerItem}.
 *   <li>Add a texture at {@code assets/fabricguide/textures/item/<name>.png}.
 *   <li>Add a model at {@code assets/fabricguide/models/item/<name>.json}.
 *   <li>Add a translation in {@code assets/fabricguide/lang/en_us.json}.
 * </ol>
 */
public class ModItems {

    // ── Item declarations ────────────────────────────────────────────────────
    //
    // CUSTOM_WAND is a non-stackable, fire-resistant item with 1 use animation.
    // We pass Item.Properties() into the CustomItem constructor, which forwards
    // them to Item's constructor via super(properties).
    public static final Item CUSTOM_WAND = new CustomItem(
        new Item.Properties()
            .stacksTo(1)          // only one per stack — like a tool or a bow
            .fireResistant()      // the item itself won't burn in lava / fire
    );

    // ── Registration ────────────────────────────────────────────────────────

    /**
     * Registers all items in this class. Called from {@link ExampleMod#onInitialize()}.
     */
    public static void registerItems() {
        ExampleMod.LOGGER.info("Registering items for " + ExampleMod.MOD_ID);

        registerItem("custom_wand", CUSTOM_WAND, CreativeModeTabs.TOOLS_AND_UTILITIES);
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    /**
     * Registers an {@link Item} and adds it to a creative tab.
     *
     * @param name      registry path, e.g. {@code "custom_wand"}
     * @param item      the Item instance to register
     * @param tabKey    the creative tab to add the item to
     */
    private static void registerItem(
            String name,
            Item item,
            net.minecraft.world.item.CreativeModeTab.TabVisibility visibility,
            net.minecraft.resources.ResourceKey<net.minecraft.world.item.CreativeModeTab> tabKey) {

        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ExampleMod.MOD_ID, name);
        Registry.register(BuiltInRegistries.ITEM, id, item);

        ItemGroupEvents.modifyEntriesEvent(tabKey)
                .register(entries -> entries.accept(item));
    }

    // Convenience overload: adds to a tab with default visibility
    private static void registerItem(
            String name,
            Item item,
            net.minecraft.resources.ResourceKey<net.minecraft.world.item.CreativeModeTab> tabKey) {

        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ExampleMod.MOD_ID, name);
        Registry.register(BuiltInRegistries.ITEM, id, item);

        ItemGroupEvents.modifyEntriesEvent(tabKey)
                .register(entries -> entries.accept(item));
    }
}
