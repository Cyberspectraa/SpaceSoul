package com.cyberspectraa.spacesoul.ship;
import java.util.UUID;
/** Optional bridge. No voice-chat types in the ordinary mod's class-loading path. */
public interface ShipRadio {
    boolean connected(UUID id);
    boolean begin(UUID first,UUID second);
    void end(UUID player);
    int activity(UUID player);
    ShipRadio NONE=new ShipRadio(){
        public boolean connected(UUID id){return false;}
        public boolean begin(UUID a,UUID b){return false;}
        public void end(UUID p){}
        public int activity(UUID p){return 0;}
    };
}
