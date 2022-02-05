package rip.mine.brawl.command;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.metadata.FixedMetadataValue;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.profile.Profile;
import rip.mine.brawl.profile.ProfileHandler;
import rip.mine.brawl.spectator.SpectatorHandler;
import rip.mine.brawl.timers.PlayerTimer;
import rip.mine.brawl.timers.Timer;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.pivot.util.CC;
import rip.mine.pivot.util.TimeUtil;
import rip.mine.spartan.command.Command;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;


public class SpawnCommand {

	@Command(names = {"respawn", "spawn"}, permission = "")
    public static void spawn(Player sender) {

		Profile profile = Profile.getByUuid(sender.getUniqueId());
		ProfileHandler ph = Brawl.getInstance().getProfileHandler();
		SpectatorHandler sh = Brawl.getInstance().getSpectatorHandler();

		if (sender.getGameMode() == GameMode.CREATIVE && sender.hasPermission("spawn.admin")) {
			sender.teleport(Bukkit.getWorld("world").getSpawnLocation());
			Timer.timerPlayersMap.remove(sender.getUniqueId());
			profile.setSpawnProt(true);
			sender.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
		} else {
			if (sh.spectatingEvent(sender.getUniqueId())) {
				sh.removeEvent(sender.getUniqueId(), true);
				return;
			}
			if (sh.spectatingMatch(sender.getUniqueId()) != null) {
				sh.removeMatch(sender.getUniqueId(), true);
				return;
			}

			if (PlayerTimer.isOnCooldown("pvpTag", sender) && sender.getGameMode() == GameMode.CREATIVE && sender.hasPermission("spawn.admin")) {
				sender.sendMessage(CC_SOUP.translate("&4&lWARNING: &cThe abuse of this command in"));
				sender.sendMessage(CC_SOUP.translate("&ccombat will result in a demote, use it as"));
				sender.sendMessage(CC_SOUP.translate("&cyour own risk."));
			}

			if (PlayerTimer.isOnCooldown("pvpTag", sender)) {
				sender.sendMessage(CC_SOUP.translate("&cYou are still combat-tagged. Therefore you'll need to wait " + CC.GOLD + TimeUtil.niceTime(PlayerTimer.getCooldownForPlayerLong("pvpTag", sender), true, false)) + " seconds " + CC.RED + "before using this command.");
				return;
			}

			if (PlayerTimer.isOnCooldown("enderpearl", sender)) {
				sender.sendMessage(CC_SOUP.translate("&cYou can not warp while under enderpearl cooldown."));
				return;
			}

			if (profile.isSpawnProt() || profile.isDuelMode() && !profile.isInMatch()) {
				sender.teleport(ph.getSpawnLocation());
				profile.setSpawnProt(true);
				profile.setDuelMode(false);
				Brawl.getInstance().getMatchHandler().cleanup(sender.getUniqueId());

				if (profile.getSelectedKit() == null && !profile.isCustomInv()) {
					ph.addSpawnItems(sender);
				}
				sender.sendMessage(CC_SOUP.translate("&eWarped to &dspawn&e."));
				sender.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
				if (profile.getSelectedKit() != null) {
					sender.sendMessage(CC_SOUP.translate("&eClear your active kit by using &d/clearkit&e."));
				}
				return;
			}

			ph.warp(sender, ph.getSpawnLocation(), 5, () -> {

				profile.setSpawnProt(true);
				profile.setDuelMode(false);
				Brawl.getInstance().getMatchHandler().cleanup(sender.getUniqueId());

				if (profile.getSelectedKit() == null && !profile.isCustomInv()) {
					ph.addSpawnItems(sender);
				}
				sender.sendMessage(CC_SOUP.translate("&eWarped to &dspawn&e."));
				sender.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
				if (profile.getSelectedKit() != null) {
					sender.sendMessage(CC_SOUP.translate("&eClear your active kit by using &d/clearkit&e."));
				}
			});
		}
	}
}
