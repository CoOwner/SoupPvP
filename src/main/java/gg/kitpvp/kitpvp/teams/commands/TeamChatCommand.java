package gg.kitpvp.kitpvp.teams.commands;

import gg.kitpvp.kitpvp.profile.Profile;
import gg.kitpvp.kitpvp.profile.ProfileChatType;
import gg.kitpvp.kitpvp.teams.type.PlayerTeam;
import rip.mine.spartan.command.Command;


import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import rip.mine.spartan.command.Param;

public class TeamChatCommand {

    /*@Command(names = { "team chat", "t chat", "f chat", "faction chat", "fac chat", "team c", "t c", "f c", "faction c", "fac c", "mc" }, permission = "")
    public static void teamChat(Player sender, @Param(name = "chat mode", defaultValue = "toggle") String source) {
        Profile profile = Profile.getByUuid(sender.getUniqueId());
        PlayerTeam faction = profile.getFaction();
        
        if(faction == null) {
        	sender.sendMessage(ChatColor.RED + "You are not in a team!");
        	return;
        }
        
        ProfileChatType chatType = null;
        if (source.equalsIgnoreCase("t") || source.equalsIgnoreCase("team") || source.equalsIgnoreCase("f") || source.equalsIgnoreCase("fac") || source.equalsIgnoreCase("faction") || source.equalsIgnoreCase("fc")) {
            chatType = ProfileChatType.TEAM;
        }
        else if (source.equalsIgnoreCase("g") || source.equalsIgnoreCase("p") || source.equalsIgnoreCase("global") || source.equalsIgnoreCase("public") || source.equalsIgnoreCase("gc")) {
            chatType = ProfileChatType.PUBLIC;
        }
        setChat(sender, chatType);
    }
    
    private static void setChat(final Player player, ProfileChatType chatType) {
        if (chatType != null) {
            switch (chatType) {
                case PUBLIC: {
                    player.sendMessage(ChatColor.YELLOW + "You are now talking in " + ChatColor.WHITE + "Public" + ChatColor.YELLOW + " chat.");
                    break;
                }
                case TEAM: {
                	player.sendMessage(ChatColor.YELLOW + "You are now talking in " + ChatColor.DARK_GREEN + "Team" + ChatColor.YELLOW + " chat.");
                    break;
                }
            }
            Profile.getByUuid(player.getUniqueId()).setChatType(chatType);
        }
        else {
            chatType = Profile.getByUuid(player.getUniqueId()).getChatType();
            switch (chatType) {
                case PUBLIC: {
                    setChat(player, ProfileChatType.TEAM);
                    break;
                }
                case TEAM: {
                    setChat(player, ProfileChatType.PUBLIC);
                    break;
                }
            }
        }
    }*/
}
