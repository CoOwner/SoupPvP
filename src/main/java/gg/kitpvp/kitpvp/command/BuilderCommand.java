package gg.kitpvp.kitpvp.command;

import static com.mongodb.client.model.Sorts.descending;
import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.leaderboards.StatSlot;
import gg.kitpvp.kitpvp.profile.Profile;
import rip.mine.spartan.command.Command;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import com.mongodb.BasicDBList;
import com.mongodb.BasicDBObject;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import rip.mine.spartan.command.Command;

public class BuilderCommand {

    @Command(names = "builder", permission = "kitpvp.build")
    public static void build(Player sender) {
    	Profile profile = Profile.getByUuid(sender.getUniqueId());
    	profile.setBuild(!profile.isBuild());
    	
        sender.sendMessage(ChatColor.YELLOW + "You have " + (profile.isBuild() ? ChatColor.GREEN + "enabled" : ChatColor.RED + "disabled") + ChatColor.YELLOW + " builder mode.");
    }
    
    public Map.Entry[] getLeaderboards(StatSlot stat) {
        Map<UUID, Double> leaderboards = new HashMap<>();
        MongoCollection<Document> collection = KitsPlugin.getInstance().getKitsDatabase().getProfiles();
//        Bson sort = descending("stats", "");

    	BasicDBList list = new BasicDBList();
    	BasicDBObject statDocument = new BasicDBObject();

        statDocument.append("name", stat.getFriendlyName());

        list.add(statDocument);
        
        
        return leaderboards.entrySet().toArray(new Map.Entry[]{});
    }
    
    @Command(names = "leaderboards playtime", permission = "kitpvp.build")
    public static void leaderboards(Player sender) {
    	MongoCollection<Document> collection = KitsPlugin.getInstance().getKitsDatabase().getProfiles();
    	Bson sort = descending("stat_" + StatSlot.DEATHS.getDbKey());
    	FindIterable<Document> iterdoc = collection.find().sort(sort);
    	Iterator<Document> iterator= iterdoc.iterator();
    	int i = 0;
    	int playerPosition = 0;
    	HashMap<UUID, Double> playtimeMap = new HashMap<>();
    	while(iterator.hasNext()) {
    		Document document = iterator.next();
    		i++;
    		if(sender.getUniqueId().equals(UUID.fromString(document.getString("uuid")))) {
    			playerPosition = i;
    		}
    		playtimeMap.put(UUID.fromString(document.getString("uuid")), document.getDouble("stat_" + StatSlot.DEATHS.getDbKey()));
    		
    	}
    	Bukkit.broadcastMessage("Your position is #" + playerPosition + ". Total saved is " + i);
    	
    	
    }
    @Command(names = "newlb", permission = "kitpvp.build")
    public static void eg2(Player sender) {
    	MongoCollection<Document> collection = KitsPlugin.getInstance().getKitsDatabase().getProfiles();
//    	DBObject query = new BasicDBObject();
//    	DBObject sort = new BasicDBObject();
//    	sort.put("name", StatSlot.EVENT_WINS.getFriendlyName());
////    	sort.put("double", 1);
//    	FindIterable<Document> iterdoc = collection.find(Filters.eq("stats", StatSlot.EVENT_WINS.getFriendlyName()));
//    	Iterator<Document> iterator= iterdoc.iterator();
//    	int i = 0;
//    	while(iterator.hasNext()) {
//    		
//    		Bukkit.broadcastMessage(iterator.next().toJson());
//    	}
    	BasicDBObject query = new BasicDBObject();
    	query.append("stats", "name");
    	query.append(StatSlot.EVENT_WINS.getFriendlyName(), "double");
    	BasicDBObject sort = new BasicDBObject();
    	sort.append("double", 1);
    	FindIterable<Document> findIterable =  collection.find().sort(query);
    	Iterator<Document> iterator = findIterable.iterator();
    	int i = 0;
    	while(iterator.hasNext()) {
    		i++;
    		if(i >= 15) break;
    		Document document = iterator.next();
    		if(document.containsKey("stats")) {
             	for(Object object : (ArrayList<?>)document.get("stats")) {
             		Document statDocument = (Document)object;
             		if(StatSlot.parse(statDocument.getString("name")) == StatSlot.EVENT_WINS) {
             			Bukkit.broadcastMessage(i + ". " + document.getString("recentName") + " event wins " + statDocument.getDouble("double"));
             			break;
             		}

             	}
             }
    	}
//    	DBObject quedry = QueryBuilder.start()
//                .put("stats")
//                .put(StatSlot.EVENT_WINS.getFriendlyName())
//                .get();

    	
    	
////    	DBCursor cursor = collection.
//    	while(cursor.hasNext()){
//    		System.out.println(cursor.next());
//    	}
//    	FindIterable<Document> findIterable =  collection.find(Document.parse("));
//    	Iterator<Document> iterator = findIterable.iterator();
//    	int count = 0;
//    	while (iterator.hasNext()) {
//    	iterator.next().toString();
//    		count++;
//    	}
    }
    @Command(names = "gang", permission = "kitpvp.build")
    public static void eg(Player sender) {
//    	MongoCollection<Document> collection = KitsPlugin.getInstance().getKitsDatabase().getProfiles();
//    	Bson sort = descending("balance");
//    	FindIterable<Document> iterdoc = collection.find().sort(sort);
//    	Iterator<Document> iterator= iterdoc.iterator();
//    	int i = 0;
//    	while(iterator.hasNext()) {
//    		
//    		Document doc = iterator.next();
//    		i++;
//    		if(i >= 10) break;
//    		Bukkit.broadcastMessage("#" + i + " " + doc.getString("recentName") + ": " + doc.getDouble("balance"));
//    	}
//    	
////    	StatSlot stat = StatSlot.EVENT_WINS;
////    	
////
//
//
//  //  	FindIterable<Document> cursor = collection.find(Filters."stats", stat.getFriendlyName());
//    	Iterator<Document> iterator = cursor.iterator();
//    	int i = 0;
//    	while(iterator.hasNext()) {
//    		
//    		Document doc = iterator.next();
//    		i++;
//    		Bukkit.broadcastMessage("#" + i + " " + doc.getString("recentName") + " has " + doc.getDouble("balance"));
//
//    	}
////    	KitsPlugin.getInstance().getKitsDatabase().getProfiles().find(Filters.eq("globalPersonalElo")).forEach(new Block() {
//    		@Override
//            public void apply( Object obj) {
//                 Document document = (Document)obj;
//                 int i = 0;
    	/*
    	 *  if(document.containsKey("stats")) {
            	for(Object object : (ArrayList<?>)document.get("stats")) {
            		Document statDocument = (Document)object;
            		this.getStats().getStatSlots().put(StatSlot.parse(statDocument.getString("name")), statDocument.getDouble("double"));

            	}
            }
    	 */
//                 if(document.containsKey("stats")) {
//         
//                	 Bukkit.broadcastMessage("Statistics of " + document.getString("recentName"));
//                 	for(Object object : (ArrayList<?>)document.get("stats")) {
//                 		Document statDocument = (Document)object;
//                 		Bukkit.broadcastMessage(statDocument.getString("name") + ": " + statDocument.getDouble("double"));
//                 	}
//                 }
//            }
//        });
//    	
//    	Profile profile = Profile.getByUuid(sender.getUniqueId());
//    	BasicDBObject query = new BasicDBObject();
//    	query.put("updated_at","-1");
//    	FindIterable<Document> cursor = Profile.getCollection().find(query);
//    	cursor.sort(new BasicDBObject("lastUpdated ", -1));
    }
}
