package fr.akiramc.uhc.minigame.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.DuelRequest;
import fr.akiramc.uhc.minigame.match.MatchType;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class DuelRequestMenu extends GlassMenu {
    private final GameEngine gameEngine;

    private final EngineGameProfile senderProfile;
    private final EngineGameProfile targetProfile;

    @Override
    public int getGlassColor() {
        return 9;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new DuelButton(MatchType.TIC_TAC_TOE));
        buttons.put(13, new DuelButton(MatchType.CONNECT_4));
        buttons.put(14, new DuelButton(MatchType.ROCK_PAPER_SCISSORS));

        // make the menu larger
        buttons.put(22, new DisplayButton(new ItemStack(Material.AIR)));

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Duel " + targetProfile.getName();
    }

    @RequiredArgsConstructor
    private class DuelButton extends Button {
        private final MatchType matchType;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(matchType.getItemStack(player)).setName("§e§l" + matchType.getName()).setLore(
                    "§7Permet de demander un duel à",
                    "§b" + targetProfile.getName() + "§7avec le",
                    "§7jeu §6" + matchType.getName() + "§7.",
                    " ",
                    "§f§l» §eCliquez-ici pour demander un duel."
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.closeInventory();

            Player target = targetProfile.getPlayer();
            if (target == null) {
                player.sendMessage(CC.error("Ce joueur n'est plus en ligne."));
                return;
            }

            DuelRequest duelRequest = new DuelRequest(gameEngine, senderProfile, targetProfile, matchType);
            targetProfile.getDuelRequests().add(duelRequest);

            ComponentBuilder componentBuilder = new ComponentBuilder(CC.prefix("§a" + player.getName() + " §fvous a envoyé une demande de " +
                    "duel avec le kit §e" + matchType.getName() + "§f."));
            componentBuilder.append("\n");
            componentBuilder.append(CC.prefix("§fCliquez §aici §fpour accepter la demande."));
            componentBuilder.event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§f§l» §eCliquez-ici pour " +
                    "accepter la demande.").create()));
            componentBuilder.event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/accept " + player.getName()));

            player.sendMessage(CC.prefix("§fVous avez envoyé une demande de duel à §a" + target.getName() + "§f."));
            target.spigot().sendMessage(componentBuilder.create());
        }
    }
}
