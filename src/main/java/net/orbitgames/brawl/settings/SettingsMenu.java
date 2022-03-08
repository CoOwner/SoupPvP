package net.orbitgames.brawl.settings;

import net.orbitgames.brawl.settings.buttons.*;
import org.bukkit.entity.Player;
import net.orbitgames.brawl.settings.buttons.*;
import net.orbitgames.spartan.menu.Button;
import net.orbitgames.spartan.menu.Menu;

import java.util.HashMap;
import java.util.Map;

public class SettingsMenu extends Menu {
	{
		this.setUpdateAfterClick(true);
		this.setPlaceholder(true);

	}

	@Override
	public String getTitle(Player player) {
		return "Settings";
	}

	@Override
	public Map<Integer, Button> getButtons(Player player) {
		Map<Integer, Button> buttons = new HashMap<>();
		
		int i = 0;
		
		buttons.put(i++, new ScoreboardButton());
		i++;
//		buttons.put(i++, new SoundButton());
//		i++;
//		buttons.put(i++, new GlobalChatButton());
//		i++;
//		buttons.put(i++, new PrivateMessageButton());
//		i++;
//		buttons.put(i++, new TimeButton());
//		i = i + 3;
		buttons.put(i++, new DuelButton());
		i++;
		buttons.put(i++, new AllowSpectatorButton());
		//buttons.put(i++, new SpectatorButton());
		i++;
		buttons.put(i++, new TimerOnScoreboardButton());
		i++;
		buttons.put(i++, new DeathMessageButton());
//		i++;
//		buttons.put(i++, new CustomTabButton());
//		i++;

		return buttons;
		
	}


}
