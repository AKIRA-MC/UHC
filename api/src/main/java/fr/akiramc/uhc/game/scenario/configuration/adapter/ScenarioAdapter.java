package fr.akiramc.uhc.game.scenario.configuration.adapter;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.uhc.game.scenario.configuration.ScenarioConfiguration;
import org.bukkit.entity.Player;

public interface ScenarioAdapter<T extends ScenarioConfiguration> {
   void onClick(Menu oldMenu, Player player, T configuration);

   default boolean updateOnClick() {
      return false;
   }
}
