package gg.kitpvp.kitpvp.database;

import com.mongodb.BasicDBList;
import com.mongodb.BasicDBObject;
import gg.kitpvp.kitpvp.KitsPlugin;
import gg.kitpvp.kitpvp.region.Region;
import org.apache.commons.io.FileUtils;
import org.bson.json.JsonMode;
import org.bson.json.JsonWriterSettings;

import java.io.File;
import java.io.IOException;

public class FlatFileJsonDataHandler {
	
    public void loadRegions() {
        try {
            File rg = getRegionFile();

            String paylaod = FileUtils.readFileToString(rg);

            if (!paylaod.isEmpty()) {
                BasicDBObject data = BasicDBObject.parse(paylaod);

                BasicDBList list = (BasicDBList) data.get("regions");

                for (Object obj : list) {
                    Region reg = new Region((BasicDBObject) obj);
                    KitsPlugin.getInstance().getRegionHandler().addRegion(reg);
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

            for (Region reg : KitsPlugin.getInstance().getRegionHandler().getRegions()) {
                list.add(reg.toJSON());
            }

            FileUtils.writeStringToFile(rg, regions.append("regions", list).toJson(new JsonWriterSettings(JsonMode.SHELL, true)));

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private File getRegionFile() throws IOException {
        File dataFolder = new File("plugins/KitPvP/regions");
        dataFolder.mkdirs();

        File regionsFile = new File(dataFolder + File.separator + "regions.json");

        if (!regionsFile.exists()) {
            regionsFile.createNewFile();
        }
        return regionsFile;
    }



}
