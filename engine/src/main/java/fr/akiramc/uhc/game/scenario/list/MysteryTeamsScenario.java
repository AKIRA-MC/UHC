package fr.akiramc.uhc.game.scenario.list;

import com.github.philippheuer.events4j.simple.domain.EventSubscriber;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.team.EngineTeamHandler;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;
import java.util.UUID;

public class MysteryTeamsScenario extends WrappedScenario {
    public MysteryTeamsScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public void onGameStart() {
        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            EngineTeamHandler teamHandler = gameEngine.getGameHandler().getTeamHandler();
            for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
                Player player = Bukkit.getPlayer(uuid);
                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(uuid);
                Team team = gameProfile.getTeam();

                if (player != null && team != null) {
                    ItemBuilder bannerItem = new ItemBuilder(Material.BANNER)
                            .setBannerColor(team.getDyeColor());
                    for (Pattern pattern : teamHandler.getPatterns(team)) {
                        bannerItem.addBannerPattern(pattern);
                    }

                    ItemStack itemStack = bannerItem
                            .setName(team.getBaseColor() + "Équipe " + team.getPrefix() + team.getName() + " ")
                            .toItemStack();
                    player.getInventory().addItem(itemStack);
                }
            }
        }, 40 * 20 * 60);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (event.getItem() != null && event.getItem().getType() == Material.BANNER) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPreCraft(CraftItemEvent event) {
        if (event.getRecipe().getResult().getType() == Material.BANNER) {
            Player player = (Player) event.getWhoClicked();
            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player.getUniqueId());
            Team team = gameProfile.getTeam();

            if (team != null) {
                event.setCancelled(true);
                player.sendMessage("§cVous ne pouvez pas fabriquer de bannières dans ce mode de jeu.");
            }
        }
    }

    @Override
    public String getName() {
        return "Mystery Teams";
    }

    @Override
    public List<String> getDescription() {
        return List.of(
                "§7Chaque joueur reçoit une",
                "§7laine §acolorée§7 indiquant",
                "§7secrètement son §béquipe§f. Il",
                "§7doit retrouver les joueurs",
                "§7ayant la même couleur."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.ENDER_CHEST);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.GAMEPLAY;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return false;
    }
}
