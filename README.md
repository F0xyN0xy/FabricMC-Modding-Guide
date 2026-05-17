# 🧱 FabricMC Modding Guide
### *Learn Java by Building Minecraft Mods — A Complete Beginner's Companion*

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green?logo=minecraft)](https://minecraft.net)
[![Fabric](https://img.shields.io/badge/Fabric%20Loader-0.16.7-blue)](https://fabricmc.net)
[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://adoptium.net)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

> **What you'll build:** A fully functional Fabric mod with a custom block, a custom item (with crafting recipes), and a Mixin — all explained line-by-line.

---

## ⚡ Quick Start

> Already know Java and Gradle? Jump straight in.

```bash
# 1. Clone this repo
git clone https://github.com/F0xyN0xy/FabricMC-Modding-Guide.git
cd FabricMC-Modding-Guide

# 2. Generate Minecraft sources so your IDE can navigate them
./gradlew genSources

# 3. Open in IntelliJ IDEA (File → Open → select the folder)
#    Accept all Gradle import prompts.

# 4. Run the game in development mode
./gradlew runClient

# 5. Build a distributable .jar
./gradlew build
# → find it at build/libs/fabricguide-1.0.0.jar
```

---

## 📚 Table of Contents

1. [Why Modding is the Best Way to Learn Java](#1-why-modding-is-the-best-way-to-learn-java)
2. [Java Prerequisites](#2-java-prerequisites)
3. [Fabric vs Other Mod Loaders](#3-fabric-vs-other-mod-loaders)
4. [Setting Up Your Environment](#4-setting-up-your-environment)
5. [Understanding the Project Structure](#5-understanding-the-project-structure)
6. [Core Modding Concepts](#6-core-modding-concepts)
7. [The Example Mod — Explained](#7-the-example-mod--explained)
8. [Building and Distributing Your Mod](#8-building-and-distributing-your-mod)
9. [Common Pitfalls and Debugging](#9-common-pitfalls-and-debugging)
10. [Next Steps & Resources](#10-next-steps--resources)
11. [Troubleshooting FAQ](#11-troubleshooting-faq)

---

## 1. Why Modding is the Best Way to Learn Java

Most programming tutorials begin with a blinking cursor and a `"Hello, World!"` — and then you spend months learning theory before you make anything you actually *want* to use.

Minecraft modding flips that. From day one you are:

- **Seeing results instantly** — launch the game, walk up to your block, right-click it
- **Reading real-world code** — Minecraft is millions of lines of professional Java. Browsing its source teaches patterns no tutorial can replicate.
- **Solving real problems** — "Why doesn't my block drop itself?" is a far more motivating debugging session than "fix the linked list."
- **Part of a community** — the Fabric Discord, the Fabric Wiki, and Modrinth are full of experienced developers who remember being beginners.

By the time you finish this guide you will have encountered: **classes, interfaces, inheritance, generics, static vs instance members, method overriding, annotations, lambdas, registries, event-driven programming,** and **bytecode manipulation via Mixins.** That is a semester of Java in one working project.

---

## 2. Java Prerequisites

### 2.1 JVM, JRE, and JDK — What's the Difference?

| Term | What it is | Do you need it? |
|------|-----------|-----------------|
| **JVM** (Java Virtual Machine) | Runs compiled `.class` bytecode | Ships inside the JDK |
| **JRE** (Java Runtime Environment) | JVM + standard libraries, enough to *run* Java apps | Included in JDK |
| **JDK** (Java Development Kit) | JRE + compiler (`javac`) + debugging tools | ✅ Yes — install this |

Minecraft 1.21.x requires **Java 21** (an LTS release). Always install the JDK, not just the JRE.

### 2.2 Installing JDK 21

**Recommended:** [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=21) (free, open-source, well-maintained)

| OS | Steps |
|----|-------|
| **Windows** | Download the `.msi` installer, run it, ✅ check "Add to PATH" |
| **macOS** | `brew install --cask temurin@21` or download the `.pkg` |
| **Linux** | `sudo apt install temurin-21-jdk` (after adding Adoptium's apt repo) |

Verify the installation:
```bash
java -version
# Expected output: openjdk version "21.x.x" ...

javac -version
# Expected output: javac 21.x.x
```

### 2.3 Java Concepts You'll Encounter (and Learn)

You do **not** need to master these before starting — you'll learn them as you go. This is a reference to return to when you see an unfamiliar term.

**Classes** — blueprints for objects. `CustomBlock` is a class that describes how every custom block behaves.

```java
public class CustomBlock extends Block {   // "extends" = inherits from Block
    // fields (data) and methods (behaviour) go here
}
```

**Interfaces** — contracts that guarantee a class has certain methods. `ModInitializer` is an interface with one required method: `onInitialize()`.

```java
public class ExampleMod implements ModInitializer {
    @Override
    public void onInitialize() { /* required! */ }
}
```

**Static vs Instance** — `static` members belong to the *class*, not to any one object. `ExampleMod.MOD_ID` can be read from anywhere without creating an `ExampleMod` object.

**Generics** — the `<T>` in `Registry<T>` means the registry holds items of type `T`. `Registry<Block>` is a registry of blocks; `Registry<Item>` is a registry of items. The compiler checks types for you.

**Annotations** — metadata tags starting with `@`. `@Override` tells the compiler you're intentionally overriding a parent method; `@Mixin(Player.class)` tells the Mixin library which class to target.

**Lambdas** — short anonymous functions. `entries -> entries.accept(item)` is a lambda passed to `ItemGroupEvents.modifyEntriesEvent(...)`.

---

## 3. Fabric vs Other Mod Loaders

Minecraft modding has three major ecosystems in 2024:

| | **Fabric** | **Forge / NeoForge** | **Quilt** |
|---|---|---|---|
| **Update speed** | ⚡ Days after MC release | 🐢 Weeks | ⚡ Fast |
| **API philosophy** | Minimal, event-driven | Comprehensive, opinionated | Fabric-compatible superset |
| **Performance** | Excellent (works with Sodium/Lithium) | Heavier runtime overhead | Excellent |
| **Mod ecosystem** | Very large | Largest (historical mods) | Small but growing |
| **Learning curve** | 🟢 Gentle | 🟡 Moderate | 🟢 Gentle |
| **Best for** | Vanilla+, performance, new projects | Legacy mods, heavy tech mods | Fabric mods wanting more API |

### Why Fabric for Beginners?

1. **Small API surface.** You learn Minecraft's own systems rather than a thick layer of abstractions.
2. **Fast iteration.** When a new Minecraft version ships, Fabric mods often update the same day.
3. **Excellent tooling.** Fabric Loom (the Gradle plugin) handles all the deobfuscation, remapping, and run-configuration work automatically.
4. **Great documentation.** The [Fabric Wiki](https://fabricmc.net/wiki/) and community Discord are beginner-friendly.

> 💡 If you later want to publish to Forge/NeoForge, the core Java skills and Minecraft knowledge you learn here transfer directly. The APIs differ but the concepts are identical.

---

## 4. Setting Up Your Environment

### 4.1 Install IntelliJ IDEA Community Edition

[Download here](https://www.jetbrains.com/idea/download/) — the Community (free) edition is all you need.

**Essential plugin:** In Settings → Plugins → Marketplace, search for **"Minecraft Development"** by Demonwav and install it. This plugin adds:
- Mixin support (syntax highlighting, navigation, error detection)
- Fabric/Forge project wizards
- Built-in Minecraft-specific inspections

![Setup](docs/images/intellij-plugin.png)

### 4.2 Use the Official Template Generator (Alternative Starting Point)

Instead of cloning this repo, you can generate a fresh mod skeleton at:
👉 **https://fabricmc.net/develop/template/**

Select your Minecraft version, mod name, package name, and whether you want data generation support. Download the zip, open in IntelliJ, and you have a blank canvas.

### 4.3 Gradle — The Build System

Gradle is the tool that compiles your mod, manages dependencies (Minecraft, Fabric API, etc.), and produces the final `.jar`. You never need to install Gradle manually — the **Gradle wrapper** (`gradlew` / `gradlew.bat`) downloads the exact correct version automatically.

**Key tasks:**

| Command | What it does |
|---------|-------------|
| `./gradlew genSources` | Decompile Minecraft so you can browse its source in your IDE |
| `./gradlew runClient` | Launch the Minecraft client with your mod loaded |
| `./gradlew runServer` | Launch a development server |
| `./gradlew build` | Compile and package your mod into `build/libs/*.jar` |
| `./gradlew runDatagen` | Run data generators to produce JSON resource files |
| `./gradlew --stop` | Kill the Gradle daemon (helps with "Gradle sync stuck" issues) |

### 4.4 Generating Minecraft Sources

After cloning or generating a project, run:

```bash
./gradlew genSources
```

This decompiles Minecraft using the Mojang mappings selected in `build.gradle`. Once complete, you can `Ctrl+Click` any Minecraft class or method in IntelliJ and jump straight to its source — an essential learning tool.

> ⚠️ The decompiled source is for **reference only**. You cannot edit Minecraft's code directly — that's what Mixins are for.

### 4.5 Run Configurations

After importing in IntelliJ, you'll see run configurations in the top-right dropdown:

- **Minecraft Client** — runs the game with your mod, with a full GUI
- **Minecraft Server** — runs a headless server (useful for testing multiplayer logic)
- **runDatagen** — runs your data generators

The first launch downloads Minecraft's assets (~500 MB). Subsequent launches are much faster because Gradle caches everything in `~/.gradle/caches`.

---

## 5. Understanding the Project Structure

```
FabricMC-Modding-Guide/
│
├── build.gradle              ← Gradle build script (compilation, dependencies)
├── gradle.properties         ← Version numbers and mod metadata
├── settings.gradle           ← Project name and plugin repos
│
├── gradle/wrapper/
│   └── gradle-wrapper.properties   ← Pins the exact Gradle version
│
└── src/main/
    ├── java/com/example/fabricguide/
    │   ├── ExampleMod.java          ← Mod entrypoint (the "main" of your mod)
    │   ├── block/
    │   │   ├── CustomBlock.java     ← Block behaviour class
    │   │   └── ModBlocks.java       ← Registers blocks in the game's registry
    │   ├── item/
    │   │   ├── CustomItem.java      ← Item behaviour class
    │   │   └── ModItems.java        ← Registers items in the game's registry
    │   ├── mixin/
    │   │   └── ExampleMixin.java    ← Bytecode injection into vanilla classes
    │   └── datagen/
    │       └── ModDataGenerator.java ← Generates JSON resources via code
    │
    └── resources/
        ├── fabric.mod.json           ← Mod metadata (id, version, entrypoints)
        ├── fabricguide.mixins.json   ← Lists all mixin classes
        └── assets/fabricguide/
            ├── lang/en_us.json       ← Translatable strings
            ├── blockstates/          ← Which model to use for each block state
            ├── models/block/         ← 3D block models (JSON)
            ├── models/item/          ← Item display models (JSON)
            └── textures/             ← PNG textures (must be 16×16 or power-of-2)
```

**Key insight:** `src/main/resources` is where Minecraft finds your assets at runtime. `src/main/java` is where your code lives. The `assets/` subtree is for *client-side* visual data; the `data/` subtree (recipes, loot tables, tags) works on the *server* side.

---

## 6. Core Modding Concepts

### 6.1 The Registry System

Minecraft's registry is a global map: `ResourceLocation → Object`. Every block, item, sound, entity type, biome, and more must be registered before it can appear in-game.

```java
// Pattern: Registry.register(target_registry, resource_location, object)
Registry.register(
    BuiltInRegistries.BLOCK,                          // which registry
    ResourceLocation.fromNamespaceAndPath("mymod", "cool_block"),  // unique key
    MY_COOL_BLOCK                                     // the object
);
```

Registration **must happen during `onInitialize()`**, before any world loads. Registering during world load or later will crash the game.

### 6.2 ResourceLocation — The Naming System

A `ResourceLocation` is a two-part identifier: `namespace:path`.

- `minecraft:stone` → Minecraft's built-in stone block
- `fabricguide:custom_block` → our custom block

Always use your mod ID as the namespace to avoid conflicts with other mods.

### 6.3 Events and Callbacks

Fabric API provides an event system so mods can react to game actions without modifying vanilla code. Events follow the pattern:

```java
// Subscribe to an event
ServerTickEvents.END_SERVER_TICK.register(server -> {
    // This lambda runs at the end of every server tick (20x per second)
    if (server.getTickCount() % 200 == 0) { // every 10 seconds
        server.getPlayerList().broadcastSystemMessage(
            Component.literal("10 seconds have passed!"), false
        );
    }
});
```

Common events in Fabric API:

| Event | When it fires |
|-------|--------------|
| `ServerTickEvents.END_SERVER_TICK` | End of every server game tick |
| `ServerEntityEvents.ENTITY_LOAD` | When any entity enters a world |
| `PlayerBlockBreakEvents.BEFORE` | Before a player breaks a block |
| `UseItemCallback` | When a player uses an item |
| `ServerLifecycleEvents.SERVER_STARTED` | When the server finishes starting |

### 6.4 BlockState — Per-Instance Block Data

A single `Block` object defines shared behaviour, but each *placed* block is a `BlockState` — an immutable snapshot that stores all the block's variable properties for that specific position.

For example, a door has:
- `facing` (NORTH/SOUTH/EAST/WEST)
- `half` (UPPER/LOWER)
- `open` (true/false)
- `hinge` (LEFT/RIGHT)

Your block starts with zero extra properties (it's just a cube). To add stateful behaviour (like a redstone-powered flag), you define `BlockStateProperties` and register them in `appendProperties()`.

### 6.5 Mixins

Mixins let you inject code into vanilla classes at JVM load time. They are powerful but should be used as a **last resort** — prefer Fabric API events when possible, because:

- Mixins are version-specific (they break more often during updates)
- Multiple mods can conflict if they both mixin the same method in incompatible ways

The basic anatomy of a Mixin:

```java
@Mixin(SomeVanillaClass.class)   // target class
public class MyMixin {

    @Inject(method = "someMethod", at = @At("HEAD"))
    private void myCallback(/* original params */, CallbackInfo ci) {
        // injected code runs here
    }
}
```

### 6.6 Data Generation

Instead of writing JSON by hand, data generators produce JSON files programmatically. Run `./gradlew runDatagen` and the output appears in `src/main/generated/`. Commit this folder — it's part of your mod's resources.

Benefits:
- Errors are compile-time (wrong item name → won't compile)
- Easy to refactor (rename a block → update one constant, re-run datagen)
- Generates complex loot tables and advancements with loops

### 6.7 Client vs Server — The Two Sides

Minecraft has two logical sides that run simultaneously:

| Side | Responsibilities | `level.isClientSide()` |
|------|-----------------|----------------------|
| **Server** | Game logic, world state, authoritative physics | `false` |
| **Client** | Rendering, sounds, particle effects, HUD | `true` |

In singleplayer both sides run in the same JVM. On a dedicated server only the server side runs.

**Golden rule:** Never trust the client. All gameplay-affecting logic must run on the server. Visual effects run on the client. Networking is how the two communicate.

---

## 7. The Example Mod — Explained

### 7.1 ExampleMod.java — The Entrypoint

```java
public class ExampleMod implements ModInitializer {
    public static final String MOD_ID = "fabricguide";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.registerBlocks();
        ModItems.registerItems();
    }
}
```

`implements ModInitializer` is the contract that makes this an entrypoint. Fabric discovers this class via `fabric.mod.json`:

```json
"entrypoints": {
    "main": ["com.example.fabricguide.ExampleMod"]
}
```

The `LOGGER` is tagged with `MOD_ID` so log lines appear as `[fabricguide] ...` — easy to filter in large log files.

### 7.2 CustomBlock.java — Block Behaviour

The block's physical properties are configured in the constructor:

```java
super(BlockBehaviour.Properties.of()
    .mapColor(MapColor.STONE)
    .destroyTime(1.5f)          // seconds to mine bare-handed
    .explosionResistance(6.0f)  // blast resistance
    .sound(SoundType.STONE)
    .requiresCorrectToolForDrops()
);
```

The right-click interaction is handled by `useWithoutItem()`:

```java
@Override
public InteractionResult useWithoutItem(BlockState state, Level level,
        BlockPos pos, Player player, BlockHitResult hit) {
    if (!level.isClientSide()) {
        player.sendSystemMessage(Component.literal("You clicked the block!"));
    }
    return InteractionResult.sidedSuccess(level.isClientSide());
}
```

Notice the `!level.isClientSide()` guard — the message is sent from the server side only.

### 7.3 ModBlocks.java — Registration Pattern

```java
public static final Block CUSTOM_BLOCK = new CustomBlock();

public static void registerBlocks() {
    ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_ID, "custom_block");
    Registry.register(BuiltInRegistries.BLOCK, id, CUSTOM_BLOCK);

    BlockItem blockItem = new BlockItem(CUSTOM_BLOCK, new Item.Properties());
    Registry.register(BuiltInRegistries.ITEM, id, blockItem);
}
```

Two registrations happen here:
1. The `Block` goes into the block registry (defines world placement behaviour)
2. A `BlockItem` wrapping it goes into the item registry (so it appears in inventories)

### 7.4 CustomItem.java — Item Interaction

```java
@Override
public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    if (!level.isClientSide()) {
        player.sendSystemMessage(Component.literal("🪄 Wand activated!"));
        player.getCooldowns().addCooldown(this, 20);  // 1-second cooldown
    }
    return InteractionResultHolder.sidedSuccess(heldStack, level.isClientSide());
}
```

The 20-tick cooldown prevents spam. `InteractionResultHolder.sidedSuccess()` triggers the arm-swing animation on the client while the server handles the logic.

### 7.5 ExampleMixin.java — Bytecode Injection

```java
@Mixin(Player.class)
public class ExampleMixin {
    @Inject(method = "<init>", at = @At("HEAD"))
    private void onPlayerInit(CallbackInfo ci) {
        ExampleMod.LOGGER.debug("A Player was constructed.");
    }
}
```

`@Mixin(Player.class)` targets Minecraft's `Player` class. `@Inject` at `"HEAD"` inserts our code at the very start of the constructor. For this educational example it just logs — but the same pattern lets you modify player health, add new abilities, or cancel vanilla behaviour.

### 7.6 Textures and Models

Every block and item needs three things to look correct:

| File | Purpose | Path |
|------|---------|------|
| Texture (`.png`) | The actual pixels | `assets/<modid>/textures/block/<name>.png` |
| Block model (`.json`) | Maps texture to a 3D shape | `assets/<modid>/models/block/<name>.json` |
| Blockstate (`.json`) | Which model to use per state | `assets/<modid>/blockstates/<name>.json` |

For a simple cube, the block model is minimal:

```json
{
  "parent": "minecraft:block/cube_all",
  "textures": { "all": "fabricguide:block/custom_block" }
}
```

`cube_all` means all six faces use the same texture. Minecraft's `cube`, `cube_column`, `cross` (for plants), and `template_*` models cover most needs.

### 7.7 Crafting Recipes

The custom block recipe is a ring of 8 stone blocks:

```
S S S
S   S
S S S
```

```json
{
  "type": "minecraft:crafting_shaped",
  "pattern": ["SSS", "S S", "SSS"],
  "key": { "S": { "item": "minecraft:stone" } },
  "result": { "id": "fabricguide:custom_block", "count": 1 }
}
```

The wand uses a diagonal pattern (diamond + gold + stick), demonstrating that spaces in patterns are meaningful — the recipe is position-sensitive.

---

## 8. Building and Distributing Your Mod

### 8.1 Build the JAR

```bash
./gradlew build
```

Output: `build/libs/fabricguide-1.0.0.jar`

The build also produces `fabricguide-1.0.0-sources.jar` which you can upload to Modrinth so other developers can read your source.

### 8.2 Testing in Minecraft

1. Copy `fabricguide-1.0.0.jar` into your `.minecraft/mods/` folder
2. Also install the matching **Fabric Loader** and **Fabric API** versions
3. Launch Minecraft with the Fabric profile in the official launcher

> 💡 During development, use `./gradlew runClient` instead — it's faster than the official launcher and includes hot class reloading.

### 8.3 Publishing to Modrinth

[Modrinth](https://modrinth.com) is the modern, open-source mod platform. Steps:

1. Create a free account at modrinth.com
2. Click **"Create a project"**, fill in description, tags, and screenshots
3. Upload your `.jar`, select the correct Minecraft version and mod loader
4. Submit — your mod goes live immediately

Optional: Use the [Minotaur Gradle plugin](https://github.com/modrinth/minotaur) to automate uploads from your build script:

```bash
./gradlew modrinth
```

---

## 9. Common Pitfalls and Debugging

### 9.1 "Cannot find symbol" Compilation Errors

**Cause:** Minecraft's API changed between versions, or you're using a class that doesn't exist at the Minecraft version you're targeting.

**Fix:**
1. Check `gradle.properties` — are `minecraft_version`, `loader_version`, and `fabric_version` consistent?
2. Run `./gradlew genSources` and search for the correct class/method name in the decompiled source.
3. Check the [Fabric Wiki migration guides](https://fabricmc.net/wiki/tutorial:migratingfrom) for renamed methods.

### 9.2 Mixin Conflicts

**Symptom:** Game crashes at startup with `MixinApplyError` or a different mod's mixin breaks yours.

**Fix:**
1. Check if both mods target the same method. Use `/mixin` command (requires Fabric Extras mod) to list active mixins.
2. Use `@Inject` with `cancellable = true` only when necessary.
3. Report the conflict on both mods' issue trackers — mixin conflicts are almost always resolvable with coordination.

### 9.3 Gradle Sync Issues

**Symptom:** IntelliJ shows red underlines everywhere after a fresh clone; Gradle reports mysterious download failures.

**Fix checklist:**
```bash
# 1. Kill any stuck Gradle daemon
./gradlew --stop

# 2. Clear the local build cache
./gradlew clean

# 3. Delete cached Minecraft jars (they may be corrupted)
# Linux/macOS:
rm -rf ~/.gradle/caches/fabric-loom/

# 4. Re-sync
./gradlew genSources
```

If Gradle can't download Fabric Loader, check that `maven.fabricmc.net` is reachable from your network. Some school/work networks block it.

### 9.4 Block Drops Nothing When Broken

**Cause:** Missing loot table, or block uses `requiresCorrectToolForDrops()` but no tool is assigned.

**Fix:** Add a loot table at `data/fabricguide/loot_tables/blocks/custom_block.json`:

```json
{
  "type": "minecraft:block",
  "pools": [{
    "rolls": 1,
    "entries": [{ "type": "minecraft:item", "name": "fabricguide:custom_block" }],
    "conditions": [{ "condition": "minecraft:survives_explosion" }]
  }]
}
```

Or use the data generator's `dropSelf()` — see `ModDataGenerator.java`.

### 9.5 Item Has "Missing Texture" (Black/Purple Checkerboard)

**Cause:** The texture path in the model JSON doesn't match the actual file location.

**Fix:** Verify the chain:
1. `assets/fabricguide/textures/item/custom_wand.png` — file exists?
2. `assets/fabricguide/models/item/custom_wand.json` — `"layer0": "fabricguide:item/custom_wand"` matches the file?
3. The item is registered in Minecraft's item registry?

### 9.6 Changes Don't Appear After Restarting

**Cause:** Gradle or the JVM is caching old compiled classes.

**Fix:**
```bash
./gradlew clean runClient
```

---

## 10. Next Steps & Resources

### Official Resources

| Resource | Link |
|---------|------|
| Fabric Wiki | https://fabricmc.net/wiki/ |
| Fabric API GitHub | https://github.com/FabricMC/fabric |
| Fabric Discord | https://discord.gg/v6v4pMv |
| Modrinth (publish your mod) | https://modrinth.com |
| Fabric Template Generator | https://fabricmc.net/develop/template/ |

### What to Learn Next

Once you're comfortable with the basics in this guide:

1. **Custom entities** — extend `LivingEntity`, register with `FabricEntityTypeBuilder`, add a renderer
2. **Networking** — `PacketByteBuf` and `ServerPlayNetworking` for client-server communication
3. **Custom GUIs** — `ScreenHandler` + `Screen` for inventories and container blocks
4. **World generation** — `FabricBiomeRegistry`, custom ores with `OreFeature`, structures
5. **Config files** — [Cloth Config API](https://github.com/shedaniel/cloth-config) or [Mod Menu](https://github.com/TerraformersMC/ModMenu)
6. **Performance** — learn why Sodium/Lithium work: chunk rendering, block entity ticking

### Recommended Mods to Study

| Mod | What it teaches |
|-----|----------------|
| [Trinkets](https://github.com/emilyploszaj/trinkets) | Custom equipment slots, curio-style inventory |
| [Patchwork](https://github.com/PatchworkMC) | Forge compatibility on Fabric — great for API design |
| [REI](https://github.com/shedaniel/RoughlyEnoughItems) | Plugin APIs, large codebase navigation |

---

## 11. Troubleshooting FAQ

**Q: `./gradlew` says "Permission denied" on Linux/macOS**
```bash
chmod +x gradlew
./gradlew build
```

**Q: IntelliJ says "SDK not configured"**
Go to File → Project Structure → SDKs → Add → JDK → navigate to your JDK 21 installation.

**Q: The mod loads but my block/item doesn't appear in the creative menu**
Check that `ItemGroupEvents.modifyEntriesEvent(...)` is registered in `registerBlocks()` / `registerItems()`, and that `onInitialize()` calls those methods.

**Q: Can I use Yarn mappings instead of Mojang mappings?**
Yes. In `build.gradle`, replace `loom.officialMojangMappings()` with:
```groovy
mappings "net.fabricmc:yarn:${yarn_mappings}:v2"
```
And add `yarn_mappings=1.21.1+build.3` (or latest) to `gradle.properties`. The concepts are identical; only method/field names differ.

**Q: How do I add Fabric API modules individually (without all of it)?**
Check the [Fabric API module list](https://github.com/FabricMC/fabric#modules). Replace the full dependency with e.g.:
```groovy
modImplementation "net.fabricmc.fabric-api:fabric-item-api-v1:${fabric_version}"
```

**Q: My mixin is not being called**
1. Check `fabricguide.mixins.json` lists your class name
2. Verify `fabric.mod.json` references the mixin JSON: `"mixins": ["fabricguide.mixins.json"]`
3. Check the method signature matches (use `./gradlew genSources` to see exact signatures)

**Q: Where do I ask for help?**
The [Fabric Discord](https://discord.gg/v6v4pMv) has a `#mod-dev` channel where maintainers and experienced modders answer questions. Include your `latest.log`, your `build.gradle`, and a minimal reproducible example.

---

## Contributing

Found a mistake? Have a clearer way to explain a concept? PRs are welcome!

1. Fork this repo
2. Create a branch: `git checkout -b improve/mixin-explanation`
3. Make your changes with clear commit messages
4. Open a PR against `main`

---

## License

This project is released under the [MIT License](LICENSE). You're free to use it as the basis for your own mod — just don't forget to update `gradle.properties` with your own mod ID and name!

---

*Happy modding! May your builds be clean and your crash reports short.* 🚀
