package gg.kitpvp.kitpvp.scoreboard;

import gg.kitpvp.kitpvp.KitsPlugin;
import org.bukkit.entity.Player;
import rip.mine.spartan.scoreboard.ScoreboardConfiguration;
import rip.mine.spartan.scoreboard.TitleGetter;

/**
 * Created by DaddyDombo daddydombo@gmail.com on 9/18/2020.
 */
public final class KitPvPScoreboardConfiguration {
    public static ScoreboardConfiguration create(KitsPlugin plugin) {
        ScoreboardConfiguration configuration = new ScoreboardConfiguration();
        configuration.setTitleGetter(new TitleGetter() {

            @Override
            public String getTitle(Player player) {
                return KitsPlugin.getInstance().getScoreboardAnimation().getDisplayTitle();
            }
        });

        configuration.setScoreGetter(new KitPvPScoreGetter(plugin));
        return configuration;
    }
}
