package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.npc.PilotAppearance;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import java.io.*;
import java.util.*;
import java.util.zip.*;
/** CyberNpc-compatible layered faces; original muted flight uniforms. */
final class HumanPilotSkins {
    private static final ResourceLocation PACK=new ResourceLocation("spacesoul","appearance/human_layers.b64");
    private static final LinkedHashMap<String,ResourceLocation> CACHE=new LinkedHashMap<>(128,.75f,true);
    private static Map<String,byte[]> layers;
    private static Map<String,byte[]> layers(){
        if(layers!=null)return layers;Map<String,byte[]> data=new HashMap<>();
        try(var input=Minecraft.getInstance().getResourceManager().getResource(PACK).orElseThrow(()->new IOException("Missing skin pack")).open();
            var zip=new ZipInputStream(new ByteArrayInputStream(Base64.getMimeDecoder().decode(input.readNBytes(100000))))){
            ZipEntry entry;while((entry=zip.getNextEntry())!=null&&data.size()<128){
                if(!entry.isDirectory()&&entry.getName().endsWith(".png")){byte[] bytes=zip.readNBytes(65537);if(bytes.length>65536)throw new IOException("Skin layer too large");data.put(entry.getName(),bytes);}
                zip.closeEntry();
            }
        }catch(IOException|RuntimeException e){data.clear();}
        return layers=data;
    }
    private static NativeImage read(String name)throws IOException{
        byte[] bytes=layers().get(name);if(bytes==null)throw new IOException("Missing "+name);
        NativeImage image=NativeImage.read(new ByteArrayInputStream(bytes));
        if(image.getWidth()!=64||image.getHeight()!=64){image.close();throw new IOException("Wrong skin size");}return image;
    }
    private static void blend(NativeImage base,String path)throws IOException{
        try(NativeImage layer=read(path)){for(int y=0;y<64;y++)for(int x=0;x<64;x++)base.blendPixel(x,y,layer.getPixelRGBA(x,y));}
    }
    private static int abgr(int rgb){return 0xff000000|((rgb&255)<<16)|(rgb&0xff00)|((rgb>>16)&255);}
    private static int shade(int rgb,double k){return ((int)(((rgb>>16)&255)*k)<<16)|((int)(((rgb>>8)&255)*k)<<8)|(int)((rgb&255)*k);}
    private static void rect(NativeImage image,int x,int y,int w,int h,int rgb){
        for(int j=y;j<y+h;j++)for(int i=x;i<x+w;i++)image.setPixelRGBA(i,j,abgr(rgb));
    }
    private static void clear(NativeImage image,int x,int y,int w,int h){for(int j=y;j<y+h;j++)for(int i=x;i<x+w;i++)image.setPixelRGBA(i,j,0);}
    private static void box(NativeImage i,int u,int v,int w,int h,int d,int color){
        rect(i,u+d,v,w,d,color);rect(i,u+d+w,v,w,d,shade(color,.7));
        rect(i,u,v+d,d,h,shade(color,.82));rect(i,u+d,v+d,w,h,color);
        rect(i,u+d+w,v+d,d,h,shade(color,.90));rect(i,u+2*d+w,v+d,w,h,shade(color,.77));
    }
    private static NativeImage fallback(PilotAppearance a){
        NativeImage i=new NativeImage(64,64,true);clear(i,0,0,64,64);
        box(i,0,0,8,8,8,a.rgb());int hair=0x49352a;
        rect(i,8,0,8,8,hair);rect(i,8,8,8,2+a.hair()%2,hair);rect(i,0,8,8,3+a.hair()%3,hair);rect(i,16,8,16,4,hair);
        int y=12+a.eyes();rect(i,9,y,2,1,0xe5dacf);rect(i,13,y,2,1,0xe5dacf);rect(i,10,y,1,1,0x403b32);rect(i,13,y,1,1,0x403b32);
        return i;
    }
    private static void fallbackUniform(NativeImage i,PilotAppearance a){
        int suit=new int[]{0x505862,0x65645a,0x46544e}[a.uniform()];int arm=a.slim()?3:4;
        clear(i,0,16,64,48);
        box(i,16,16,8,12,4,suit);box(i,40,16,arm,12,4,suit);box(i,32,48,arm,12,4,suit);
        box(i,0,16,4,12,4,0x41464a);box(i,16,48,4,12,4,0x41464a);
        rect(i,20,20,8,1,0x858276);rect(i,23,21,2,2,0x3e4346);rect(i,25,24,2,1,0xaaa58f);
        rect(i,20,30,8,2,0x30373b);
        for(int[] uv:new int[][]{{40,16},{32,48}}){
            rect(i,uv[0]+4,uv[1]+7,arm,1,0x858276);
            rect(i,uv[0]+4,uv[1]+13,arm,3,a.rgb());
            rect(i,uv[0],uv[1]+13,4,3,shade(a.rgb(),.82));
            rect(i,uv[0]+4+arm,uv[1]+13,4,3,shade(a.rgb(),.9));
            rect(i,uv[0]+8+arm,uv[1]+13,arm,3,shade(a.rgb(),.77));
            rect(i,uv[0]+4+arm,uv[1],arm,4,a.rgb());
        }
        for(int[] uv:new int[][]{{0,16},{16,48}})rect(i,uv[0],uv[1]+13,16,3,0x303437);
    }
    private static final ResourceLocation SUIT=new ResourceLocation("spacesoul","textures/entity/human/space_outfit.png");
    private static void uniform(NativeImage i,PilotAppearance a){
        try(var stream=Minecraft.getInstance().getResourceManager().getResource(SUIT).orElseThrow(()->new IOException("Missing suit")).open();
            var outfit=NativeImage.read(stream)){
            if(outfit.getWidth()!=64||outfit.getHeight()!=64)throw new IOException("Suit must be 64x64");
            clear(i,0,16,64,48);
            for(int y=16;y<64;y++)for(int x=0;x<64;x++)
                i.setPixelRGBA(x,y,com.cyberspectraa.spacesoul.npc.SuitPalette.recolor(outfit.getPixelRGBA(x,y),a.uniform()));
            if(!a.slim())for(int[] uv:new int[][]{{40,16},{40,32},{32,48},{48,48}}){
                int u=uv[0],v=uv[1];
                clear(i,u,v,16,16);
                for(int y=0;y<16;y++)for(int x=0;x<16;x++){
                    if(y<4&&(x<4||x>=12))continue;
                    int sx=y<4?4+com.cyberspectraa.spacesoul.npc.SuitPalette.capSource(x-4):com.cyberspectraa.spacesoul.npc.SuitPalette.sideSource(x);
                    i.setPixelRGBA(u+x,v+y,com.cyberspectraa.spacesoul.npc.SuitPalette.recolor(outfit.getPixelRGBA(u+sx,v+y),a.uniform()));
                }
            }
        }catch(IOException|RuntimeException e){fallbackUniform(i,a);}
    }
    static ResourceLocation texture(UUID id){
        var a=PilotAppearance.of(id);String key=a.key();var found=CACHE.get(key);if(found!=null)return found;
        NativeImage image=null;
        try{image=read(a.base());blend(image,a.eyeLayer());blend(image,a.hairLayer());}
        catch(IOException|RuntimeException e){if(image!=null)image.close();image=fallback(a);}
        uniform(image,a);clear(image,0,0,8,8);
        var mc=Minecraft.getInstance();var resource=new ResourceLocation("spacesoul","generated/pilots/"+key);
        mc.getTextureManager().register(resource,new DynamicTexture(image));CACHE.put(key,resource);
        if(CACHE.size()>128){var iterator=CACHE.entrySet().iterator();var old=iterator.next();iterator.remove();mc.getTextureManager().release(old.getValue());}
        return resource;
    }
    private HumanPilotSkins(){}
}
