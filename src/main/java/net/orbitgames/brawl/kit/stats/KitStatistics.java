package net.orbitgames.brawl.kit.stats;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

import org.bson.Document;

@Data
public class KitStatistics {

    private int uses;
    private int kills;
    private int deaths;

    private transient Map<String, Object> properties = new HashMap<>();
    // ! all properties should always be loaded
    // iterate through all kits and each property
    // foreach property, access the DB

    public Document toJSON() {
        return new Document("uses", uses).append("kills", kills).append("deaths", deaths).append("properties", new Document(properties));
    }

    public void fromJSON(Document document) {
        this.uses = document.getInteger("uses");
        this.kills = document.getInteger("kills");
        this.deaths = document.getInteger("deaths");

        for (Map.Entry<String, Object> entry : ((Document) document.get("properties")).entrySet()) {
            properties.put(entry.getKey(), (double) entry.getValue());
        }
    }

}
