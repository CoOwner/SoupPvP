package net.orbitgames.brawl.scoreboard;

import net.orbitgames.brawl.Brawl;
import org.bukkit.entity.Player;
import net.orbitgames.spartan.scoreboard.ScoreboardConfiguration;
import net.orbitgames.spartan.scoreboard.TitleGetter;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/18/2020.
 */
public final class KitPvPScoreboardConfiguration {
    public static ScoreboardConfiguration create(Brawl plugin) {
        ScoreboardConfiguration configuration = new ScoreboardConfiguration();
        configuration.setTitleGetter(new TitleGetter() {

            @Override
            public String getTitle(Player player) {
                return Brawl.getInstance().getScoreboardAnimation().getDisplayTitle();
            }
        });

        configuration.setScoreGetter(new KitPvPScoreGetter(plugin));
        return configuration;
    }
}
