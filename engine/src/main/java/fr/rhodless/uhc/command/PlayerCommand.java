package fr.rhodless.uhc.command;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.menu.host.inventory.StartInventoryMenu;
import fr.rhodless.uhc.menu.player.PlayerGameRulesMenu;
import fr.rhodless.uhc.menu.player.ViewClaimMenu;
import fr.rhodless.uhc.menu.player.ViewScenariosMenu;
import fr.rhodless.uhc.module.role.Role;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class PlayerCommand {
    private final GameEngine gameEngine;

    @Command(names = "spawn", description = "Permet se téléporter au spawn")
    public void teleportToSpawn(Player player) {
        if (GameAPI.getGameHandler().getGameState() != GameState.WAITING) {
            player.sendMessage(CC.error("Vous ne pouvez pas vous téléporter au spawn en cours de partie."));
            return;
        }

        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        profile.refreshHotbar();
        player.teleport(GameAPI.getGameHandler().getLobbyLocation());
    }

    @Command(names = "claim", description = "Permet de récupérer des items de votre rôle")
    public void claimItems(Player player) {
        if (GameAPI.getGameHandler().getGameState() == GameState.WAITING) {
            player.sendMessage(CC.error("Vous ne pouvez pas exécuter cette commande en attente de la partie."));
            return;
        }

        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        Role role = profile.getRole();
        if (role == null) {
            player.sendMessage(CC.error("Il semblerait que vous n'avez pas de rôle"));
            return;
        }

        if (role.getNotReceivedPowerItems().isEmpty()) {
            player.sendMessage(CC.error("Vous n'avez aucun item à claim."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new ViewClaimMenu(role));
    }

    @Command(names = {"inv", "inventory"}, description = "Permet de regarder l'inventaire de départ")
    public void seeStartInventory(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new StartInventoryMenu(null));
    }

    @Command(names = {"rules", "uhc"}, description = "Permet de voir les règles de la partie")
    public void seeGameRules(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new PlayerGameRulesMenu());
    }

    @Command(names = {"scenarios", "scenario"}, description = "Permet de voir les scénarios de la partie")
    public void seeScenarios(Player sender) {
        if (GameAPI.getGameHandler().getScenarioHandler().getEnabledScenarios().isEmpty()) {
            sender.sendMessage(CC.error("Il semblerait qu'aucun scénario ne soit activé."));
            return;
        }
        BukkitAPI.getMenuHandler().openMenu(sender, new ViewScenariosMenu(null));
    }
}
