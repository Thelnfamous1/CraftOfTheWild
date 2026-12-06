package com.Thelnfamous1.craft_of_the_wild.structure;

import com.Thelnfamous1.craft_of_the_wild.init.WorldGenInit;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.Optional;

/**
 * A jigsaw structure that only generates on fairly flat ground. It assembles its pieces exactly like {@code minecraft:jigsaw},
 * then samples the surface height across the pieces' footprint and skips the spot if the ground varies by more than
 * {@code max_terrain_height_difference} blocks. Without this, large structures on hillsides have terrain adaptation carve a
 * flat area into the hill, leaving tall vertical walls of stone around them.
 */
public class FlatJigsawStructure extends Structure {
    public static final int MAX_TOTAL_STRUCTURE_RANGE = 128;
    /** The footprint is sampled on a grid of this many points per axis, corners included. */
    private static final int SAMPLES_PER_AXIS = 5;

    public static final Codec<FlatJigsawStructure> CODEC = ExtraCodecs.validate(RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
            ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(structure -> structure.startJigsawName),
            Codec.intRange(0, 7).fieldOf("size").forGetter(structure -> structure.maxDepth),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(structure -> structure.startHeight),
            Codec.BOOL.fieldOf("use_expansion_hack").forGetter(structure -> structure.useExpansionHack),
            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(structure -> structure.projectStartToHeightmap),
            Codec.intRange(1, MAX_TOTAL_STRUCTURE_RANGE).fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter),
            Codec.intRange(0, 4064).fieldOf("max_terrain_height_difference").forGetter(structure -> structure.maxTerrainHeightDifference)
    ).apply(instance, FlatJigsawStructure::new)), FlatJigsawStructure::verifyRange).codec();

    private final Holder<StructureTemplatePool> startPool;
    private final Optional<ResourceLocation> startJigsawName;
    private final int maxDepth;
    private final HeightProvider startHeight;
    private final boolean useExpansionHack;
    private final Optional<Heightmap.Types> projectStartToHeightmap;
    private final int maxDistanceFromCenter;
    private final int maxTerrainHeightDifference;

    public FlatJigsawStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool, Optional<ResourceLocation> startJigsawName,
                               int maxDepth, HeightProvider startHeight, boolean useExpansionHack, Optional<Heightmap.Types> projectStartToHeightmap,
                               int maxDistanceFromCenter, int maxTerrainHeightDifference) {
        super(settings);
        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.maxDepth = maxDepth;
        this.startHeight = startHeight;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.maxTerrainHeightDifference = maxTerrainHeightDifference;
    }

    // Same limit as minecraft:jigsaw
    private static DataResult<FlatJigsawStructure> verifyRange(FlatJigsawStructure structure) {
        int adaptationRange = structure.terrainAdaptation() == TerrainAdjustment.NONE ? 0 : 12;
        return structure.maxDistanceFromCenter + adaptationRange > MAX_TOTAL_STRUCTURE_RANGE
                ? DataResult.error(() -> "Structure size including terrain adaptation must not exceed " + MAX_TOTAL_STRUCTURE_RANGE)
                : DataResult.success(structure);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int startY = this.startHeight.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
        BlockPos startPos = new BlockPos(chunkPos.getMinBlockX(), startY, chunkPos.getMinBlockZ());
        return JigsawPlacement.addPieces(context, this.startPool, this.startJigsawName, this.maxDepth, startPos, this.useExpansionHack,
                        this.projectStartToHeightmap, this.maxDistanceFromCenter)
                .flatMap(stub -> {
                    // Assemble the pieces now to learn the real footprint, and hand the assembled pieces on so they aren't built twice
                    StructurePiecesBuilder pieces = stub.getPiecesBuilder();
                    if (pieces.isEmpty() || !this.isFlatEnough(context, pieces.getBoundingBox())) {
                        return Optional.empty();
                    }
                    return Optional.of(new GenerationStub(stub.position(), Either.right(pieces)));
                });
    }

    private boolean isFlatEnough(GenerationContext context, BoundingBox footprint) {
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int i = 0; i < SAMPLES_PER_AXIS; i++) {
            int x = footprint.minX() + (footprint.getXSpan() - 1) * i / (SAMPLES_PER_AXIS - 1);
            for (int j = 0; j < SAMPLES_PER_AXIS; j++) {
                int z = footprint.minZ() + (footprint.getZSpan() - 1) * j / (SAMPLES_PER_AXIS - 1);
                int height = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
                lowest = Math.min(lowest, height);
                highest = Math.max(highest, height);
                if (highest - lowest > this.maxTerrainHeightDifference) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public StructureType<?> type() {
        return WorldGenInit.FLAT_JIGSAW_ST.get();
    }
}
