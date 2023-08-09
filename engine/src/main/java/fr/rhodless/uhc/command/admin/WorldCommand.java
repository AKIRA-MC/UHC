package fr.rhodless.uhc.command.admin;

import fr.rhodless.bukkit.command.annotations.MainCommand;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.command.annotations.SubCommand;
import fr.rhodless.shared.rank.RankWeight;
import fr.rhodless.uhc.GameEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
@MainCommand(names = {"world", "monde"}, displayName = "Monde", helpCommand = "help")
public class WorldCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "list", description = "Liste des mondes", weight = RankWeight.ADMIN)
    public void list(Player sender) {
        sender.sendMessage("§7§m----------------------------------------");
        for (World world : Bukkit.getWorlds()) {
            sender.sendMessage("§f- §e" + world.getName());
        }
        sender.sendMessage("§7§m----------------------------------------");
    }

    @SubCommand(names = "tp", description = "Téléportation dans un monde", weight = RankWeight.ADMIN)
    public void tp(Player sender, @Param(name = "monde") World world) {
        sender.teleport(world.getSpawnLocation());
        sender.sendMessage("§aVous avez été téléporté dans le monde §e" + world.getName() + "§a.");
    }
}
