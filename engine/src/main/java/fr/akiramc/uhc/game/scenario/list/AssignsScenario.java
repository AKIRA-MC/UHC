package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameDeathPlayerEvent;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class AssignsScenario extends WrappedScenario {
    private final List<Pair<GameProfile, GameProfile>> assigns = new ArrayList<>();
    private final Map<GameProfile, Long> noClean = new HashMap<>();
    private final List<GameProfile> waitingForReassign = new ArrayList<>();

    public AssignsScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "Assigns";
    }

    @Override
    public List<String> getDescription() {
        return List.of(
                "§7Permet d'assign des joueurs",
                "§7pour leur permettre de se",
                "§7fight sans interruption."
        );
    }

    @Override
    public void onGameStart() {
        BukkitAPI.getCommandHandler().registerCommands(this);
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.DIAMOND_CHESTPLATE);
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.COMBAT;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    public boolean isAssigned(GameProfile profile) {
        return assigns.stream()
                .anyMatch(pair -> pair.getLeft().equals(profile) || pair.getRight().equals(profile));
    }

    public boolean isCorrectAssign(GameProfile profile1, GameProfile profile2) {
        return assigns.stream()
                .anyMatch(pair -> (pair.getLeft().equals(profile1) && pair.getRight().equals(profile2)) ||
                        (pair.getLeft().equals(profile2) && pair.getRight().equals(profile1)));
    }

    public void addAssign(GameProfile profile1, GameProfile profile2) {
        assigns.add(Pair.of(profile1, profile2));
        // Retirer de la liste d'attente si ils y étaient
        waitingForReassign.remove(profile1);
        waitingForReassign.remove(profile2);
    }

    public GameProfile getAssignedPartner(GameProfile profile) {
        return assigns.stream()
                .filter(pair -> pair.getLeft().equals(profile) || pair.getRight().equals(profile))
                .map(pair -> pair.getLeft().equals(profile) ? pair.getRight() : pair.getLeft())
                .findFirst()
                .orElse(null);
    }

    public void removeAssign(GameProfile profile1) {
        GameProfile partner = getAssignedPartner(profile1);
        if (partner != null) {
            assigns.removeIf(pair -> (pair.getLeft().equals(profile1) && pair.getRight().equals(partner)) ||
                    (pair.getLeft().equals(partner) && pair.getRight().equals(profile1)));
        }
    }

    private List<GameProfile> getAlivePlayers() {
        return GameAPI.getGameHandler().getPlayers().stream()
                .map(uuid -> gameEngine.getProfileHandler().getProfile(uuid))
                .filter(Objects::nonNull).collect(Collectors.toList());
    }

    private void autoAssignPlayers() {
        // Supprimer toutes les assignations existantes
        assigns.clear();
        waitingForReassign.clear();

        List<GameProfile> alivePlayers = getAlivePlayers();

        if (alivePlayers.size() < 2) {
            Bukkit.broadcastMessage(CC.prefix("§cPas assez de joueurs vivants pour faire des assignations.", CC.GAME_PREFIX));
            return;
        }

        // Mélanger la liste des joueurs
        Collections.shuffle(alivePlayers);

        int assignedCount = 0;
        for (int i = 0; i < alivePlayers.size() - 1; i += 2) {
            GameProfile player1 = alivePlayers.get(i);
            GameProfile player2 = alivePlayers.get(i + 1);
            addAssign(player1, player2);
            assignedCount += 2;

            Bukkit.broadcastMessage(CC.prefix("§eLes joueurs §c" + player1.getName() + " §eet §c" + player2.getName() + " §esont maintenant assignés.", CC.GAME_PREFIX));
        }

        // Si nombre impair, le dernier joueur n'est pas assigné
        if (alivePlayers.size() % 2 == 1) {
            GameProfile lastPlayer = alivePlayers.get(alivePlayers.size() - 1);
            Bukkit.broadcastMessage(CC.prefix("§eLe joueur §c" + lastPlayer.getName() + " §en'a pas pu être assigné (nombre impair).", CC.GAME_PREFIX));
        }

        Bukkit.broadcastMessage(CC.prefix("§aAssignation automatique terminée ! §e" + assignedCount + " joueurs assignés.", CC.GAME_PREFIX));
    }

    private void tryReassignPlayer(GameProfile playerNeedingPartner) {
        // Chercher une personne en attente de réassignation ou non assignée
        GameProfile availablePlayer = null;

        // D'abord, chercher dans la liste d'attente
        if (!waitingForReassign.isEmpty()) {
            availablePlayer = waitingForReassign.getFirst();
            waitingForReassign.remove(availablePlayer);
        } else {
            // Sinon, chercher un joueur vivant non assigné
            List<GameProfile> alivePlayers = getAlivePlayers();
            for (GameProfile profile : alivePlayers) {
                if (!isAssigned(profile) && !profile.equals(playerNeedingPartner)) {
                    availablePlayer = profile;
                    break;
                }
            }
        }

        if (availablePlayer != null) {
            addAssign(playerNeedingPartner, availablePlayer);
            Bukkit.broadcastMessage(CC.prefix("§eLes joueurs §c" + playerNeedingPartner.getName() + " §eet §c" + availablePlayer.getName() + " §esont maintenant assignés.", CC.GAME_PREFIX));
        } else {
            // Aucun joueur disponible, ajouter à la liste d'attente
            waitingForReassign.add(playerNeedingPartner);
            if (playerNeedingPartner.getPlayer() != null) {
                playerNeedingPartner.getPlayer().sendMessage(CC.prefix("§eVous êtes en attente de réassignation...", CC.GAME_PREFIX));
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Player damager = event.getDamager() instanceof Player tmpPlayer ? tmpPlayer : event.getDamager() instanceof Projectile projectile &&
                projectile.getShooter() instanceof Player tmpPlayer ? tmpPlayer : null;
        if (damager == null) {
            return;
        }

        GameProfile playerProfile = gameEngine.getProfileHandler().getProfile(player);
        GameProfile damagerProfile = gameEngine.getProfileHandler().getProfile(damager);

        if (playerProfile == null || damagerProfile == null) {
            return;
        }

        if (noClean.getOrDefault(playerProfile, 0L) > System.currentTimeMillis()) {
            event.setCancelled(true);
            damager.sendMessage(CC.prefix("§cCe joueur est en no-clean, vous ne pouvez pas le frapper.", CC.GAME_PREFIX));
            return;
        }

        if (noClean.getOrDefault(damagerProfile, 0L) > System.currentTimeMillis()) {
            noClean.remove(damagerProfile);
        }

        if (isAssigned(playerProfile)) {
            if (!isAssigned(damagerProfile)) {
                event.setCancelled(true);
                damager.sendMessage(CC.prefix("§cVous ne pouvez pas vous battre contre §l" + player.getName() + "§c car il est assigné et vous ne l'êtes pas.", CC.GAME_PREFIX));
                return;
            }

            GameProfile assignedPartner = getAssignedPartner(playerProfile);
            if (assignedPartner != null && !assignedPartner.equals(damagerProfile)) {
                event.setCancelled(true);
                damager.sendMessage(CC.prefix("§cVous ne pouvez pas vous battre contre §l" + player.getName() + "§c car il est assigné à §l" + assignedPartner.getName() + "§c.", CC.GAME_PREFIX));
                return;
            }
        }

        if (isAssigned(damagerProfile)) {
            if (!isAssigned(playerProfile)) {
                event.setCancelled(true);
                damager.sendMessage(CC.prefix("§cVous ne pouvez pas vous battre contre §l" + player.getName() + "§c car vous êtes assigné et il ne l'est pas.", CC.GAME_PREFIX));
                return;
            }

            GameProfile assignedPartner = getAssignedPartner(damagerProfile);
            if (assignedPartner != null && !assignedPartner.equals(playerProfile)) {
                event.setCancelled(true);
                damager.sendMessage(CC.prefix("§cVous ne pouvez pas vous battre contre §l" + player.getName() + "§c car vous êtes assigné à §l" + assignedPartner.getName() + "§c.", CC.GAME_PREFIX));
            }
        }
    }

    @EventHandler
    public void onDeath(GameDeathPlayerEvent event) {
        GameProfile profile = event.getProfile();

        // Retirer de la liste d'attente si il y était
        waitingForReassign.remove(profile);

        if (isAssigned(profile)) {
            GameProfile assignedPartner = getAssignedPartner(profile);
            removeAssign(profile);

            Player assignedPlayer = assignedPartner.getPlayer();
            noClean.put(assignedPartner, System.currentTimeMillis() + 60 * 1000);
            if (assignedPlayer != null) {
                Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                    assignedPlayer.sendMessage(CC.prefix("§fTu es en §cno-clean§f pendant §l1 minute§f.", CC.GAME_PREFIX));
                }, 1);
            }

            // Essayer de réassigner le partenaire survivant après le no-clean
            Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                //tryReassignPlayer(assignedPartner);
            }, 20 * 5); // 5 secondes après la mort
        }
    }

    @Command(names = "assign")
    public void autoAssign(Player sender) {
        GameProfile senderProfile = gameEngine.getProfileHandler().getProfile(sender);
        if (!senderProfile.hasHostAccess()) {
            sender.sendMessage(CC.prefix("§cVous n'avez pas la permission d'utiliser cette commande.", CC.GAME_PREFIX));
            return;
        }

        autoAssignPlayers();
    }

    @Command(names = "forceassign")
    public void forceAssign(Player sender, @Param(name = "player1") Player player1, @Param(name = "player2") Player player2) {
        GameProfile senderProfile = gameEngine.getProfileHandler().getProfile(sender);
        if (!senderProfile.hasHostAccess()) {
            sender.sendMessage(CC.prefix("§cVous n'avez pas la permission d'utiliser cette commande.", CC.GAME_PREFIX));
            return;
        }

        GameProfile profile1 = gameEngine.getProfileHandler().getProfile(player1);
        GameProfile profile2 = gameEngine.getProfileHandler().getProfile(player2);
        if (profile1 == null || profile2 == null) {
            sender.sendMessage(CC.prefix("§cUn des joueurs n'existe pas ou n'est pas en jeu.", CC.GAME_PREFIX));
            return;
        }

        if (profile1 == profile2) {
            sender.sendMessage(CC.prefix("§cVous ne pouvez pas assigner le même joueur à lui-même.", CC.GAME_PREFIX));
            return;
        }

        removeAssign(profile1);
        removeAssign(profile2);

        addAssign(profile1, profile2);
        Bukkit.broadcastMessage(CC.prefix("§eLes joueurs §c" + profile1.getName() + " §eet §c" + profile2.getName() + " §esont maintenant assignés (force).", CC.GAME_PREFIX));
    }

    @Command(names = "cancelassigns")
    public void cancelAssign(Player sender) {
        GameProfile senderProfile = gameEngine.getProfileHandler().getProfile(sender);
        if (!senderProfile.hasHostAccess()) {
            sender.sendMessage(CC.prefix("§cVous n'avez pas la permission d'utiliser cette commande.", CC.GAME_PREFIX));
            return;
        }

        assigns.clear();
        waitingForReassign.clear();
        noClean.clear();

        Bukkit.broadcastMessage(CC.prefix("§eToutes les assignations ont été annulées.", CC.GAME_PREFIX));
    }
}