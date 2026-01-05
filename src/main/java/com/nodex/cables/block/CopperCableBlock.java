package com.nodex.cables.block;

import com.mojang.serialization.MapCodec;
import com.nodex.cables.block.entity.CopperCableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class CopperCableBlock extends BaseEntityBlock {
  // Propriedades de conexão
  public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
  public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
  public static final BooleanProperty EAST = BlockStateProperties.EAST;
  public static final BooleanProperty WEST = BlockStateProperties.WEST;
  public static final BooleanProperty UP = BlockStateProperties.UP;
  public static final BooleanProperty DOWN = BlockStateProperties.DOWN;

  // VoxelShapes (Colisão)
  private static final VoxelShape CORE_SHAPE = Block.box(6, 6, 6, 10, 10, 10);
  private static final VoxelShape UP_SHAPE = Block.box(6, 10, 6, 10, 16, 10);
  private static final VoxelShape DOWN_SHAPE = Block.box(6, 0, 6, 10, 6, 10);
  private static final VoxelShape NORTH_SHAPE = Block.box(6, 6, 0, 10, 10, 6);
  private static final VoxelShape SOUTH_SHAPE = Block.box(6, 6, 10, 10, 10, 16);
  private static final VoxelShape EAST_SHAPE = Block.box(10, 6, 6, 16, 10, 10);
  private static final VoxelShape WEST_SHAPE = Block.box(0, 6, 6, 6, 10, 10);

  private final Map<BlockState, VoxelShape> shapeCache = new HashMap<>();
  public static final MapCodec<CopperCableBlock> CODEC = simpleCodec(CopperCableBlock::new);

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

  public CopperCableBlock(Properties properties) {
    super(properties.noOcclusion());
    this.registerDefaultState(this.stateDefinition.any()
            .setValue(NORTH, false).setValue(SOUTH, false)
            .setValue(EAST, false).setValue(WEST, false)
            .setValue(UP, false).setValue(DOWN, false));
  }

  // --- Lógica de Conexão ---

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return this.updateConnections(context.getLevel(), context.getClickedPos());
  }

  @Override
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
    return this.updateConnections(level, pos);
  }

  private BlockState updateConnections(LevelAccessor level, BlockPos pos) {
    return this.defaultBlockState()
            .setValue(NORTH, canConnect(level, pos.north(), Direction.SOUTH))
            .setValue(SOUTH, canConnect(level, pos.south(), Direction.NORTH))
            .setValue(EAST, canConnect(level, pos.east(), Direction.WEST))
            .setValue(WEST, canConnect(level, pos.west(), Direction.EAST))
            .setValue(UP, canConnect(level, pos.above(), Direction.DOWN))
            .setValue(DOWN, canConnect(level, pos.below(), Direction.UP));
  }

  private boolean canConnect(LevelAccessor level, BlockPos neighborPos, Direction side) {
    if (level.getBlockState(neighborPos).getBlock() instanceof CopperCableBlock) return true;
    if (level instanceof Level fullLevel) {
      return fullLevel.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, side) != null;
    }
    return false;
  }

  // --- Geometria e Luz ---

  @Override
  public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
    return shapeCache.computeIfAbsent(state, this::calculateShape);
  }

  private VoxelShape calculateShape(BlockState state) {
    VoxelShape shape = CORE_SHAPE;
    if (state.getValue(NORTH)) shape = Shapes.or(shape, NORTH_SHAPE);
    if (state.getValue(SOUTH)) shape = Shapes.or(shape, SOUTH_SHAPE);
    if (state.getValue(EAST))  shape = Shapes.or(shape, EAST_SHAPE);
    if (state.getValue(WEST))  shape = Shapes.or(shape, WEST_SHAPE);
    if (state.getValue(UP))    shape = Shapes.or(shape, UP_SHAPE);
    if (state.getValue(DOWN))  shape = Shapes.or(shape, DOWN_SHAPE);
    return shape;
  }

  @Override
  public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) { return true; }

  @Override
  public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) { return 0; }

  @Override
  public boolean useShapeForLightOcclusion(BlockState state) { return true; }

  // --- Configurações da Block Entity ---

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(NORTH, SOUTH, EAST, WEST, UP, DOWN);
  }

  @Override
  public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new CopperCableBlockEntity(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
    return level.isClientSide ? null : createTickerHelper(type, com.nodex.cables.registry.BlockRegistry.COPPER_CABLE_ENTITY.get(), CopperCableBlockEntity::tick);
  }

  @Override
  protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
    if (!level.isClientSide) {
      if (level.getBlockEntity(pos) instanceof CopperCableBlockEntity be) {
        // 1. Cast explícito para MenuProvider
        // 2. Declaração explícita do RegistryFriendlyByteBuf
        player.openMenu((net.minecraft.world.MenuProvider) be, (net.minecraft.network.RegistryFriendlyByteBuf buffer) -> {
          buffer.writeBlockPos(pos);
        });
      }
    }
    return InteractionResult.SUCCESS;
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
    if (!state.is(newState.getBlock())) {
      if (level.getBlockEntity(pos) instanceof CopperCableBlockEntity be) {
        // Loop para dropar todos os slots (importante para entrada/saída simultânea)
        for (int i = 0; i < be.inventory.getSlots(); i++) {
          Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), be.inventory.getStackInSlot(i));
        }
      }
      super.onRemove(state, level, pos, newState, isMoving);
    }
  }

  public enum ConnectionMode {
    IN_OUT,  // Entrada e Saída
    INPUT,   // Somente Puxa (Extração)
    OUTPUT,  // Somente Insere (Inserção)
    DISABLED // Não faz nada
  }

  public static BooleanProperty getPropertyForDirection(Direction direction) {
    return switch (direction) {
      case NORTH -> NORTH;
      case SOUTH -> SOUTH;
      case EAST -> EAST;
      case WEST -> WEST;
      case UP -> UP;
      case DOWN -> DOWN;
    };
  }
}