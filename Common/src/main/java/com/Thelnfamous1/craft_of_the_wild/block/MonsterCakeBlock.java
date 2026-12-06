package com.Thelnfamous1.craft_of_the_wild.block;

import com.Thelnfamous1.craft_of_the_wild.init.ItemInit;
import com.Thelnfamous1.craft_of_the_wild.recipe.PotionInfusionRecipe;
import com.Thelnfamous1.craft_of_the_wild.util.COTWTags;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MonsterCakeBlock extends BaseEntityBlock{
    public static final int MAX_BITES = 3;
    public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, MAX_BITES);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /**
     * Shapes are authored facing north (the side bites are taken from), then rotated clockwise for the other facings.
     */
    protected static final VoxelShape[] SHAPE_BY_BITE = Util.make(new VoxelShape[MAX_BITES + 1], voxelShapes -> {
        voxelShapes[0] = makeShape0();
        voxelShapes[1] = makeShape1();
        voxelShapes[2] = makeShape2();
        voxelShapes[3] = makeShape3();
    });
    protected static final Map<Direction, VoxelShape[]> SHAPES_BY_FACING = Util.make(new EnumMap<>(Direction.class), map -> {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape[] shapes = new VoxelShape[SHAPE_BY_BITE.length];
            for (int bites = 0; bites < shapes.length; bites++) {
                shapes[bites] = rotateShape(SHAPE_BY_BITE[bites], facing);
            }
            map.put(facing, shapes);
        }
    });
    public static final int CAKE_NUTRITION = 4;
    public static final float CAKE_SATURATION = 0.1F;

    public MonsterCakeBlock(Properties $$0) {
        super($$0);
        this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0).setValue(FACING, Direction.NORTH));
    }

    /**
     * Rotates a north-facing shape about the block's vertical center axis to face the given direction.
     */
    private static VoxelShape rotateShape(VoxelShape northShape, Direction facing) {
        int quarterTurns = Math.floorMod(facing.get2DDataValue() - Direction.NORTH.get2DDataValue(), 4);
        VoxelShape shape = northShape;
        for (int i = 0; i < quarterTurns; i++) {
            VoxelShape[] rotated = {Shapes.empty()};
            // 90 degrees clockwise seen from above: (x, z) -> (1 - z, x), so north becomes east
            shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                    rotated[0] = Shapes.or(rotated[0], Shapes.box(1 - maxZ, minY, minX, 1 - minZ, maxY, maxX)));
            shape = rotated[0];
        }
        return shape;
    }

    public static VoxelShape makeShape0(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.0625, 0, 0.0625, 0.9375, 0.9375, 0.9375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.9375, 0.625, 0.3125, 1.1875, 0.875, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(1.0625, 0.875, 0.3125, 1.1875, 1.25, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(1, 1.1875, 0.3125, 1.0625, 1.25, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(-0.0625, 1.1875, 0.3125, 0, 1.25, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(-0.1875, 0.875, 0.3125, -0.0625, 1.25, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(-0.1875, 0.625, 0.3125, 0.0625, 0.875, 0.5625), BooleanOp.OR);

        return shape;
    }

    public static VoxelShape makeShape1(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.5, 0, 0.0625, 0.9375, 0.9375, 0.9375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.0625, 0, 0.5, 0.5, 0.9375, 0.9375), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(1, 1.1875, 0.3125, 1.0625, 1.25, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(0.9375, 0.625, 0.3125, 1.1875, 0.875, 0.5625), BooleanOp.OR);
        shape = Shapes.join(shape, Shapes.box(1.0625, 0.875, 0.3125, 1.1875, 1.25, 0.5625), BooleanOp.OR);

        return shape;
    }

    public static VoxelShape makeShape2(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.0625, 0, 0.375, 0.9375, 0.9375, 0.9375), BooleanOp.OR);

        return shape;
    }

    public static VoxelShape makeShape3(){
        VoxelShape shape = Shapes.empty();
        shape = Shapes.join(shape, Shapes.box(0.4375, 0, 0.4375, 0.9375, 0.9375, 0.9375), BooleanOp.OR);

        return shape;
    }

    @Override
    public VoxelShape getShape(BlockState $$0, BlockGetter $$1, BlockPos $$2, CollisionContext $$3) {
        return MonsterCakeBlock.SHAPES_BY_FACING.get($$0.getValue(FACING))[$$0.getValue(BITES)];
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // The bitten side faces the player who placed the cake
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public InteractionResult use(BlockState $$0, Level $$1, BlockPos $$2, Player $$3, InteractionHand $$4, BlockHitResult $$5) {
        ItemStack $$6 = $$3.getItemInHand($$4);

        if ($$6.is(COTWTags.SLICES_MONSTER_CAKE)) {
            if (!$$1.isClientSide) {
                MonsterCakeBlock.cutSlice($$1, $$2, $$0, $$3);
            }
            return InteractionResult.sidedSuccess($$1.isClientSide);
        }

        if ($$1.isClientSide) {
            if (MonsterCakeBlock.eat($$1, $$2, $$0, $$3).consumesAction()) {
                return InteractionResult.SUCCESS;
            }

            if ($$6.isEmpty()) {
                return InteractionResult.CONSUME;
            }
        }

        return MonsterCakeBlock.eat($$1, $$2, $$0, $$3);
    }

    protected static InteractionResult eat(Level $$0, BlockPos $$1, BlockState $$2, Player $$3) {
        if (!$$3.canEat(false)) {
            return InteractionResult.PASS;
        } else {
            $$3.awardStat(Stats.EAT_CAKE_SLICE);
            $$3.getFoodData().eat(CAKE_NUTRITION, CAKE_SATURATION);
            if($$0.getBlockEntity($$1) instanceof MonsterCakeBlockEntity monsterCakeBlockEntity){
                monsterCakeBlockEntity.applyPotionEffects($$0, $$3);
            }
            $$0.gameEvent($$3, GameEvent.EAT, $$1);
            MonsterCakeBlock.removeBite($$0, $$1, $$2, $$3);

            return InteractionResult.SUCCESS;
        }
    }

    /**
     * Cuts one bite off the cake as a slice item that keeps the cake's infused potion, like Farmer's Delight does for vanilla cake.
     */
    protected static void cutSlice(Level level, BlockPos pos, BlockState state, Player player) {
        ItemStack slice = new ItemStack(ItemInit.MONSTER_CAKE_SLICE.get());
        if (level.getBlockEntity(pos) instanceof MonsterCakeBlockEntity monsterCakeBlockEntity) {
            PotionInfusionRecipe.setInfusedPotion(slice, monsterCakeBlockEntity.getPotion());
        }
        Block.popResourceFromFace(level, pos, state.getValue(FACING), slice);
        level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8F, 0.8F);
        MonsterCakeBlock.removeBite(level, pos, state, player);
    }

    private static void removeBite(Level level, BlockPos pos, BlockState state, Player player) {
        int bites = state.getValue(BITES);
        if (bites < MAX_BITES) {
            level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
        } else {
            level.removeBlock(pos, false);
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        }
    }

    @Override
    public BlockState updateShape(BlockState $$0, Direction $$1, BlockState $$2, LevelAccessor $$3, BlockPos $$4, BlockPos $$5) {
        return $$1 == Direction.DOWN && !$$0.canSurvive($$3, $$4) ? Blocks.AIR.defaultBlockState() : super.updateShape($$0, $$1, $$2, $$3, $$4, $$5);
    }

    @Override
    public boolean canSurvive(BlockState $$0, LevelReader $$1, BlockPos $$2) {
        return $$1.getBlockState($$2.below()).isSolid();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> $$0) {
        $$0.add(BITES, FACING);
    }

    @Override
    public int getAnalogOutputSignal(BlockState $$0, Level $$1, BlockPos $$2) {
        return getOutputSignal($$0.getValue(BITES));
    }

    public static int getOutputSignal(int $$0) {
        return (7 - $$0) * 2;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState $$0) {
        return true;
    }

    @Override
    public boolean isPathfindable(BlockState $$0, BlockGetter $$1, BlockPos $$2, PathComputationType $$3) {
        return false;
    }

    @Override
    public RenderShape getRenderShape(BlockState $$0) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new MonsterCakeBlockEntity(blockPos, blockState);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);

            if (be instanceof MonsterCakeBlockEntity potionBE) {
                CompoundTag blockEntityData = BlockItem.getBlockEntityData(stack);
                if(blockEntityData == null){
                    blockEntityData = new CompoundTag();
                }
                if(!PotionInfusionRecipe.hasInfusedPotion(blockEntityData) && PotionInfusionRecipe.hasInfusedPotion(stack)){
                    PotionInfusionRecipe.setInfusedPotion(blockEntityData, PotionInfusionRecipe.getInfusedPotion(stack));
                    BlockItem.setBlockEntityData(stack, be.getType(), blockEntityData);
                }
                potionBE.load(blockEntityData);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack $$0, @Nullable BlockGetter $$1, List<Component> $$2, TooltipFlag $$3) {
        CompoundTag dataContainingInfusedPotion = PotionInfusionRecipe.hasInfusedPotion($$0) ? $$0.getTag() : BlockItem.getBlockEntityData($$0);
        PotionUtils.addPotionTooltip(PotionInfusionRecipe.getAllInfusedEffects(dataContainingInfusedPotion), $$2, 1.0F);

    }
}
