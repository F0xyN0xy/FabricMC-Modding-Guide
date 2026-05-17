package com.example.fabricguide.datagen;

// ============================================================
//  ModDataGenerator.java — Automated resource/data generation
//
//  BEGINNER EXPLANATION — What is Data Generation?
//
//  Instead of writing JSON files by hand for every recipe,
//  block model, loot table, and advancement, Fabric (via the
//  Minecraft Data Generator framework) lets you write Java code
//  that *produces* those JSON files automatically.
//
//  Benefits:
//   • Typos in JSON → compile-time errors instead of runtime crashes
//   • Changing a block's name → one rename refactor updates everything
//   • Generating hundreds of similar recipes becomes a loop
//
//  How to run data generation:
//   ./gradlew runDatagen
//   Output lands in src/main/generated/ — commit that folder!
//
//  The build.gradle configures the 'datagen' run with the
//  -Dfabric-api.datagen JVM flag that activates this entrypoint.
// ============================================================

import com.example.fabricguide.block.ModBlocks;
import com.example.fabricguide.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

/**
 * Root data generation entrypoint.
 *
 * <p>Each inner class is a *provider* — a generator that handles one category
 * of files (models, recipes, loot tables, language, etc.). Add new providers
 * by calling {@code pack.addProvider()} inside {@link #onInitializeDataGenerator}.
 *
 * <p>Registered in {@code fabric.mod.json} under {@code "fabric-datagen"}.
 */
public class ModDataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        // Create a "pack" — a container that holds all our providers
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

        // Register each provider category
        pack.addProvider(ModModelProvider::new);
        pack.addProvider(ModRecipeProvider::new);
        pack.addProvider(ModLootTableProvider::new);
        pack.addProvider(ModLanguageProvider::new);
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PROVIDER 1 — Block & Item Models
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Generates block state JSON, block model JSON, and item model JSON.
     *
     * <p>For simple cube blocks, {@code BlockModelGenerators.createTrivialCube()}
     * generates the full model chain from a single texture path.
     */
    private static class ModModelProvider extends FabricModelProvider {

        public ModModelProvider(FabricDataOutput output) {
            super(output);
        }

        @Override
        public void generateBlockStateModels(BlockModelGenerators generators) {
            // createTrivialCube produces:
            //   - blockstates/custom_block.json  (all rotations point to one model)
            //   - models/block/custom_block.json (cube_all with one texture)
            generators.createTrivialCube(ModBlocks.CUSTOM_BLOCK);
        }

        @Override
        public void generateItemModels(ItemModelGenerators generators) {
            // generateFlatItem produces:
            //   - models/item/custom_wand.json (a flat sprite in the player's hand)
            generators.generateFlatItem(
                    ModItems.CUSTOM_WAND,
                    net.minecraft.data.models.model.ModelTemplates.FLAT_ITEM
            );
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PROVIDER 2 — Crafting Recipes
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Generates crafting recipes.
     *
     * <p>Fabric's RecipeProvider wraps Minecraft's data generator so you work
     * with the same {@link ShapedRecipeBuilder} / {@link net.minecraft.data.recipes.ShapelessRecipeBuilder}
     * APIs used by Mojang internally.
     */
    private static class ModRecipeProvider extends FabricRecipeProvider {

        public ModRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        public void buildRecipes(RecipeOutput exporter) {
            // ── Custom Block recipe ──────────────────────────────────────────
            // Shape:
            //   S S S
            //   S   S   (S = Stone)
            //   S S S
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CUSTOM_BLOCK)
                    .pattern("SSS")
                    .pattern("S S")
                    .pattern("SSS")
                    .define('S', Items.STONE)
                    // unlockedBy: required for recipe book advancement
                    .unlockedBy("has_stone", has(Items.STONE))
                    .save(exporter);

            // ── Custom Wand recipe ───────────────────────────────────────────
            // Shape:
            //     D     (D = Diamond)
            //   G       (G = Gold ingot)
            // S         (S = Stick)
            ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.CUSTOM_WAND)
                    .pattern("  D")
                    .pattern(" G ")
                    .pattern("S  ")
                    .define('D', Items.DIAMOND)
                    .define('G', Items.GOLD_INGOT)
                    .define('S', Items.STICK)
                    .unlockedBy("has_diamond", has(Items.DIAMOND))
                    .save(exporter);
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PROVIDER 3 — Loot Tables
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Generates block loot tables (what drops when the block is broken).
     */
    private static class ModLootTableProvider extends FabricBlockLootTableProvider {

        public ModLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(dataOutput, registriesFuture);
        }

        @Override
        public void generate() {
            // dropSelf: the block drops itself (like stone with Silk Touch, but always)
            // For ore-style drops use: this.createOreDrop(block, item)
            dropSelf(ModBlocks.CUSTOM_BLOCK);
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PROVIDER 4 — Language / Translations
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Generates {@code en_us.json} with human-readable names for all mod content.
     */
    private static class ModLanguageProvider extends FabricLanguageProvider {

        // In Fabric API 0.97+, FabricLanguageProvider requires the registries
        // CompletableFuture as a second parameter (matching the other providers).
        // The language code ("en_us") is now the third parameter.
        public ModLanguageProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(dataOutput, "en_us", registriesFuture);
        }

        @Override
        public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder builder) {
            // Translation keys follow Minecraft conventions:
            //   block.<modid>.<registry_name>
            //   item.<modid>.<registry_name>
            builder.add(ModBlocks.CUSTOM_BLOCK, "Custom Block");
            builder.add(ModItems.CUSTOM_WAND, "Custom Wand");

            // You can also add arbitrary translation keys for chat messages,
            // GUI labels, etc.:
            builder.add("itemGroup.fabricguide.main", "Fabric Guide Examples");
        }
    }
}