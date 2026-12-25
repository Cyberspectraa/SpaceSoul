package com.cyberspectraa.spacesoul.worldgen;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

/** Analytic bowl/rim landforms evaluated across chunk boundaries; no world edits after generation. */
public record ImpactDensity(int salt,int spacing,double strength) implements DensityFunction {
    public static final Codec<ImpactDensity> CODEC=RecordCodecBuilder.create(i->i.group(
        Codec.INT.fieldOf("salt").forGetter(ImpactDensity::salt),
        Codec.intRange(64,2048).fieldOf("spacing").forGetter(ImpactDensity::spacing),
        Codec.doubleRange(0,2).fieldOf("strength").forGetter(ImpactDensity::strength)
    ).apply(i,ImpactDensity::new));
    private static final KeyDispatchDataCodec<ImpactDensity> KEY=KeyDispatchDataCodec.of(CODEC);
    private static double random(long x,long z,int salt){
        long v=x*341873128712L+z*132897987541L+salt*0x9e3779b97f4a7c15L;
        v=(v^(v>>>30))*0xbf58476d1ce4e5b9L;
        v=(v^(v>>>27))*0x94d049bb133111ebL;
        return ((v^(v>>>31))>>>11)*0x1.0p-53;
    }
    private static double smooth(double t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
    @Override public double compute(FunctionContext c){
        int x=c.blockX(),z=c.blockZ(),cx=Math.floorDiv(x,spacing),cz=Math.floorDiv(z,spacing);
        double bowl=0,rim=0;
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
            long gx=cx+dx,gz=cz+dz;
            if(random(gx,gz,salt+11)<.28)continue;
            double px=(gx+.16+.68*random(gx,gz,salt+13))*spacing;
            double pz=(gz+.16+.68*random(gx,gz,salt+17))*spacing;
            double radius=spacing*(.10+.28*random(gx,gz,salt+19));
            double r=Math.hypot(x-px,z-pz)/radius;
            if(r>1.24)continue;
            double weight=.35+.65*random(gx,gz,salt+23);
            bowl=Math.min(bowl,-weight*(1-smooth(r/.92)));
            rim=Math.max(rim,weight*.27*Math.max(0,1-Math.abs(r-1)/.24));
        }
        return strength*(bowl+rim);
    }
    @Override public void fillArray(double[] values,ContextProvider provider){provider.fillAllDirectly(values,this);}
    @Override public DensityFunction mapAll(Visitor visitor){return visitor.apply(this);}
    @Override public double minValue(){return -strength;}
    @Override public double maxValue(){return strength*.27;}
    @Override public KeyDispatchDataCodec<? extends DensityFunction> codec(){return KEY;}
}
