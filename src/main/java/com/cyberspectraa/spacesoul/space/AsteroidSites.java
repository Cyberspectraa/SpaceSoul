package com.cyberspectraa.spacesoul.space;
import com.cyberspectraa.spacesoul.block.LunarBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import java.util.Random;

/** Shared fixed local chunks; the orbital offset moves instead of the actual blocks.
 * Sites are generated once per world. Mining and player changes persist in ordinary chunks.
 */
public final class AsteroidSites extends SavedData {
    private int generated;
    public static Vec3 anchor(MinorBodies body){return new Vec3(-65536.0*(1+body.ordinal())+.5,128.5,-65536.0+.5);}
    private static AsteroidSites load(CompoundTag n){var s=new AsteroidSites();s.generated=n.getInt("generated");return s;}
    @Override public CompoundTag save(CompoundTag n){n.putInt("generated",generated);return n;}
    public static void prepare(ServerLevel level,MinorBodies body){
        if(!body.mineable())return;
        AsteroidSites sites=level.getDataStorage().computeIfAbsent(AsteroidSites::load,AsteroidSites::new,"spacesoul_asteroids");
        int mask=1<<body.ordinal();if((sites.generated&mask)!=0)return;
        BlockPos center=BlockPos.containing(anchor(body));int h=body.half;
        Random random=new Random(level.getSeed()^((long)body.ordinal()*0x9e3779b97f4a7c15L));
        for(int x=-h;x<=h;x++)for(int z=-h;z<=h;z++)for(int y=-h;y<=h;y++){
            double shape=Math.pow(Math.abs(x)/(double)h,4)+Math.pow(Math.abs(y)/(h*.83),4)+Math.pow(Math.abs(z)/(h*.91),4);
            if(shape>1+random.nextDouble()*.15)continue;
            BlockPos pos=center.offset(x,y,z);if(!level.getBlockState(pos).isAir())continue;
            double ore=random.nextDouble();
            BlockState state=switch(body){
                case CARBON -> ore<.025?Blocks.COAL_ORE.defaultBlockState():ore<.10?LunarBlocks.BRECCIA.get().defaultBlockState():LunarBlocks.STONE.get().defaultBlockState();
                case METAL -> ore<.022?LunarBlocks.LUNAR_ILMENITE_ORE.get().defaultBlockState():ore<.09?LunarBlocks.MARTIAN_IRON_ORE.get().defaultBlockState():LunarBlocks.MERCURIAN_METALLIC_ROCK.get().defaultBlockState();
                case ICE -> ore<.035?Blocks.BLUE_ICE.defaultBlockState():ore<.10?Blocks.PACKED_ICE.defaultBlockState():LunarBlocks.ENCELADAN_ICE.get().defaultBlockState();
                default -> Blocks.STONE.defaultBlockState();
            };
            level.setBlock(pos,state,2);
        }
        sites.generated|=mask;sites.setDirty();
    }
    public AsteroidSites(){}
}
