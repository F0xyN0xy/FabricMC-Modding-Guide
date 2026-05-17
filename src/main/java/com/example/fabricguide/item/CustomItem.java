package com.example.fabricguide.item;

// ============================================================
//  CustomItem.java — A simple custom item
//
//  BEGINNER EXPLANATION — Items vs Blocks
//
//  In Minecraft:
//    • An Item  = the thing you hold/carry in your inventory.
//    • A Block  = the thing placed in the world.
//  They are separate objects. When you pick up a placed block
//  it converts to a BlockItem (a special Item subclass).
//
//  Our CustomItem extends net.minecraft.world.item.Item and
//  overrides use() to run code when the player right-clicks
//  while holding it.
// ============================================================

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.chat.Component;

/**
 * A simple custom item that sends an encouraging message when right-clicked.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Configuring an item via {@link Item.Properties}
 *   <li>Overriding {@link #use} for right-click-in-air behaviour
 *   <li>Overriding {@link #useOn} for right-click-on-block behaviour
 *   <li>Returning the correct {@link InteractionResultHolder}
 * </ul>
 */
public class CustomItem extends Item {

    // ── Constructor ──────────────────────────────────────────────────────────
    //
    // Item.Properties is a builder, just like BlockBehaviour.Properties.
    // Common properties:
    //   .stacksTo(N)        — max stack size (default 64)
    //   .durability(N)      — makes it a tool with N uses before breaking
    //   .fireResistant()    — immune to fire/lava (like Netherite)
    //   .rarity(Rarity.X)   — affects the name colour in tooltips
    //   .food(FoodProperties)— makes it edible
    public CustomItem(Properties properties) {
        super(properties);
    }

    // ── use — right-click in air ─────────────────────────────────────────────
    //
    // Called when the player right-clicks while NOT pointing at a block.
    // Parameters:
    //   level — the game world
    //   player — the player who activated the item
    //   hand  — MAIN_HAND or OFF_HAND
    //
    // Returns an InteractionResultHolder<ItemStack>:
    //   success(stack) — consumed; show swing animation
    //   fail(stack)    — blocked; no swing
    //   pass(stack)    — not handled; try other handlers
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);

        // Run gameplay logic only on the server side (not the rendering client)
        if (!level.isClientSide()) {
            player.sendSystemMessage(
                Component.literal("🪄 Custom Item activated! You've got this, modder!")
            );

            // Add a small cooldown so the item can't be spammed
            // The cooldown is stored per-item-class, shared across all instances
            player.getCooldowns().addCooldown(this, 20); // 20 ticks = 1 second
        }

        return InteractionResultHolder.sidedSuccess(heldStack, level.isClientSide());
    }

    // ── useOn — right-click on a block ───────────────────────────────────────
    //
    // Called before use() when the player is pointing at a block.
    // Return InteractionResult.PASS to fall through to use().
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();

        if (!level.isClientSide() && player != null) {
            player.sendSystemMessage(
                Component.literal(
                    "📦 Used on block at " + context.getClickedPos()
                )
            );
        }

        // Return PASS so the "use in air" handler also triggers.
        // Switch to SUCCESS if you only want the block-click to fire.
        return InteractionResult.PASS;
    }
}
