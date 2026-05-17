package com.example.fabricguide.mixin;

// ============================================================
//  ExampleMixin.java — Introduction to Mixins
//
//  BEGINNER EXPLANATION — What is a Mixin?
//
//  A Mixin lets you inject code into compiled Minecraft classes
//  at load time, without editing Mojang's source directly.
//
//  CONSTRUCTOR INJECTION RULE (important!):
//  When targeting a constructor ("<init>"), you CANNOT use
//  @At("HEAD") with an instance (non-static) handler method.
//  This is because "this" doesn't exist yet before super()
//  runs — the JVM enforces this at the bytecode level.
//
//  Solutions:
//   1. Use @At("TAIL") — fires after the constructor completes
//      and "this" is fully initialised. ✅ Most common choice.
//   2. Make the handler "private static" — no "this" needed,
//      so HEAD is allowed. But you lose access to instance fields.
//
//  For non-constructor methods (e.g. tick(), hurt()) HEAD works
//  fine with instance handlers — that's the normal Mixin pattern.
// ============================================================

import com.example.fabricguide.ExampleMod;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Demonstrates injecting into a constructor using {@code @At("TAIL")}.
 *
 * <p>TAIL fires at the very end of the constructor body, after every field
 * is initialised and {@code super()} has returned. At that point {@code this}
 * is safe to use, which is why an instance method works here.
 *
 * <p>For non-constructor targets (regular methods), HEAD + instance handler
 * is perfectly fine and is the standard pattern you'll see everywhere.
 */
@Mixin(Player.class)
public class ExampleMixin {

    /**
     * Injected at the END of the {@link Player} constructor.
     *
     * <p>Why TAIL for constructors?
     * Mixin (and the JVM spec) require that {@code super()} is the very first
     * bytecode in any {@code <init>} method. Injecting at HEAD would place our
     * code before that call, but instance methods need {@code this} — which
     * only becomes valid after {@code super()} returns. TAIL sidesteps this
     * entirely by running our code after everything is initialised.
     *
     * @param ci the {@link CallbackInfo} — calling {@code ci.cancel()} in a
     *           void constructor has no effect, since there's nothing left to
     *           cancel at TAIL. Cancel is only useful at HEAD/INVOKE points.
     */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void onPlayerInit(CallbackInfo ci) {
        // Safe to access "this" (cast to Player) here because TAIL fires
        // after the entire constructor body has executed.
        ExampleMod.LOGGER.debug(
                "[ExampleMixin] Player constructed — Mixin injection at TAIL works!"
        );

        // In a real mod you might use this to:
        //   • Read a @Shadow field to log the player's starting position
        //   • Register this player with a custom capability/data system
        //   • Apply a startup effect or attribute modifier
    }
}