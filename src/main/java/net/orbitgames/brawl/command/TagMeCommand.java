package net.orbitgames.brawl.command;

//import com.lunarclient.bukkitapi.LunarClientAPI;
//import com.lunarclient.bukkitapi.object.LCCooldown;
import net.orbitgames.brawl.timers.PlayerTimer;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.command.Command;


public class TagMeCommand {

    @Command(names={ "tagme" }, permission= "op")
    public static void tagMe(Player sender) {
        PlayerTimer.addCooldown("pvpTag", sender, 15);
//        LunarClientAPI.getInstance().sendCooldown(sender, new LCCooldown("pvpTag", 15L, TimeUnit.SECONDS, Material.WOOD_DOOR));
    }

}
