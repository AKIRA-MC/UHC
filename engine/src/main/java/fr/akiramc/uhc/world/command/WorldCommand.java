package fr.akiramc.uhc.world.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.uhc.GameEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
@MainCommand(names = {"world", "monde"}, displayName = "Monde", helpCommand = "help", weight = RankWeight.ADMIN)
public class WorldCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "list", description = "Liste des mondes", weight = RankWeight.ADMIN)
    public void list(Player sender) {
        sender.sendMessage("§8§m----------------------------------------");
        for (World world : Bukkit.getWorlds()) {
            sender.sendMessage("§f- §e" + world.getName());
        }
        sender.sendMessage("§8§m----------------------------------------");
    }

    @SubCommand(names = "save", description = "Sauvegarde des mondes", weight = RankWeight.ADMIN)
    public void save(Player sender) {
        Bukkit.savePlayers();
        Bukkit.getWorlds().forEach(World::save);
        sender.sendMessage("§aLes mondes ont été sauvegardés.");
    }

    @SubCommand(names = "tp", description = "Téléportation dans un monde", weight = RankWeight.ADMIN)
    public void tp(Player sender, @Param(name = "monde") World world) {
        sender.teleport(world.getSpawnLocation());
        sender.sendMessage("§aVous avez été téléporté dans le monde §e" + world.getName() + "§a.");
    }
}
