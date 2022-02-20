package rip.mine.brawl.command;

//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.object.LCCooldown;
import rip.mine.brawl.timers.PlayerTimer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Command;

import java.util.concurrent.TimeUnit;


public class TagMeCommand {

    @Command(names={ "tagme" }, permission= "op")
    public static void tagMe(Player sender) {
        PlayerTimer.addCooldown("pvpTag", sender, 15);
//        LunarClientAPI.getInstance().sendCooldown(sender, new LCCooldown("pvpTag", 15L, TimeUnit.SECONDS, Material.WOOD_DOOR));
    }

}
