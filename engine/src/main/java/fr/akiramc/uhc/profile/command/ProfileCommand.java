package fr.akiramc.uhc.profile.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.inventory.StartInventoryMenu;
import fr.akiramc.uhc.game.scenario.menu.ViewScenariosMenu;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.menu.PlayerGameRulesMenu;
import fr.akiramc.uhc.profile.menu.ViewClaimMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class ProfileCommand {
    private final GameEngine gameEngine;

    @Command(names = "spawn", description = "Permet se téléporter au spawn")
    public void teleportToSpawn(Player player) {
        if (gameEngine.getGameHandler().getGameState() != GameState.WAITING) {
            player.sendMessage(CC.prefix("§cTu ne peux pas utiliser cette commande en jeu.", CC.UHC_PREFIX));
            return;
        }

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        profile.refreshHotbar();
        player.teleport(gameEngine.getGameHandler().getLobbyLocation());
    }

    @Command(names = {"claim", "full"}, description = "Permet de récupérer des items de votre rôle")
    public void claimItems(Player player) {
        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            player.sendMessage(CC.prefix("§cCette commande n'est pas disponible en attente.", CC.GAME_PREFIX));
            return;
        }

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Role role = profile.getRole();
        if (role == null) {
            player.sendMessage(CC.prefix("§cTu n'as aucun rôle.", CC.GAME_PREFIX));
            return;
        }

        boolean match = role.getPowers().stream()
                .filter(power -> power instanceof ItemPower)
                .map(power -> (ItemPower) power)
                .anyMatch(itemPower -> !itemPower.isGiven());
        if (!match) {
            player.sendMessage(CC.prefix("§cTu n'as aucun item à récupérer.", CC.GAME_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new ViewClaimMenu(gameEngine, role));
    }

    @Command(names = {"inv", "inventory"}, description = "Permet de regarder l'inventaire de départ")
    public void seeStartInventory(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new StartInventoryMenu(gameEngine, null));
    }

    @Command(names = {"rules", "uhc"}, description = "Permet de voir les règles de la partie")
    public void seeGameRules(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new PlayerGameRulesMenu(gameEngine));
    }

    @Command(names = {"scenarios", "scenario"}, description = "Permet de voir les scénarios de la partie")
    public void seeScenarios(Player sender) {
        if (gameEngine.getGameHandler().getScenarioHandler().getEnabledScenarios().isEmpty()) {
            sender.sendMessage(CC.prefix("§cAucun scénario n'est activé.", CC.UHC_PREFIX));
            return;
        }
        BukkitAPI.getMenuHandler().openMenu(sender, new ViewScenariosMenu(gameEngine, null));
    }
}
