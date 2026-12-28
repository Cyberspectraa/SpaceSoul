package com.cyberspectraa.spacesoul.ship;
/** Stateful voice-band filter, 48 kHz PCM. No stored recordings or generated sound assets. */
public final class RadioFilter {
    private double low,high;
    public int apply(short[] pcm){
        double power=0;
        for(int i=0;i<pcm.length;i++){
            double sample=pcm[i];low+=.0385*(sample-low);
            double band=sample-low;high+=.34*(band-high);
            double compressed=high/(1+Math.abs(high)/22000)*1.35;
            pcm[i]=(short)Math.max(-32768,Math.min(32767,Math.round(compressed)));
            power+=(double)pcm[i]*pcm[i];
        }
        return pcm.length==0?0:(int)Math.min(100,Math.sqrt(power/pcm.length)/100);
    }
}
