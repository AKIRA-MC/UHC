package fr.rhodless.uhc.help;

import org.bukkit.entity.Player;

import java.util.Collection;

public interface HelpHandler {
    Collection<Help> getHelps();

    Help getHelp(String reportId);

    String addHelp(Help help);

    boolean canReport(Player player);
}
