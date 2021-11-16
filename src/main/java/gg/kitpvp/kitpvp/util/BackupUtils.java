package gg.kitpvp.kitpvp.util;



import gg.kitpvp.kitpvp.KitsPlugin;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class BackupUtils {

    public static void fullBackup(Callback callback) {
        KitsPlugin.getInstance().getServer().dispatchCommand(KitsPlugin.getInstance().getServer().getConsoleSender(), "save-off");
        KitsPlugin.getInstance().getServer().dispatchCommand(KitsPlugin.getInstance().getServer().getConsoleSender(), "save-all");
        try {
            Process proc = Runtime.getRuntime().exec("./fullBackup.sh");
            BufferedReader stdInput = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            String aux = "";
            while ((aux = stdInput.readLine()) != null) {
                System.out.println(aux);
            }
            stdInput.close();
            proc.destroy();
        } catch (Exception e) {
            e.printStackTrace();
        }
        KitsPlugin.getInstance().getServer().dispatchCommand(KitsPlugin.getInstance().getServer().getConsoleSender(), "save-on");
        callback.callback(null);
    }

}
