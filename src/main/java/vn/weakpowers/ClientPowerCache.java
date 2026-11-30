package vn.weakpowers;

import java.util.Set;
import java.util.HashSet;

/**
 * Client cache comes only from the existing server-authoritative state packet.
 * This is needed for responsive block-breaking speed on the local player.
 * Never used to authorize changes on the server.
 */
public final class ClientPowerCache {
    private static Set<String> owned=Set.of();
    private ClientPowerCache(){}
    public static boolean contains(String id){return owned.contains(id);}
    public static void update(String list){
        Set<String> replacement=new HashSet<>();
        for(String id:list.split(","))if(!id.isBlank())replacement.add(id);
        owned=Set.copyOf(replacement);
    }
    public static void clear(){owned=Set.of();}
}
