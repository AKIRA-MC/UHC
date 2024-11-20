package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.game.scenario.configuration.number.NumberConfiguration;
import fr.akiramc.uhc.game.scenario.configuration.number.NumberConfigurationType;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuiverScenario extends WrappedScenario {
    private final Map<GameProfile, Long> latestAlert = new HashMap<>();

    public QuiverScenario(GameEngine gameEngine) {
        super(gameEngine, new ArrowConfiguration(gameEngine));
    }

    @Override
    public String getName() {
        return "Quiver";
    }

    @Override
    public ScenarioType getCategory() {
        return ScenarioType.GAMEPLAY;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Les joueurs ont un nombre",
                "§7de flèches limité dans leur",
                "§7inventaire."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.ARROW);
    }

    @EventHandler
    public void onPickup(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        Item item = event.getItem();
        ItemStack itemStack = item.getItemStack();

        if (itemStack.getType() != Material.FEATHER && itemStack.getType() != Material.ARROW) {
            return;
        }

        boolean hasFeather = player.getInventory().contains(Material.FEATHER);
        int arrowCount = 0;
        int maxArrow = getConfiguration(ArrowConfiguration.class).getValue();

        for (ItemStack content : player.getInventory().getContents()) {
            if (content != null && content.getType() == Material.ARROW) {
                arrowCount += content.getAmount();
            }
        }

        if (itemStack.getType() == Material.ARROW && hasFeather) {
            event.setCancelled(true);
            alertPlayer(player, true, true);
            return;
        }

        if (itemStack.getType() == Material.FEATHER && arrowCount > 0) {
            event.setCancelled(true);
            alertPlayer(player, true, false);
            return;
        }

        if (itemStack.getType() == Material.ARROW) {
            if (arrowCount >= maxArrow) {
                event.setCancelled(true);
                alertPlayer(player);
                return;
            }

            if (arrowCount + itemStack.getAmount() > maxArrow) {
                event.setCancelled(true);
                player.getInventory().addItem(new ItemStack(Material.ARROW, maxArrow - arrowCount));

                itemStack.setAmount(itemStack.getAmount() - (maxArrow - arrowCount));
                item.setItemStack(itemStack);

                alertPlayer(player);
            }
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack item = player.getItemOnCursor();

        if (item == null || item.getType() != Material.ARROW || event.getAction() == InventoryAction.DROP_ALL_CURSOR) {
            return;
        }

        int arrowCount = 0;
        int maxArrow = getConfiguration(ArrowConfiguration.class).getValue();

        for (ItemStack content : player.getInventory().getContents()) {
            if (content != null && content.getType() == Material.ARROW) {
                arrowCount += content.getAmount();
            }
        }

        if (arrowCount >= maxArrow) {
            event.setCancelled(true);
            alertPlayer(player);
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getRecipe().getResult();

        if (item == null) {
            return;
        }

        if (item.getType() == Material.ARROW) {
            if (event.getClick() == ClickType.SHIFT_RIGHT || event.getClick() == ClickType.SHIFT_LEFT) {
                player.sendMessage(CC.prefix("§cTu ne peux pas craft de flèches en shift-click.", CC.GAME_PREFIX));
                event.setCancelled(true);
                return;
            }

            int featherCount = 0;
            for (ItemStack content : player.getInventory().getContents()) {
                if (content != null && content.getType() == Material.FEATHER) {
                    featherCount += content.getAmount();
                }
            }
            if (featherCount > 0) {
                event.setCancelled(true);
                player.sendMessage(CC.prefix("§cTu ne peux pas craft de flèches si tu as des plumes dans ton inventaire.", CC.GAME_PREFIX));
                return;
            }

            int arrowCount = 0;
            int maxArrow = getConfiguration(ArrowConfiguration.class).getValue();

            for (ItemStack content : player.getInventory().getContents()) {
                if (content != null && content.getType() == Material.ARROW) {
                    arrowCount += content.getAmount();
                }
            }
            arrowCount += event.getRecipe().getResult().getAmount();
            if (player.getItemOnCursor() != null && player.getItemOnCursor().getType() == Material.ARROW) {
                arrowCount += player.getItemOnCursor().getAmount();
            }

            if (arrowCount > maxArrow) {
                event.setCancelled(true);
                alertPlayer(player);
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getOldCursor();

        if (item == null) {
            return;
        }

        if (item.getType() == Material.ARROW) {
            int arrowCount = 0;
            int maxArrow = getConfiguration(ArrowConfiguration.class).getValue();

            for (ItemStack content : player.getInventory().getContents()) {
                if (content != null && content.getType() == Material.ARROW) {
                    arrowCount += content.getAmount();
                }
            }

            if (arrowCount >= maxArrow) {
                event.setCancelled(true);
                alertPlayer(player);
            }
        }

        if (item.getType() == Material.FEATHER) {
            boolean hasFeather = player.getInventory().contains(Material.FEATHER);
            int arrowCount = 0;

            for (ItemStack content : player.getInventory().getContents()) {
                if (content != null && content.getType() == Material.ARROW) {
                    arrowCount += content.getAmount();
                }
            }

            if (hasFeather && arrowCount > 0) {
                event.setCancelled(true);
                alertPlayer(player, true, true);
            }
        }
    }

    private void alertPlayer(Player player) {
        alertPlayer(player, false, false);
    }

    private void alertPlayer(Player player, boolean feather, boolean becauseFeather) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        long currentTime = System.currentTimeMillis();
        long lastAlert = latestAlert.getOrDefault(profile, 0L);

        if (currentTime - lastAlert < 5000) {
            return;
        }

        latestAlert.put(profile, currentTime);
        if (feather) {
            if (becauseFeather) {
                player.sendMessage(CC.prefix("§cTu ne peux pas récupérer de flèches si tu as des plumes dans ton inventaire.", CC.GAME_PREFIX));
            } else {
                player.sendMessage(CC.prefix("§cTu ne peux pas récupérer de plumes si tu as des flèches dans ton inventaire.", CC.GAME_PREFIX));
            }
        } else {
            player.sendMessage(CC.prefix("§cTu as atteint le nombre maximum de flèches dans ton inventaire.", CC.GAME_PREFIX));
        }
    }

    private static class ArrowConfiguration extends NumberConfiguration {
        public ArrowConfiguration(GameEngine gameEngine) {
            super(gameEngine, 16, " flèches");
        }

        @Override
        public ChatColor getColor() {
            return ChatColor.RED;
        }

        @Override
        public String getName() {
            return "Flèches";
        }

        @Override
        public ItemStack getItem() {
            return new ItemStack(Material.ARROW);
        }

        @Override
        public List<String> getDescription() {
            return List.of(
                    "§7Nombre de flèches maximum",
                    "§7dans l'inventaire."
            );
        }

        @Override
        public int minValue() {
            return 4;
        }

        @Override
        public int maxValue() {
            return 64;
        }

        @Override
        public NumberConfigurationType getType() {
            return NumberConfigurationType.NORMAL;
        }
    }
}
