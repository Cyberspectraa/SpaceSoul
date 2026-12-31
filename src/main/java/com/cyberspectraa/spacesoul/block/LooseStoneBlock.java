package com.cyberspectraa.spacesoul.block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;

/** Collectible surface scatter; non-solid and cannot support other blocks. */
public final class LooseStoneBlock extends Block {
    private final boolean large;
    public LooseStoneBlock(boolean large){super(BlockBehaviour.Properties.of().strength(.15f).sound(SoundType.STONE).noCollission().noOcclusion());this.large=large;}
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext ctx){return large?box(1,0,1,15,8,15):box(1,0,1,15,3,15);}
    @Override public boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){
        BlockPos below=pos.below();return level.getFluidState(below).isEmpty()&&level.getBlockState(below).isFaceSturdy(level,below,Direction.UP);
    }
    @Override public BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos other){
        return direction==Direction.DOWN&&!canSurvive(state,level,pos)?Blocks.AIR.defaultBlockState():super.updateShape(state,direction,neighbor,level,pos,other);
    }
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(!player.getItemInHand(hand).isEmpty()||!player.mayBuild()||!level.mayInteract(player,pos))return InteractionResult.PASS;
        // Go through vanilla/Forge's ordinary player break path, including claim hooks.
        if(player instanceof net.minecraft.server.level.ServerPlayer server)return server.gameMode.destroyBlock(pos)?InteractionResult.SUCCESS:InteractionResult.FAIL;
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
