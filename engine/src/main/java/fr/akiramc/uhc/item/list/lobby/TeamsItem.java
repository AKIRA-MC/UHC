package fr.akiramc.uhc.item.list.lobby;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.list.ConfigurationTeams;
import fr.akiramc.uhc.item.Item;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.game.team.menu.TeamSelectorMenu;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class TeamsItem extends Item {
    private final GameEngine gameEngine;

    public TeamsItem(GameEngine gameEngine) {
        super(4, false, false, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        BukkitAPI.getMenuHandler().openMenu(player, new TeamSelectorMenu(gameEngine));
    }

    @Override
    public ItemStack getItemStack(Player player) {
        ConfigurationTeams configurationTeams = gameEngine.getGameHandler().getGameConfiguration().getTeams();
        if (configurationTeams.isRandomTeams() || configurationTeams.getTeamSize() <= 1) {
            return null;
        }

        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        Team team = gameProfile.getTeam();

        String name = (team == null ? "§f§l" : team.getPrefix() + "§l") + "Équipe";

        ItemBuilder builder = new ItemBuilder(Material.BANNER);
        builder.setBannerColor(team == null ? DyeColor.WHITE : team.getDyeColor());

        return format(builder.toItemStack(), name, ChatColor.WHITE, false);
    }
}
