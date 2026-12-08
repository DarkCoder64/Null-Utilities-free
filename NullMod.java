package com.example.nullmod;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class NullMod implements ModInitializer {
    public static final String MOD_ID = "unullmod";

    public static Item TOTEM_OF_NULL;
    public static Item NULL_FISHING_ROD;
    public static Block NULL_SCULK;
    public static Item NULL_SCULK_ITEM;

    private static Identifier id(String path) { return Identifier.of(MOD_ID, path); }
    private static RegistryKey<Item> itemKey(String p) { return RegistryKey.of(RegistryKeys.ITEM, id(p)); }
    private static RegistryKey<Block> blockKey(String p) { return RegistryKey.of(RegistryKeys.BLOCK, id(p)); }

    @Override
    public void onInitialize() {
        TOTEM_OF_NULL = Registry.register(Registries.ITEM, itemKey("totem_of_null"),
                new TotemOfNullItem(new Item.Settings().registryKey(itemKey("totem_of_null"))
                        .maxCount(1).rarity(Rarity.EPIC)));

        NULL_FISHING_ROD = Registry.register(Registries.ITEM, itemKey("null_fishing_rod"),
                new NullFishingRodItem(new Item.Settings().registryKey(itemKey("null_fishing_rod"))
                        .maxCount(1).rarity(Rarity.EPIC)));

        NULL_SCULK = Registry.register(Registries.BLOCK, blockKey("null_sculk"),
                new Block(AbstractBlock.Settings.copy(Blocks.SCULK).registryKey(blockKey("null_sculk"))));
        NULL_SCULK_ITEM = Registry.register(Registries.ITEM, itemKey("null_sculk"),
                new BlockItem(NULL_SCULK, new Item.Settings().registryKey(itemKey("null_sculk"))
                        .useBlockPrefixedTranslationKey()));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> {
            e.add(TOTEM_OF_NULL);
            e.add(NULL_FISHING_ROD);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(e -> e.add(NULL_SCULK_ITEM));

        // /unull give <totem|rod|sculk>  - used by the I-key menu
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) ->
                dispatcher.register(CommandManager.literal("unull")
                        .then(CommandManager.literal("give")
                                .then(CommandManager.literal("totem").executes(c -> give(c, TOTEM_OF_NULL)))
                                .then(CommandManager.literal("rod").executes(c -> give(c, NULL_FISHING_ROD)))
                                .then(CommandManager.literal("sculk").executes(c -> give(c, NULL_SCULK_ITEM))))));
    }

    // NOTE: no permission check so the menu works in singleplayer without cheats.
    // On a shared server, add .requires(...) so only operators can use it.
    private static int give(CommandContext<ServerCommandSource> ctx, Item item) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        ItemStack stack = new ItemStack(item);
        player.giveItemStack(stack);
        ctx.getSource().sendFeedback(() -> Text.literal("Gave you " + stack.getName().getString()), false);
        return 1;
    }
}
