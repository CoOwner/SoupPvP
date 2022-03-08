package net.orbitgames.brawl.command;

import net.orbitgames.brawl.Brawl;
import net.orbitgames.brawl.profile.Profile;
import net.orbitgames.brawl.profile.ProfileHandler;
import net.orbitgames.brawl.spectator.SpectatorHandler;
import net.orbitgames.brawl.timers.Timer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.metadata.FixedMetadataValue;
import net.orbitgames.brawl.timers.PlayerTimer;
import net.orbitgames.brawl.util.CC_SOUP;
import net.orbitgames.pivot.util.CC;
import net.orbitgames.pivot.util.TimeUtil;
import net.orbitgames.spartan.command.Command;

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
