package com.example.fabricguide;

// ============================================================
//  ExampleMod.java — Main mod entrypoint
//
//  BEGINNER EXPLANATION:
//  Every Fabric mod needs at least one "entrypoint" — a class
//  that Fabric calls when Minecraft starts. Think of it as the
//  front door to your mod.
//
//  The class must implement ModInitializer, which is an
//  *interface* (a contract that says "you will have an
//  onInitialize() method"). Fabric calls that method on every
//  registered entrypoint at startup.
// ============================================================

import com.example.fabricguide.block.ModBlocks;
import com.example.fabricguide.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The main entrypoint of the Fabric Modding Guide mod.
 *
 * <p>Fabric reads {@code fabric.mod.json} to find this class and calls
 * {@link #onInitialize()} once, on the *logical server* thread, for both
 * integrated (single-player) and dedicated server environments.
 *
 * <p>For client-only code (rendering, HUD overlays, keybindings) use a
 * separate {@code ClientModInitializer} entrypoint instead.
 */
public class ExampleMod implements ModInitializer {

    // ── Mod ID ──────────────────────────────────────────────────────────────
    //
    // The MOD_ID constant must match the "id" field in fabric.mod.json.
    // We keep it here as a public constant so every other class can reference
    // it with ExampleMod.MOD_ID instead of duplicating the string literal.
    // Duplicating strings is a common source of bugs!
    public static final String MOD_ID = "fabricguide";

    // ── Logger ───────────────────────────────────────────────────────────────
    //
    // SLF4J (Simple Logging Facade for Java) is the logging standard used by
    // Minecraft. Calling LOGGER.info("...") writes a timestamped line to the
    // game log. Use LOGGER.warn() for warnings and LOGGER.error() for errors.
    //
    // Pass MOD_ID as the logger name so log lines are tagged with your mod id,
    // making them easy to grep: e.g. "[fabricguide] Mod initialised!"
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // ── onInitialize ────────────────────────────────────────────────────────
    //
    // This method is called ONCE at startup (before the title screen appears).
    // Registration of items, blocks, sounds, etc. must happen here — or in
    // helper methods called from here — so they exist before any world loads.
    @Override
    public void onInitialize() {
        // Log a message so we know the mod loaded successfully.
        // You will see this in the console / latest.log file.
        LOGGER.info("Fabric Modding Guide mod is initialising...");

        // ── Register mod content ─────────────────────────────────────────────
        //
        // Order matters here: blocks depend on nothing, but items may reference
        // blocks (e.g. a BlockItem), so register blocks first.
        ModBlocks.registerBlocks();
        ModItems.registerItems();

        LOGGER.info("Fabric Modding Guide mod successfully initialised! Happy modding 🎉");
    }
}
