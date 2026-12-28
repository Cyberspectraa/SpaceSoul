package com.cyberspectraa.spacesoul.flight;
/** Server-tick pacing, never wall-clock sleeps on the server thread. */
public final class LaunchQueuePolicy {
    public static final int TIMEOUT=240,COMMIT_INTERVAL=10,REQUEST_INTERVAL=10,RENEW_INTERVAL=40;
    public static boolean commit(int now,int last){return (long)now-last>=COMMIT_INTERVAL;}
    public static boolean request(int now,int lastGlobal,int lastPilot,boolean sameTarget){
        return (long)now-lastGlobal>=REQUEST_INTERVAL&&(!sameTarget||(long)now-lastPilot>=RENEW_INTERVAL);
    }
    private LaunchQueuePolicy(){}
}
