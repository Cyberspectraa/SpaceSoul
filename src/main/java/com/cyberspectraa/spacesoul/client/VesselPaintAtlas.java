package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.ship.VesselPaint;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
/** At most one neutral paint atlas per hull. Factory and all protected faces
 * sample the original texture. No per-livery texture or per-frame allocation. */
final class VesselPaintAtlas {
    private static final Map<ResourceLocation,Optional<ResourceLocation>> CACHE=new HashMap<>();
    static ResourceLocation get(ResourceLocation source,List<NomadMesh.Face> faces){
        return CACHE.computeIfAbsent(source,s->build(s,faces)).orElse(null);
    }
    private static Optional<ResourceLocation> build(ResourceLocation source,List<NomadMesh.Face> faces){
        var mc=Minecraft.getInstance();NativeImage image=null;
        try(var in=mc.getResourceManager().getResource(source).orElseThrow().open();var original=NativeImage.read(in)){
            int w=original.getWidth(),h=original.getHeight();
            if(w!=1024||(h!=1024&&h!=2048))throw new IllegalStateException("Unexpected paint atlas size");
            image=new NativeImage(w,h,true);
            for(var face:faces){
                double minU=1,minV=1,maxU=0,maxV=0;
                for(var uv:face.uv()){minU=Math.min(minU,uv.x());minV=Math.min(minV,uv.y());maxU=Math.max(maxU,uv.x());maxV=Math.max(maxV,uv.y());}
                int x0=Math.max(0,(int)Math.floor(minU*w)),x1=Math.min(w-1,(int)Math.floor(maxU*w));
                int y0=Math.max(0,(int)Math.floor(minV*h)),y1=Math.min(h-1,(int)Math.floor(maxV*h));
                for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++)image.setPixelRGBA(x,y,VesselPaint.neutral(original.getPixelRGBA(x,y),face.color()));
            }
            ResourceLocation id=new ResourceLocation("spacesoul","generated/paint/"+source.getPath());
            DynamicTexture texture=new DynamicTexture(image);image=null;
            mc.getTextureManager().register(id,texture);
            return Optional.of(id);
        }catch(Exception e){
            com.mojang.logging.LogUtils.getLogger().warn("SpaceSoul paint atlas unavailable; using factory texture: {}",source,e);
            return Optional.empty();
        }finally{if(image!=null)image.close();}
    }
    static void clear(){
        var manager=Minecraft.getInstance().getTextureManager();
        CACHE.values().forEach(id->id.ifPresent(manager::release));CACHE.clear();
    }
    private VesselPaintAtlas(){}
}
