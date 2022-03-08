package net.orbitgames.brawl.command;

import lombok.Getter;
import org.bukkit.command.CommandSender;
import net.orbitgames.spartan.command.Command;
import net.orbitgames.spartan.command.Param;

import java.util.HashMap;
import java.util.Map;


public class CustomTimerCreateCommand {

    @Getter private static Map<String, Long> customTimers = new HashMap<>();

    @Command(names={ "customtimer create" }, permission="foxtrot.customtimer")
    public static void customTimerCreate(CommandSender sender, @Param(name="time") int time, @Param(name="title", wildcard=true) String title) {

        if (time == 0) {
            customTimers.remove(title);
        } else {
            customTimers.put(title, System.currentTimeMillis() + (time * 1000L));
        }
    }
}
