package com.Thelnfamous1.craft_of_the_wild.block;

import com.Thelnfamous1.craft_of_the_wild.COTWCommon;
import com.Thelnfamous1.craft_of_the_wild.Constants;
import com.Thelnfamous1.craft_of_the_wild.init.BlockInit;
import com.Thelnfamous1.craft_of_the_wild.mixin.SinglePoolElementAccessor;
import com.Thelnfamous1.craft_of_the_wild.mixin.StructureTemplateAccessor;
import com.Thelnfamous1.craft_of_the_wild.platform.Services;
import com.Thelnfamous1.craft_of_the_wild.util.COTWUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StoneTalusBoulderBlockEntity extends BlockEntity {
    @Nullable
    private ResourceKey<Structure> stoneTalusBoulderStructure;
    @Nullable
    private TagKey<Block> stoneTalusBoulderComponents;
    private boolean destroyedBlocks;
    @Nullable
    private TagKey<EntityType<?>> stoneTalusBoulderSpawns;

    public StoneTalusBoulderBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    public StoneTalusBoulderBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockInit.STONE_TALUS_BOULDER_BE.get(), blockPos, blockState);
    }

    public void setStoneTalusBoulderInfo(ResourceKey<Structure> stoneTalusBoulderStructure, TagKey<Block> stoneTalusBoulderComponents, TagKey<EntityType<?>> stoneTalusBoulderSpawns){
        this.stoneTalusBoulderStructure = stoneTalusBoulderStructure;
        this.stoneTalusBoulderComponents = stoneTalusBoulderComponents;
        this.stoneTalusBoulderSpawns = stoneTalusBoulderSpawns;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if(tag.contains("boulder_structure", CompoundTag.TAG_STRING)){
            ResourceLocation resourcelocation = new ResourceLocation(tag.getString("boulder_structure"));
            this.stoneTalusBoulderStructure = ResourceKey.create(Registries.STRUCTURE, resourcelocation);
        }
        if(tag.contains("boulder_components", CompoundTag.TAG_STRING)){
            ResourceLocation resourcelocation = new ResourceLocation(tag.getString("boulder_components"));
            this.stoneTalusBoulderComponents = TagKey.create(Registries.BLOCK, resourcelocation);
        }
        if(tag.contains("boulder_spawns", CompoundTag.TAG_STRING)){
            ResourceLocation resourcelocation = new ResourceLocation(tag.getString("boulder_spawns"));
            this.stoneTalusBoulderSpawns = TagKey.create(Registries.ENTITY_TYPE, resourcelocation);
        }
        if(tag.contains("destroyed_blocks")){
            this.destroyedBlocks = tag.getBoolean("destroyed_blocks");
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if(this.stoneTalusBoulderStructure != null){
            tag.putString("boulder_structure", this.stoneTalusBoulderStructure.location().toString());
        }
        if(this.stoneTalusBoulderComponents != null){
            tag.putString("boulder_components", this.stoneTalusBoulderComponents.location().toString());
        }
        if(this.stoneTalusBoulderSpawns != null){
            tag.putString("boulder_spawns", this.stoneTalusBoulderSpawns.location().toString());
        }
        tag.putBoolean("destroyed_blocks", this.destroyedBlocks);

    }

    static void tickEntity(Level level, BlockPos blockPos, BlockState blockState, StoneTalusBoulderBlockEntity blockEntity) {
        if (!blockEntity.destroyedBlocks && level.getGameTime() % 20L == 0L && level instanceof ServerLevel serverLevel) {
            Vec3 center = blockPos.getCenter();
            if(level.getNearestPlayer(center.x, center.y, center.z, 5, true) != null){
                // Detect if we are within a designated associated structure
                if(blockEntity.stoneTalusBoulderStructure != null){
                    StructureStart boulderStructure = serverLevel.structureManager().getStructureWithPieceAt(blockPos, blockEntity.stoneTalusBoulderStructure);
                    if(boulderStructure.isValid() && !boulderStructure.getPieces().isEmpty()){
                        StructurePiece structurePiece = boulderStructure.getPieces().get(0);
                        if(structurePiece instanceof PoolElementStructurePiece poolElementStructurePiece && poolElementStructurePiece.getElement() instanceof SinglePoolElement singlePoolElement){
                            BoundingBox boundingBox = structurePiece.getBoundingBox();
                            COTWCommon.debug(Constants.DEBUG_STONE_TALUS_BOULDER, "{} detected boulder structure with bounds {}", blockEntity, boundingBox);
                            if(Constants.DEBUG_STONE_TALUS_BOULDER){
                                DustParticleOptions particle = new DustParticleOptions(COTWUtil.WHITE, 2.0F);
                                boundingBox.forAllCorners(cornerPos -> {
                                    Vec3 cornerCenter = cornerPos.getCenter();
                                    serverLevel.sendParticles(particle, cornerCenter.x, cornerCenter.y, cornerCenter.z, 0, 0, 0, 0, 1);
                                });
                            }
                            // Determine if we are able to destroy blocks that are a part of this structure
                            if(blockEntity.stoneTalusBoulderComponents != null){
                                // Get the template
                                StructureTemplate template = ((SinglePoolElementAccessor)singlePoolElement).craft_of_the_wild$callGetTemplate(serverLevel.getStructureManager());
                                List<StructureTemplate.Palette> palettes = ((StructureTemplateAccessor) template).craft_of_the_wild$getPalettes();
                                StructurePlaceSettings structurePlaceSettings = (new StructurePlaceSettings()).setRotation(structurePiece.getRotation());
                                BlockPos structurePiecePosition = poolElementStructurePiece.getPosition();

                                // Iterate over blocks in the template
                                List<BlockPos> destroyedBlocks = new ArrayList<>();
                                if(!palettes.isEmpty()){
                                    StructureTemplate.Palette mainPalette = palettes.get(0);
                                    for (StructureTemplate.StructureBlockInfo info : mainPalette.blocks()) {
                                        BlockPos worldPos = StructureTemplate.calculateRelativePosition(structurePlaceSettings, info.pos()).offset(structurePiecePosition);
                                        BlockState state = info.state();
                                        if(state.is(blockEntity.stoneTalusBoulderComponents)){
                                            if(level.getBlockState(worldPos).is(state.getBlock())){
                                                level.destroyBlock(worldPos, false);
                                                destroyedBlocks.add(worldPos);
                                            }
                                        }
                                        // Detect pebblit boulders and set them to force spawn
                                        BlockEntity pebblitBoulder = level.getBlockEntity(worldPos);
                                        if(pebblitBoulder instanceof StonePebblitBoulderBlockEntity pebblitBoulderBlockEntity){
                                            COTWCommon.debug(Constants.DEBUG_STONE_TALUS_BOULDER, "Forcing stone pebblit boulder {} at {} to spawn its pebblit", pebblitBoulderBlockEntity, worldPos);
                                            pebblitBoulderBlockEntity.forceSpawnPebblit(serverLevel);
                                        }
                                    }
                                    COTWCommon.debug(Constants.DEBUG_STONE_TALUS_BOULDER, "Destroyed {} blocks that comprised the boulder at {}", destroyedBlocks.size(), boundingBox.getCenter());
                                }
                            }
                        }
                    }
                }

                // Spawn the talus
                if(blockEntity.stoneTalusBoulderSpawns != null){
                    Optional<Holder<EntityType<?>>> randomTalusType = BuiltInRegistries.ENTITY_TYPE.getTag(blockEntity.stoneTalusBoulderSpawns).flatMap((entityTypeNamed) -> entityTypeNamed.getRandomElement(level.getRandom()));
                    randomTalusType.ifPresent(talusType -> {
                        COTWCommon.debug(Constants.DEBUG_STONE_TALUS_BOULDER, "Attempting to spawn {} at stone talus boulder at {}", talusType, blockPos);
                        Entity spawned = talusType.value().spawn(serverLevel, blockPos, MobSpawnType.STRUCTURE);
                        if(spawned != null){
                            COTWCommon.debug(Constants.DEBUG_STONE_TALUS_BOULDER, "Spawned {} at stone talus boulder at {}", spawned, blockPos);
                            breakOutOfBlocks(serverLevel, blockPos, spawned);
                        }

                    });
                }

                // Mark as having destroyed blocks, and remove ourselves (cleanup)
                blockEntity.destroyedBlocks = true;
                level.removeBlock(blockPos, false);
            }
        }

    }

    /**
     * Destroys any breakable blocks the freshly spawned entity would overlap once standing (such as blocks a player placed
     * around the boulder), so it doesn't start out stuck. Unbreakable blocks are left alone, and the mobGriefing rule is respected.
     */
    private static void breakOutOfBlocks(ServerLevel level, BlockPos boulderPos, Entity spawned) {
        if (!Services.PLATFORM.canEntityGrief(level, spawned)) {
            return;
        }
        // Use the standing size, not the current hitbox: a Talus spawned by a boulder starts asleep with a much shorter
        // hitbox, then stands up to full height when it wakes
        EntityDimensions standing = spawned.getType().getDimensions();
        if (spawned instanceof LivingEntity living) {
            standing = standing.scale(living.getScale());
        }
        AABB box = standing.makeBoundingBox(spawned.position()).deflate(1.0E-7D);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            if (pos.equals(boulderPos)) {
                continue; // The boulder removes itself once spawning is done
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir()
                    || state.getDestroySpeed(level, pos) < 0.0F
                    || state.is(BlockTags.WITHER_IMMUNE)
                    || state.getCollisionShape(level, pos).isEmpty()) {
                continue;
            }
            level.destroyBlock(pos, true, spawned);
        }
    }
}
