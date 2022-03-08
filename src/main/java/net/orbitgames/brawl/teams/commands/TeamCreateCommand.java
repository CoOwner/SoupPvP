package net.orbitgames.brawl.teams.commands;


public class TeamCreateCommand {
	
    /*public static final Pattern ALPHA_NUMERIC;
    
    @Command(names = { "team create", "t create", "f create", "faction create", "fac create" }, permission = "")
    public static void teamCreate(Player sender, @Param(name = "team") String name) {
    	
        Profile profile = Profile.getByPlayer(sender);
        
        if (profile.getFaction() == null) {
        	
            if (TeamCreateCommand.ALPHA_NUMERIC.matcher(name).find()) {
                sender.sendMessage(ChatColor.RED + "Team names must be alphanumeric!");
                return;
            }
            
            if (name.length() > 16) {
                sender.sendMessage(ChatColor.RED + "Maximum team name size is 16 characters!");
                return;
            }
            
            if (name.length() < 3) {
                sender.sendMessage(ChatColor.RED + "Minimum team name size is 3 characters!");
                return;
            }
            
            if (Team.getByName(name) == null) {
                sender.sendMessage(ChatColor.GOLD + "Your team has been created!");
                sender.sendMessage(ChatColor.GRAY + "To learn more about teams, do /team");
                
                PlayerTeam playerTeam = new PlayerTeam(name, sender.getUniqueId(), null);
                profile.setFaction(playerTeam);

                Bukkit.getPluginManager().callEvent(new PlayerCreateFactionEvent(sender, playerTeam));
            }
            else {
                sender.sendMessage(ChatColor.RED + "That team already exists!");
            }
        }
        else {
            sender.sendMessage(ChatColor.RED + "You're already in a team!");
        }
    }
    
    static {
        ALPHA_NUMERIC = Pattern.compile("[^a-zA-Z0-9]");
    }*/
}