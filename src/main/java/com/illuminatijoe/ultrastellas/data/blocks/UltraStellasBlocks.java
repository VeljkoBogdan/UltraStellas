package com.illuminatijoe.ultrastellas.data.blocks;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.tterrag.registrate.Registrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.Tags;

import java.util.List;
import java.util.function.Supplier;

@SuppressWarnings("removal")
public final class UltraStellasBlocks {
    private UltraStellasBlocks() {}

    public static final BlockEntry<Block> MERCURY_STONE = createStoneBlock("mercury_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/mercury_stone"));
    public static final BlockEntry<Block> MERCURY_DUST = createSandBlock("mercury_dust",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/mercury_dust"));

    public static final BlockEntry<Block> VENUS_SAND = createSandBlock("venus_sand",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/venus_sand"));
    public static final BlockEntry<Block> VENUS_STONE = createStoneBlock("venus_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/venus_stone"));

    public static final BlockEntry<Block> MOON_DUST = createSandBlock("moon_dust",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/moon_dust"));
    public static final BlockEntry<Block> MOON_STONE = createStoneBlock("moon_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/moon_stone"));

    public static final BlockEntry<Block> MARS_DUST = createSandBlock("mars_dust",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/mars_dust"));
    public static final BlockEntry<Block> MARS_STONE = createStoneBlock("mars_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/mars_stone"));

    public static final BlockEntry<Block> CERES_DUST = createSandBlock("ceres_dust",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/ceres_dust"));
    public static final BlockEntry<Block> CERES_STONE = createStoneBlock("ceres_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/ceres_stone"));

    public static final BlockEntry<Block> JUPITER_DUST = createSandBlock("jupiter_dust",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/jupiter_dust"));
    public static final BlockEntry<Block> JUPITER_STONE = createStoneBlock("jupiter_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/venus_stone"));

    public static final BlockEntry<Block> SATURN_SAND = createSandBlock("saturn_sand",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/saturn_sand"));
    public static final BlockEntry<Block> SATURN_STONE = createStoneBlock("saturn_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/saturn_stone"));

    public static final BlockEntry<Block> URANUS_ICE = createStoneBlock("uranus_ice",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/uranus_ice"));
    public static final BlockEntry<Block> URANUS_STONE = createStoneBlock("uranus_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/uranus_stone"));

    public static final BlockEntry<Block> NEPTUNE_ICE = createStoneBlock("neptune_ice",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/neptune_ice"));
    public static final BlockEntry<Block> NEPTUNE_STONE = createStoneBlock("neptune_stone",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/planets/neptune_stone"));

    public static void init() {}

    public static BlockEntry<Block> createDirtBlock(String name, ResourceLocation texture) {
        return createDirtBlock(name, Block::new, texture, () -> Blocks.DIRT, () -> RenderType::solid);
    }

    public static BlockEntry<Block> createDirtBlock(String name,
                                                    NonNullFunction<BlockBehaviour.Properties, Block> blockSupplier,
                                                    ResourceLocation texture,
                                                    NonNullSupplier<? extends Block> properties,
                                                    Supplier<Supplier<RenderType>> type) {
        return UltraStellas.REGISTRATE.get().block(name, blockSupplier)
                .initialProperties(properties)
                .tag(BlockTags.DIRT, BlockTags.MINEABLE_WITH_SHOVEL)
                .addLayer(type)
                .blockstate((ctx, prov) ->
                        prov.simpleBlock(ctx.get(), prov.models().cubeAll(ctx.getName(), texture)))
                .item(BlockItem::new)
                .build()
                .register();
    }

    public static BlockEntry<Block> createSandBlock(String name, ResourceLocation texture) {
        return createSandBlock(name, Block::new, texture, () -> Blocks.SAND, () -> RenderType::solid);
    }

    public static BlockEntry<Block> createSandBlock(String name,
                                                    NonNullFunction<BlockBehaviour.Properties, Block> blockSupplier,
                                                    ResourceLocation texture,
                                                    NonNullSupplier<? extends Block> properties,
                                                    Supplier<Supplier<RenderType>> type) {
        return UltraStellas.REGISTRATE.get().block(name, blockSupplier)
                .initialProperties(properties)
                .tag(BlockTags.SAND, BlockTags.MINEABLE_WITH_SHOVEL)
                .addLayer(type)
                .blockstate((ctx, prov) ->
                        prov.simpleBlock(ctx.get(), prov.models().cubeAll(ctx.getName(), texture)))
                .item(BlockItem::new)
                .build()
                .register();
    }

    public static BlockEntry<Block> createStoneBlock(String name, ResourceLocation texture) {
        return createStoneBlock(name, Block::new, texture, () -> Blocks.STONE, () -> RenderType::solid);
    }

    public static BlockEntry<Block> createStoneBlock(String name,
                                                     NonNullFunction<BlockBehaviour.Properties, Block> blockSupplier,
                                                     ResourceLocation texture,
                                                     NonNullSupplier<? extends Block> properties,
                                                     Supplier<Supplier<RenderType>> type) {
        return UltraStellas.REGISTRATE.get().block(name, blockSupplier)
                .initialProperties(properties)
                .tag(Tags.Blocks.STONE, BlockTags.MINEABLE_WITH_PICKAXE)
                .addLayer(type)
                .blockstate((ctx, prov) ->
                        prov.simpleBlock(ctx.get(), prov.models().cubeAll(ctx.getName(), texture)))
                .item(BlockItem::new)
                .build()
                .register();
    }

    @SafeVarargs
    public static BlockEntry<Block> createGrassLikeBlock(String name, ResourceLocation texture,
                                                         NonNullSupplier<? extends Block> properties, TagKey<Block>... tags) {
        return createGrassLikeBlock(name, Block::new, texture, properties, () -> RenderType::solid, tags);
    }

    @SafeVarargs
    public static BlockEntry<Block> createGrassLikeBlock(String name,
                                                         NonNullFunction<BlockBehaviour.Properties, Block> blockSupplier,
                                                         ResourceLocation texture,
                                                         NonNullSupplier<? extends Block> properties,
                                                         Supplier<Supplier<RenderType>> type,
                                                         TagKey<Block>... tags) {
        return UltraStellas.REGISTRATE.get().block(name, blockSupplier)
                .tag(tags)
                .initialProperties(properties)
                .addLayer(type)
                .blockstate((ctx, prov) ->
                        prov.simpleBlock(ctx.get(), prov.models()
                                .withExistingParent(ctx.getName(), "cube")
                                .texture("down", texture.withSuffix("_down"))
                                .texture("up", texture.withSuffix("_up"))
                                .texture("east", texture.withSuffix("_side"))
                                .texture("west", texture.withSuffix("_side"))
                                .texture("north", texture.withSuffix("_side"))
                                .texture("south", texture.withSuffix("_side"))
                                .texture("particle", texture.withSuffix("_down"))))
                .item(BlockItem::new)
                .build()
                .register();
    }
}
