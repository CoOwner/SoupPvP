package net.orbitgames.brawl.database;

import com.mongodb.BasicDBList;
import com.mongodb.BasicDBObject;
import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.region.Region;
import org.apache.commons.io.FileUtils;
import org.bson.json.JsonMode;
import org.bson.json.JsonWriterSettings;

import java.io.File;
import java.io.IOException;

public class FlatFileJsonDataHandler {
	
    public void loadRegions() {
        try {
            File rg = getRegionFile();

            String payload = FileUtils.readFileToString(rg);

            if (!payload.isEmpty()) {
                BasicDBObject data = BasicDBObject.parse(payload);

                BasicDBList list = (BasicDBList) data.get("regions");

                for (Object obj : list) {
                    Region reg = new Region((BasicDBObject) obj);
                    Brawl.getInstance().getRegionHandler().addRegion(reg);
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    @SuppressWarnings("deprecation")
	public void saveRegions() {
        try {
            File rg = getRegionFile();

            BasicDBObject regions = new BasicDBObject();
            BasicDBList list = new BasicDBList();

            for (Region reg : Brawl.getInstance().getRegionHandler().getRegions()) {
                list.add(reg.toJSON());
            }

            FileUtils.writeStringToFile(rg, regions.append("regions", list).toJson(new JsonWriterSettings(JsonMode.SHELL, true)));

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private File getRegionFile() throws IOException {
//        File dataFolder = new File("plugins/SoupPvP/regions"); //todo: CHANGE THIS IF YOU cHANGE PLUGIN NAMe
        File dataFolder = new File("kitpvp_flatfile");
        dataFolder.mkdirs();

        File regionsFile = new File(dataFolder + File.separator + "regions.json");

        if (!regionsFile.exists()) {
            regionsFile.createNewFile();
        }
        return regionsFile;
    }



}
