package com.cyberspectraa.spacesoul.flight;

import net.minecraft.server.level.ServerPlayer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Narrow adapter to the bundled Viltrumite Flight 1.7.0 player interface. */
final class ViltrumiteBridge {
    private static final Class<?> PLAYER=type("dev.baranhan.viltrumiteflight.util.ViltrumiteFlightPlayer");
    private static final Class<?> STATE=type("dev.baranhan.viltrumiteflight.util.FlightState");
    private static final Method GET_STATE=method("getFlightState");
    private static final Method SET_STATE=method("setFlightState",STATE);
    private static final Method STOP=method("stopFlight");
    private static final Method GET_SPEED=method("getMaxFlightSpeed");
    private static final Method SET_SPEED=method("setMaxFlightSpeed",float.class);
    private static final Method TAKEOFF=method("setTakeoffTicks",int.class);
    private static final Object HOVER=constant("HOVER");
    private static final Class<?> CONFIG=type("dev.baranhan.viltrumiteflight.config.ViltrumiteConfig");
    private static final Field INSTANCE=field(CONFIG,"INSTANCE");
    private static final Field BREAK_TAKEOFF=field(CONFIG,"breakBlocksOnTakeoff");
    private ViltrumiteBridge(){}

    static boolean active(ServerPlayer player){return !((Enum<?>)invoke(GET_STATE,player)).name().equals("NONE");}
    static void hover(ServerPlayer player){
        stop(player);
        invoke(SET_STATE,player,HOVER);
        player.getAbilities().flying=true;
        player.onUpdateAbilities();
    }
    static void stop(ServerPlayer player){
        if(active(player))invoke(STOP,player);
        invoke(TAKEOFF,player,0);
    }
    static float speed(ServerPlayer player){return (Float)invoke(GET_SPEED,player);}
    static void speed(ServerPlayer player,float speed){if(speed(player)!=speed)invoke(SET_SPEED,player,speed);}
    static boolean takeoffDamage(boolean value){
        try{
            Object config=INSTANCE.get(null);
            boolean previous=BREAK_TAKEOFF.getBoolean(config);
            BREAK_TAKEOFF.setBoolean(config,value);
            return previous;
        }catch(ReflectiveOperationException e){throw failure(e);}
    }
    private static Class<?> type(String name){
        try{return Class.forName(name);}
        catch(ReflectiveOperationException e){throw failure(e);}
    }
    private static Field field(Class<?> type,String name){
        try{return type.getField(name);}
        catch(ReflectiveOperationException e){throw failure(e);}
    }
    private static Method method(String name,Class<?>... args){
        try{return PLAYER.getMethod(name,args);}
        catch(ReflectiveOperationException e){throw failure(e);}
    }
    private static Object constant(String name){
        try{return STATE.getField(name).get(null);}
        catch(ReflectiveOperationException e){throw failure(e);}
    }
    private static Object invoke(Method method,ServerPlayer player,Object... args){
        if(!PLAYER.isInstance(player))throw new IllegalStateException("Viltrumite Flight player mixin missing");
        try{return method.invoke(player,args);}
        catch(ReflectiveOperationException e){throw failure(e);}
    }
    private static IllegalStateException failure(Exception e){
        return new IllegalStateException("SpaceSoul requires the Viltrumite Flight 1.7.0 interface",e);
    }
}
