package fr.akiramc.uhc.module.command.type;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class CampTypeAdapter implements PType<Camp> {
    private final GameEngine gameEngine;
    private final Module module;

    public CampTypeAdapter(GameEngine gameEngine, Module module) {
        this.gameEngine = gameEngine;
        this.module = module;
    }

    @Override
    public Camp transform(CommandSender sender, String string) {
        Camp toReturn = module.getCamps().stream()
                .filter(camp -> formatName(camp.getName()).equalsIgnoreCase(formatName(string)))
                .findFirst().orElse(null);
        if (toReturn == null) {
            sender.sendMessage(CC.prefix("§cLe camp §4" + string + "§c n'existe pas.", CC.GAME_PREFIX));
            return null;
        }

        return toReturn;
    }

    private String formatName(String str) {
        return str.toLowerCase().replace(" ", "")
                .replace("é", "e")
                .replace("è", "e")
                .replace("ê", "e")
                .replace("à", "a")
                .replace("â", "a")
                .replace("ç", "c")
                .replace("î", "i")
                .replace("ô", "o")
                .replace("û", "u")
                .replace("ù", "u")
                .replace("s", "")
                .replace("x", "");
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> completions = new ArrayList<>();

        for (Camp camp : module.getCamps()) {
            if (formatName(camp.getName()).startsWith(formatName(string))) {
                completions.add(camp.getName());
            }
        }

        return completions;
    }
}
