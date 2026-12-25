package com.cyberspectraa.spacesoul.space;
/** Stable identity separated from metre coordinates; current live system is Sol only. */
public record RegionAddress(String galaxy,String system,String region) {
    public static RegionAddress sol(String region){return new RegionAddress("milky_way","sol",region);}
    public static RegionAddress belt(int cell){
        if(cell<0||cell>=BeltLayout.COUNT)throw new IllegalArgumentException("belt cell");
        return sol("belt/"+cell);
    }
    public String key(){return galaxy+"/"+system+"/"+region;}
}
