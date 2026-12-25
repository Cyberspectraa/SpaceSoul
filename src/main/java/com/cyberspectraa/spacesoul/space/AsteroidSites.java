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
    private final java.util.BitSet fields=new java.util.BitSet(BeltLayout.COUNT);
    public static Vec3 anchor(MinorBodies body){return new Vec3(-65536.0*(1+body.ordinal())+.5,128.5,-65536.0+.5);}
    private static AsteroidSites load(CompoundTag n){var s=new AsteroidSites();s.generated=n.getInt("generated");s.fields.or(java.util.BitSet.valueOf(n.getLongArray("beltFields")));if((s.generated&(1<<MinorBodies.BELT.ordinal()))!=0)s.fields.set(BeltLayout.LEGACY);return s;}
    @Override public CompoundTag save(CompoundTag n){n.putInt("generated",generated);n.putLongArray("beltFields",fields.toLongArray());return n;}
    public static void prepare(ServerLevel level,MinorBodies body){
        if(body==MinorBodies.BELT){prepareBelt(level,BeltLayout.LEGACY);return;}
        if(!body.mineable())return;
        AsteroidSites sites=level.getDataStorage().computeIfAbsent(AsteroidSites::load,AsteroidSites::new,"spacesoul_asteroids");
        int mask=1<<body.ordinal();if((sites.generated&mask)!=0)return;
        BlockPos center=BlockPos.containing(anchor(body));
        int h=body.half;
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
    public static Vec3 beltAnchor(int cell){
        if(cell<0||cell>=BeltLayout.COUNT)throw new IllegalArgumentException("belt cell");
        return cell==BeltLayout.LEGACY?anchor(MinorBodies.BELT):new Vec3(-393216.0-cell*65536+.5,128.5,-131072+.5);
    }
    public static int beltCell(Vec3 local){
        if(local.distanceToSqr(beltAnchor(BeltLayout.LEGACY))<512*512)return BeltLayout.LEGACY;
        if(Math.abs(local.z+131072-.5)>=512)return -1;
        int cell=(int)Math.round((-393216+.5-local.x)/65536);
        return cell>=0&&cell<BeltLayout.COUNT&&cell!=BeltLayout.LEGACY&&local.distanceToSqr(beltAnchor(cell))<512*512?cell:-1;
    }
    public static void prepareBelt(ServerLevel level,int cell){
        if(cell<0||cell>=BeltLayout.COUNT)return;
        AsteroidSites sites=level.getDataStorage().computeIfAbsent(AsteroidSites::load,AsteroidSites::new,"spacesoul_asteroids");
        if(sites.fields.get(cell))return;
        prepareField(level,BlockPos.containing(beltAnchor(cell)),cell);
        sites.fields.set(cell);sites.setDirty();
    }
    private static void prepareField(ServerLevel level,BlockPos center,int cell){
        Random random=new Random(level.getSeed()^0x5a17be17L^(cell==BeltLayout.LEGACY?0:cell*0x9e3779b97f4a7c15L));
        // Stable, separated clusters with a clear central arrival lane. No giant solid platform.
        for(int i=0;i<9;i++){
            double angle=i*2*Math.PI/9+.12*random.nextDouble();
            int radius=45+random.nextInt(53),h=5+random.nextInt(5);
            BlockPos c=center.offset((int)Math.round(Math.cos(angle)*radius),random.nextInt(39)-19,(int)Math.round(Math.sin(angle)*radius));
            generateRock(level,c,h,i%3,random);
        }
        // A small guaranteed mining target close to the safe arrival point.
        generateRock(level,center.offset(22,0,0),5,1,random);
    }
    private static void generateRock(ServerLevel level,BlockPos center,int h,int kind,Random random){
        for(int x=-h;x<=h;x++)for(int z=-h;z<=h;z++)for(int y=-h;y<=h;y++){
            double shape=Math.pow(Math.abs(x)/(double)h,4)+Math.pow(Math.abs(y)/(h*.76),4)+Math.pow(Math.abs(z)/(h*.91),4);
            if(shape>1+random.nextDouble()*.12)continue;
            BlockPos pos=center.offset(x,y,z);if(!level.getBlockState(pos).isAir())continue;
            double ore=random.nextDouble();
            BlockState state=switch(kind){
                case 0 -> ore<.035?Blocks.COAL_ORE.defaultBlockState():ore<.13?LunarBlocks.BRECCIA.get().defaultBlockState():LunarBlocks.STONE.get().defaultBlockState();
                case 1 -> ore<.04?LunarBlocks.LUNAR_ILMENITE_ORE.get().defaultBlockState():ore<.14?LunarBlocks.MARTIAN_IRON_ORE.get().defaultBlockState():LunarBlocks.MERCURIAN_METALLIC_ROCK.get().defaultBlockState();
                default -> ore<.06?Blocks.BLUE_ICE.defaultBlockState():ore<.20?Blocks.PACKED_ICE.defaultBlockState():LunarBlocks.ENCELADAN_ICE.get().defaultBlockState();
            };
            level.setBlock(pos,state,2);
        }
    }
    public AsteroidSites(){}
}
