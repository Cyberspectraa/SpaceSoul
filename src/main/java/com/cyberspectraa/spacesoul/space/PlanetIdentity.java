package com.cyberspectraa.spacesoul.space;

/** Approximate real-world reference values; giant temperatures/pressures are at 1 bar.
 * Game exposure is intentionally balanced rather than a literal simulation. */
public record PlanetIdentity(String type,String air,double pressure,int cold,int hot,String feature,boolean breathable) {
    public static PlanetIdentity of(String id){
        return switch(id){
            case "earth" -> new PlanetIdentity("Rocky planet","Nitrogen / oxygen",1,-20,35,"Oceans and life",true);
            case "moon" -> new PlanetIdentity("Rocky moon","Vacuum",0,-173,127,"Impact basins and lava tubes",false);
            case "mercury" -> new PlanetIdentity("Rocky planet","Near vacuum",0,-180,430,"Scarps and impact basins",false);
            case "venus" -> new PlanetIdentity("Rocky planet","Carbon dioxide",92,460,465,"Volcanic plains",false);
            case "mars" -> new PlanetIdentity("Rocky planet","Carbon dioxide",.006,-125,20,"Canyons and polar ice",false);
            case "jupiter" -> new PlanetIdentity("Gas giant","Hydrogen / helium",1,-110,-110,"Cloud bands and giant storms",false);
            case "saturn" -> new PlanetIdentity("Gas giant","Hydrogen / helium",1,-140,-140,"Rings and cloud bands",false);
            case "uranus" -> new PlanetIdentity("Ice giant","Hydrogen / methane",1,-195,-195,"Cold methane clouds",false);
            case "neptune" -> new PlanetIdentity("Ice giant","Hydrogen / methane",1,-200,-200,"Powerful winds",false);
            case "phobos","deimos" -> new PlanetIdentity("Rocky moon","Vacuum",0,-112,-4,"Small cratered surface",false);
            case "io" -> new PlanetIdentity("Volcanic moon","Trace sulfur dioxide",0,-160,-120,"Sulfur plains and lava",false);
            case "europa" -> new PlanetIdentity("Icy moon","Trace oxygen",0,-220,-160,"Fractured ice crust",false);
            case "ganymede" -> new PlanetIdentity("Icy moon","Trace oxygen",0,-193,-113,"Ice ridges and dark rock",false);
            case "callisto" -> new PlanetIdentity("Icy moon","Trace carbon dioxide",0,-193,-108,"Ancient impact basins",false);
            case "titan" -> new PlanetIdentity("Atmospheric moon","Nitrogen / methane",1.5,-180,-178,"Dunes and hydrocarbon weather",false);
            case "enceladus" -> new PlanetIdentity("Icy moon","Trace water vapour",0,-220,-198,"Ice fissures and plumes",false);
            case "triton" -> new PlanetIdentity("Icy moon","Thin nitrogen",.000014,-235,-233,"Nitrogen frost and geysers",false);
            case "pluto" -> new PlanetIdentity("Dwarf planet","Thin nitrogen",.00001,-240,-218,"Nitrogen ice plains",false);
            case "sun" -> new PlanetIdentity("Star","Plasma",0,5500,5500,"Extreme heat / no landing",false);
            default -> new PlanetIdentity("Deep space","Vacuum",0,-270,-270,"No breathable air",false);
        };
    }
    public int temperature(double sunlight){return (int)Math.round(cold+(hot-cold)*Math.max(0,Math.min(1,sunlight)));}
    public String temperatureLabel(){return cold==hot?cold+" C":cold+" to "+hot+" C";}
    public String pressureLabel(){
        if(type.equals("Star"))return "Plasma";
        if(pressure==0)return "Near vacuum";
        if(type.endsWith("giant"))return "1 bar reference";
        return String.format(java.util.Locale.ROOT,"%.5g bar",pressure);
    }
}
