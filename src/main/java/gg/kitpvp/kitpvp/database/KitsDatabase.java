package gg.kitpvp.kitpvp.database;

import gg.kitpvp.kitpvp.KitsPlugin;

import java.util.Arrays;

import lombok.Getter;

import com.mongodb.MongoClient;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class KitsDatabase {

    @Getter private MongoClient client;
    @Getter private MongoDatabase database;
    @SuppressWarnings("rawtypes")
	@Getter private MongoCollection profiles;
    
    @SuppressWarnings("deprecation")
	public KitsDatabase(KitsPlugin plugin) {
        if (plugin.getConfig().getBoolean("DATABASE.MONGO.AUTHENTICATION.ENABLED")) {
            client = new MongoClient(new ServerAddress(plugin.getConfig().getString("DATABASE.MONGO.HOST"), plugin.getConfig().getInt("DATABASE.MONGO.PORT")), Arrays.asList(MongoCredential.createCredential(plugin.getConfig().getString("DATABASE.MONGO.AUTHENTICATION.USER"), plugin.getConfig().getString("DATABASE.MONGO.AUTHENTICATION.DATABASE"), plugin.getConfig().getString("DATABASE.MONGO.AUTHENTICATION.PASSWORD").toCharArray())));
        }
        else {
            client = new MongoClient(new ServerAddress(plugin.getConfig().getString("DATABASE.MONGO.HOST"), plugin.getConfig().getInt("DATABASE.MONGO.PORT")));
        }

        database = client.getDatabase(plugin.getConfig().getString("DATABASE.MONGO.DATABASE"));
        profiles = database.getCollection("profiles");
    }

}
