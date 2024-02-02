package fr.akiramc.uhc.module.menu.camps;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.menu.ModuleMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ViewOtherCampsMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Autres Camps";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        for (Camp camp : module.getCamps()) {
            if (camp.equals(module.getHeroesCamp()) || camp.equals(module.getVillainsCamp())) {
                continue;
            }

            buttons.put(buttons.size(), new ModuleMenu.ViewCampButton(gameEngine, ViewOtherCampsMenu.this, camp));
        }

        return buttons;
    }
}
