package gg.kitpvp.kitpvp.leaderboards;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import gg.kitpvp.kitpvp.KitsPlugin;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static com.mongodb.client.model.Sorts.ascending;

public class Leaderboards extends BukkitRunnable {
	private static final Map<StatSlot, Map.Entry<UUID, Double>[]> stats = new ConcurrentHashMap<>();
	private static final Map<String, Map.Entry<UUID, Integer>[]> elo = new ConcurrentHashMap<>();

    public static void init() {
    	 Bukkit.getScheduler().runTaskAsynchronously(KitsPlugin.getInstance(), new Leaderboards());
    }

    /**
     * Retrieves cached values of stats, does not do a lookup
     *
     * @param slot StatSlot to get values for
     * @return array of UUID, Integer pairs
     */
    public static Map.Entry<UUID, Double>[] retrieve(StatSlot slot) {
        return stats.get(slot);
    }
    
    public static Map.Entry<UUID, Integer>[] retrieve(String eloType) {
        return elo.get(eloType);
    }
    
    public static int position(String eloType, UUID uuid) {
    	Entry<UUID, Integer>[] data = elo.get(eloType);
    	int i = 0;
    	for(Entry<UUID, Integer> entry : data) {
    		i++;
    		if(entry.getKey() == uuid) {
    			return i;
    		}
    	}
    	return i;
    }
    
    
    
    public void updateStatistics() {
    	MongoCollection<Document> collection = KitsPlugin.getInstance().getKitsDatabase().getProfiles();
    	
    	for(StatSlot stat : StatSlot.values()) {
    		Bson sort = ascending("stat_" + stat.getDbKey());
    		Map<UUID, Double> leaderboards = new HashMap<>();
    		FindIterable<Document> iterdoc = collection.find().sort(sort);
        	for(Document document : iterdoc) {
        		if(document.containsKey("stat_" + stat.getDbKey())) {
        			UUID uuid = UUID.fromString(document.getString("uuid"));
        			double value = document.containsKey("stat_" + stat.getDbKey()) ? document.getDouble("stat_" + stat.getDbKey()) : 0;
        			leaderboards.put(uuid, value);
        		} else {
        			UUID uuid = UUID.fromString(document.getString("uuid"));
        			leaderboards.put(uuid, 0D);
        		}
        	}
        	stats.put(stat, this.sortByValues(leaderboards).entrySet().toArray(new Map.Entry[]{}));
    	}
    }
    
	public static LinkedHashMap<UUID, Double> sortByValues(Map<UUID, Double> mapFromSet) {
		LinkedList<Map.Entry<UUID, Double>> list = new LinkedList<Map.Entry<UUID, Double>>(mapFromSet.entrySet());
		Collections.sort(list, new Comparator<Map.Entry<UUID, Double>>() {
			@Override
			public int compare(Map.Entry<UUID, Double> o1, Map.Entry<UUID, Double> o2) {
				return o2.getValue().compareTo(o1.getValue());
			}
		});
		LinkedHashMap<UUID, Double> sortedHashMap = new LinkedHashMap<UUID, Double>();
		for (Map.Entry<UUID, Double> entry : list) {
			sortedHashMap.put(entry.getKey(), entry.getValue());
		}
		return sortedHashMap;
	}
	
	public static LinkedHashMap<UUID, Integer> sortByValues2(Map<UUID, Integer> mapFromSet) {
		LinkedList<Map.Entry<UUID, Integer>> list = new LinkedList<Map.Entry<UUID, Integer>>(mapFromSet.entrySet());
		Collections.sort(list, new Comparator<Map.Entry<UUID, Integer>>() {
			@Override
			public int compare(Map.Entry<UUID, Integer> o1, Map.Entry<UUID, Integer> o2) {
				return o2.getValue().compareTo(o1.getValue());
			}
		});
		LinkedHashMap<UUID, Integer> sortedHashMap = new LinkedHashMap<UUID, Integer>();
		for (Map.Entry<UUID, Integer> entry : list) {
			sortedHashMap.put(entry.getKey(), entry.getValue());
		}
		return sortedHashMap;
	}
    
    public void updateGlobalElo() {
    	MongoCollection<Document> collection = KitsPlugin.getInstance().getKitsDatabase().getProfiles();
    	Bson sort = ascending("globalElo");
    	Map<UUID, Integer> leaderboards = new HashMap<>();
    	FindIterable<Document> iterdoc = collection.find().sort(sort);
    	for(Document document : iterdoc) {
    		if(document.containsKey("globalElo")) {
    			UUID uuid = UUID.fromString(document.getString("uuid"));
    			int value = document.getInteger("globalElo", 1000);
    			leaderboards.put(uuid, value);
    		} else { 
    			UUID uuid = UUID.fromString(document.getString("uuid"));
    			leaderboards.put(uuid, 1000);
    		}
    	}
    	elo.put("global", this.sortByValues2(leaderboards).entrySet().toArray(new Map.Entry[]{}));
    }

    @Override
    public void run() {
        while (true) {
        	KitsPlugin.saveData();
        	this.updateStatistics();
        	this.updateGlobalElo();
        	try {
        		Thread.sleep(TimeUnit.MINUTES.toMillis(20L));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

}
