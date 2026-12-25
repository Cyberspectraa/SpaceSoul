package com.cyberspectraa.spacesoul.space;
/** Relative expedition risk, not a promise of breathable air or simulated physical conditions. */
public final class WorldHazards {
    public enum Risk {
        LOW("Low",0x69b95b,"I"), HIGH("Hazardous",0xe4a044,"II"), EXTREME("Extreme",0xd85a50,"III");
        public final String label,mark;public final int color;
        Risk(String label,int color,String mark){this.label=label;this.color=color;this.mark=mark;}
    }
    public record Profile(Risk risk,String reason,Event event){}
    public enum Event {
        NONE("Clear",0,0), IMPACTS("Micrometeoroids",0x9d968c,500), SOLAR("Solar radiation alert",0xffbf79,420),
        DUST("Dust storm",0xb97650,1400), HAZE("Dense acid-cloud haze",0xc5a060,1200),
        VOLCANIC("Volcanic plume activity",0x98806b,720), ICE("Ice plume activity",0xc9e4eb,620),
        NITROGEN("Nitrogen geyser activity",0xb7b6c9,620), METHANE("Methane showers",0xbc9b62,1000),
        FROST("Surface frost activity",0xc5ced8,800), GIANT_STORM("Giant storm",0xb9ac9c,1800);
        public final String label;public final int color,duration;
        Event(String label,int color,int duration){this.label=label;this.color=color;this.duration=duration;}
    }
    public static Profile of(String id){
        return switch(id){
            case "earth" -> new Profile(Risk.LOW,"Breathable atmosphere",Event.NONE);
            case "sun" -> new Profile(Risk.EXTREME,"Extreme heat and radiation",Event.SOLAR);
            case "venus" -> new Profile(Risk.EXTREME,"Heat, pressure and acid clouds",Event.HAZE);
            case "mercury" -> new Profile(Risk.EXTREME,"Vacuum and temperature extremes",Event.SOLAR);
            case "io" -> new Profile(Risk.EXTREME,"Volcanism and radiation",Event.VOLCANIC);
            case "europa" -> new Profile(Risk.EXTREME,"Radiation and ice",Event.ICE);
            case "jupiter","saturn","uranus","neptune" -> new Profile(Risk.EXTREME,"No solid surface; pressure and winds",Event.GIANT_STORM);
            case "mars" -> new Profile(Risk.HIGH,"Thin air and dust storms",Event.DUST);
            case "titan" -> new Profile(Risk.HIGH,"Cold methane weather",Event.METHANE);
            case "enceladus" -> new Profile(Risk.HIGH,"Vacuum and icy plumes",Event.ICE);
            case "triton" -> new Profile(Risk.HIGH,"Extreme cold and geysers",Event.NITROGEN);
            case "pluto" -> new Profile(Risk.HIGH,"Extreme cold and frost",Event.FROST);
            case "moon" -> new Profile(Risk.HIGH,"Vacuum and meteoroids",Event.IMPACTS);
            case "phobos","deimos" -> new Profile(Risk.HIGH,"Microgravity and impacts",Event.IMPACTS);
            case "ganymede" -> new Profile(Risk.HIGH,"Cold, vacuum and radiation",Event.IMPACTS);
            case "callisto" -> new Profile(Risk.HIGH,"Vacuum and cratered terrain",Event.IMPACTS);
            case "space" -> new Profile(Risk.HIGH,"Vacuum and solar radiation",Event.SOLAR);
            default -> new Profile(Risk.HIGH,"Vacuum and impacts",Event.IMPACTS);
        };
    }
    /** Shared deterministic time windows, independent of daylight-cycle setting. */
    public static Event active(String id,long tick){
        Event e=of(id).event();
        if(id.equals("space")&&Math.floorMod(Math.floorDiv(tick,9000),2)==1)e=Event.IMPACTS;
        if(e==Event.NONE)return e;
        long cycle=6000+Math.floorMod(id.hashCode(),3000);
        long shifted=tick+Math.floorMod(id.hashCode()*31L,cycle);
        return Math.floorMod(shifted,cycle)<e.duration?e:Event.NONE;
    }
    private WorldHazards(){}
}
