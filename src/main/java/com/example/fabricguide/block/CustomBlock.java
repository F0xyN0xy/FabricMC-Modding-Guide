package com.example.fabricguide.block;

// ============================================================
//  CustomBlock.java — A simple decorative block
//
//  BEGINNER EXPLANATION — What is a Block class?
//
//  In Minecraft, every block type is represented by a singleton
//  Block object that defines shared behaviour (hardness, sounds,
//  drops, etc.). When blocks are *placed in the world* they become
//  BlockState objects, which store per-location data (facing,
//  waterlogged, powered…). The Block class is the blueprint;
//  BlockState instances are the individual bricks.
//
//  Our CustomBlock *extends* Block, meaning it inherits all of
//  vanilla's default behaviour and we only override what we need
//  to change. This is Java *inheritance* in action.
// ============================================================

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

/**
 * A simple decorative block that prints a message when right-clicked.
 *
 * <p>This demonstrates:
 * <ul>
 *   <li>Extending {@link Block} and configuring its properties via {@link BlockBehaviour.Properties}
 *   <li>Overriding {@link #useWithoutItem} to respond to player interaction
 *   <li>Accessing the {@link Level} (world) and {@link Player} from a block callback
 * </ul>
 *
 * <p>To add more complex behaviour (crops, redstone, multiblock structures) you
 * would continue adding more overrides or composing with additional block state
 * properties — see the Fabric Wiki for examples.
 */
public class CustomBlock extends Block {

    // ── Constructor ──────────────────────────────────────────────────────────
    //
    // Every Block subclass must call super(properties) with a Properties object
    // that configures physical characteristics. Properties is a fluent builder —
    // each method returns the same object so you can chain calls.
    public CustomBlock() {
        super(
            BlockBehaviour.Properties.of()
                // MapColor affects the colour of the block on maps
                .mapColor(MapColor.STONE)
                // destroyTime: how many seconds to break with no tool (0 = instant, obsidian = 50)
                .destroyTime(1.5f)
                // explosionResistance: how much blast damage the block absorbs
                .explosionResistance(6.0f)
                // Sound played when walking on, placing, or breaking the block
                .sound(SoundType.STONE)
                // requiresCorrectToolForDrops: only drops when broken with the right tool
                // (pickaxe for stone-type blocks). Remove this line for creative-mode-only blocks.
                .requiresCorrectToolForDrops()
        );
    }

    // ── Interaction override ─────────────────────────────────────────────────
    //
    // useWithoutItem is called when a player right-clicks the block *without*
    // holding a usable item. Return InteractionResult.SUCCESS to consume the
    // interaction; return PASS to let it fall through to other handlers.
    //
    // Parameters:
    //   state  — the BlockState at the clicked position (useful for stateful blocks)
    //   level  — the Level (world) this block lives in
    //   pos    — the exact block position (x, y, z)
    //   player — the Player who clicked
    //   hit    — where on the block face the click landed
    @Override
    public InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit) {

        // level.isClientSide is TRUE on the rendering thread (client) and FALSE
        // on the game-logic thread (server). Most gameplay logic should run on
        // the SERVER side to avoid duplication and cheating.
        if (!level.isClientSide()) {
            // Send a chat message to the player
            // In 1.21+ use Component.literal() for plain text messages
            player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal(
                    "✨ You clicked the Custom Block at " +
                    pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "!"
                )
            );
        }

        // Returning SUCCESS means:
        //   - The interaction is "consumed" (no further handlers run)
        //   - The player's arm swings
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
