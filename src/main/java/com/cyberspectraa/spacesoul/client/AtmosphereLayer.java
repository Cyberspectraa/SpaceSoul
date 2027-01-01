package com.cyberspectraa.spacesoul.client;
import com.cyberspectraa.spacesoul.flight.AstroNetwork;
import com.cyberspectraa.spacesoul.item.SuitColours;
import com.cyberspectraa.spacesoul.npc.SuitPalette;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
/** Pose-matched suit overlay and translucent cuboid field; no replacement skin. */
final class AtmosphereLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation SOURCE=new ResourceLocation("spacesoul","textures/entity/human/space_outfit.png");
    private static final ResourceLocation FIELD=new ResourceLocation("spacesoul","generated/atmosphere/field");
    private static final Map<String,ResourceLocation> CACHE=new LinkedHashMap<>(32,.75f,true);
    private static boolean fieldReady;
    private final PlayerModel<AbstractClientPlayer> suit;
    private final ModelPart field;
    private final boolean slim;
    AtmosphereLayer(RenderLayerParent<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> parent,boolean slim){
        super(parent);this.slim=slim;
        suit=new PlayerModel<>(LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(.26f),slim),64,64).bakeRoot(),slim);
        MeshDefinition mesh=new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("field",CubeListBuilder.create().texOffs(0,0).addBox(-4,-8,-4,8,8,8,new CubeDeformation(.65f)),net.minecraft.client.model.geom.PartPose.ZERO);
        field=LayerDefinition.create(mesh,64,32).bakeRoot().getChild("field");
    }
    static void clear(){
        var tm=Minecraft.getInstance().getTextureManager();
        for(var id:CACHE.values())tm.release(id);CACHE.clear();
        if(fieldReady)tm.release(FIELD);fieldReady=false;
    }
    private static ResourceLocation texture(boolean slim,int primary,int accent){
        String key=(slim?"s":"w")+primary+"_"+accent;
        var found=CACHE.get(key);if(found!=null)return found;
        var mc=Minecraft.getInstance();
        try(var in=mc.getResourceManager().getResource(SOURCE).orElseThrow().open();var original=NativeImage.read(in)){
            if(original.getWidth()!=64||original.getHeight()!=64)return null;
            var image=new NativeImage(64,64,true);
            for(int y=0;y<64;y++)for(int x=0;x<64;x++)image.setPixelRGBA(x,y,0);
            for(int y=16;y<64;y++)for(int x=0;x<64;x++)image.setPixelRGBA(x,y,SuitPalette.recolorRgb(original.getPixelRGBA(x,y),SuitColours.RGB[primary],SuitColours.RGB[accent]));
            // Retain all head/hat transparency, and convert individual slim UV faces.
            for(int y=0;y<16;y++)for(int x=0;x<64;x++)image.setPixelRGBA(x,y,0);
            if(!slim)for(int[] uv:new int[][]{{40,16},{40,32},{32,48},{48,48}}){
                int u=uv[0],v=uv[1];
                for(int y=0;y<16;y++)for(int x=0;x<16;x++){
                    int sx=y<4?4+SuitPalette.capSource(Math.max(0,x-4)):SuitPalette.sideSource(x);
                    image.setPixelRGBA(u+x,v+y,y<4&&(x<4||x>=12)?0:SuitPalette.recolorRgb(original.getPixelRGBA(u+sx,v+y),SuitColours.RGB[primary],SuitColours.RGB[accent]));
                }
            }
            var id=new ResourceLocation("spacesoul","generated/atmosphere/"+key);
            mc.getTextureManager().register(id,new DynamicTexture(image));CACHE.put(key,id);
            if(CACHE.size()>32){var it=CACHE.entrySet().iterator();var old=it.next();it.remove();mc.getTextureManager().release(old.getValue());}
            return id;
        }catch(Exception ex){return null;}
    }
    private static void fieldTexture(){
        if(fieldReady)return;
        NativeImage image=new NativeImage(64,32,true);
        // Only the six box UV faces are painted; subtle pixel grid and brighter rim.
        for(int y=0;y<32;y++)for(int x=0;x<64;x++)image.setPixelRGBA(x,y,0);
        for(int[] face:new int[][]{{8,0},{16,0},{0,8},{8,8},{16,8},{24,8}})
            for(int y=0;y<8;y++)for(int x=0;x<8;x++)image.setPixelRGBA(face[0]+x,face[1]+y,((x==0||x==7||y==0||y==7)?0x44:0x0b)<<24|0x00e0c9a0);
        Minecraft.getInstance().getTextureManager().register(FIELD,new DynamicTexture(image));fieldReady=true;
    }
    @Override public void render(PoseStack poses,MultiBufferSource buffers,int light,AbstractClientPlayer player,float limb,float amount,float partial,float age,float yaw,float pitch){
        var state=AstroNetwork.suit(player.getUUID());
        if(!state.active()||player.isInvisible())return;
        var tex=texture(slim,state.primary(),state.accent());if(tex==null)return;
        var model=getParentModel();model.copyPropertiesTo(suit);
        suit.head.copyFrom(model.head);suit.hat.copyFrom(model.hat);
        suit.body.copyFrom(model.body);suit.leftArm.copyFrom(model.leftArm);suit.rightArm.copyFrom(model.rightArm);
        suit.leftLeg.copyFrom(model.leftLeg);suit.rightLeg.copyFrom(model.rightLeg);
        suit.jacket.copyFrom(model.body);suit.leftSleeve.copyFrom(model.leftArm);suit.rightSleeve.copyFrom(model.rightArm);
        suit.leftPants.copyFrom(model.leftLeg);suit.rightPants.copyFrom(model.rightLeg);
        suit.setAllVisible(true);suit.head.visible=false;suit.hat.visible=false;
        if(player.isSpectator())return;
        float progress=AstroNetwork.suitProgress(player.getUUID());
        suit.body.visible=suit.jacket.visible=true;
        suit.leftArm.visible=suit.rightArm.visible=suit.leftSleeve.visible=suit.rightSleeve.visible=progress>.18f;
        suit.leftLeg.visible=suit.rightLeg.visible=suit.leftPants.visible=suit.rightPants.visible=progress>.38f;
        if(!player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).isEmpty())suit.jacket.visible=suit.leftSleeve.visible=suit.rightSleeve.visible=false;
        if(!player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).isEmpty()||!player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).isEmpty())suit.leftPants.visible=suit.rightPants.visible=false;
        suit.renderToBuffer(poses,buffers.getBuffer(progress>=1?RenderType.entityCutoutNoCull(tex):RenderType.entityTranslucent(tex)),light,OverlayTexture.NO_OVERLAY,1,1,1,Math.min(1,.15f+progress*1.5f));
        fieldTexture();field.copyFrom(model.head);
        poses.pushPose();try{field.xScale=field.yScale=field.zScale=.95f+.05f*progress;
            field.render(poses,buffers.getBuffer(RenderType.entityTranslucent(FIELD)),light,OverlayTexture.NO_OVERLAY,1,1,1,Math.max(0,(progress-.3f)/.7f));
        }finally{poses.popPose();}
    }
}
