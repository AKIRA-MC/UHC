package fr.akiramc.uhc.game.win;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.server.command.StopCommand;
import fr.akiramc.bukkit.util.SpigotLogFetcher;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.hastebin.HasteBin;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.match.win.MatchWinData;
import fr.akiramc.shared.mode.impl.UHCMode;
import fr.akiramc.shared.protocol.discord.Channel;
import fr.akiramc.shared.protocol.discord.DiscordMessagePacket;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.defaults.RoleStatisticData;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.win.WinHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.team.Team;
import fr.akiramc.uhc.utils.Random;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.util.Vector;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
public class EngineWinHandler implements WinHandler {
    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    private boolean won = false;

    public EngineWinHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;
    }

    @Override
    public void attemptWin() {
        if (won) {
            return;
        }

        List<GameProfile> validProfiles;
        Map<Camp, String> campText = null;
        Team winnersTeam = null;
        Camp winners = null;
        Module module = gameEngine.getModuleHandler().getCurrentModule();
        if (module.hasTeam()) {
            List<Team> teamsAlive = gameEngine.getGameHandler().getTeamHandler().getTeams().stream().filter(Team::isAlive).toList();
            if (teamsAlive.size() != 1) {
                return;
            }

            validProfiles = gameEngine.getProfileHandler().getProfiles().stream()
                    .filter(profile -> profile.getDeathLocation() != null)
                    .collect(Collectors.toList());
            winnersTeam = teamsAlive.get(0);
            this.setWon(true);
        } else {
            HashMap<Camp, Integer> camps = new HashMap<>();
            for (UUID uuid : gameHandler.getPlayers()) {
                Player player = Bukkit.getPlayer(uuid);
                if (player == null) {
                    continue;
                }

                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
                Camp camp = gameProfile.getCamp();
                Role role = gameProfile.getRole();

                if (role != null && camp != null) {
                    camps.put(camp, camps.getOrDefault(camp, 0) + 1);
                }
            }

            // if there's more than 1 camp, nobody is currently winning
            if (camps.size() != 1) {
                return;
            }

            for (Camp camp1 : camps.keySet()) {
                winners = camp1;
                break;
            }

            if (winners == null || (winners.isSolo() && camps.get(winners) > 1)) {
                return;
            }

            this.setWon(true);

            validProfiles = gameEngine.getProfileHandler().getProfiles().stream()
                    .filter(profile -> profile.getRole() != null && profile.getCamp() != null)
                    .collect(Collectors.toList());

            campText = new HashMap<>();
            for (Camp camp : module.getCamps()) {
                campText.put(camp, "\n  " + camp.getDarkColor() + "§l┃ " + camp.getColor() + "§l" + camp.getName());
            }

            for (GameProfile profile : validProfiles) {
                if (profile.getCamp() == null) {
                    continue;
                }

                Camp camp = profile.getCamp();
                String text = campText.get(camp);
                text += "\n" + "  " + camp.getColor() + "▪ §f" + camp.getColor() + (profile.isAlive() ? "" : "§m") + profile.getName() +
                        "§r §7(§c" + profile.getKills() + "§7): " + profile.getRole().getName();

                campText.put(profile.getCamp(), text);
            }
        }

        if (module.isCancelVictory(winners, winnersTeam)) {
            return;
        }

        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        Bukkit.broadcastMessage(" ");
        if (winners == null) {
            GameProfile winner = gameHandler.getPlayers().isEmpty() ? null : gameEngine.getProfileHandler().getProfile(gameHandler.getPlayers().get(0));
            String winnerText = winnersTeam == null ? winner == null ? "§c§lPersonne" :
                    "§f§l" + winner.getName() : winnersTeam.getBaseColor() + "§lÉquipe " + winnersTeam.getPrefix() + "§l" + winnersTeam.getName();
            Bukkit.broadcastMessage(" §8» §6§lVictoire §7▪ §e§l" + winnerText);
        } else {
            Bukkit.broadcastMessage(" §8» §6§lVictoire §7▪ " + winners.getColor() + ChatColor.BOLD + winners.getName());
        }

        if (campText != null) {
            for (Camp camp : module.getCamps()) {
                if (campText.get(camp).isEmpty()) {
                    continue;
                }

                Bukkit.broadcastMessage(campText.get(camp));
            }
        }

        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §8» §6§lRésumé §7▪ §e§l" + module.getName());
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("  §7■ §eDurée: §6§l" + TimeUtil.niceTimeOM(gameHandler.getDuration()) + " §8- §eJoueurs: §6§l" +
                gameHandler.getPlayers().size() + "§7/§6" + validProfiles.size());

        Pair<GameProfile, Integer> topKiller = module.getTopKiller();
        Pair<GameProfile, Integer> topDamager = module.getTopDamager();

        if (topKiller != null) {
            Bukkit.broadcastMessage("  §7■ §eTop killer: §6§l" + topKiller.getLeft().getName() + " §8- §eKills: §c§l" + topKiller.getRight());
        }

        if (topDamager != null) {
            Bukkit.broadcastMessage("  §7■ §eTop dégâts: §6§l" + topDamager.getLeft().getName() + " §8- §eDégâts: §c§l" + topDamager.getRight() + "§4❤");
        }

        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §7[§a§l?§7] §f§lBesoin de plus d'informations ?");

        TextComponent matchHistory = new TextComponent(" §3[§b✎ Historique§3]");
        matchHistory.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/matchhistory"));

        TextComponent statistics = new TextComponent(" §6[§e☰ Statistiques§6]");
        statistics.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/stats"));

        Bukkit.spigot().broadcast(matchHistory, statistics);
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");

        for (Player player : Bukkit.getOnlinePlayers()) {
            spawnFireworks(player.getLocation(), 5);

            if (winners == null) {
                GameProfile winner = gameHandler.getPlayers().isEmpty() ? null : gameEngine.getProfileHandler().getProfile(gameHandler.getPlayers().get(0));
                String winnerText = winnersTeam == null ? winner == null ? "de §cPersonne" :
                        "de §6" + winner.getName() : winnersTeam.getPrefix() + "§l" + winnersTeam.getName();
                Title.sendTitle(player, 10, 100, 10, "§6§lFIN DE PARTIE", "§fVictoire de l'équipe " + winnerText);
            } else {
                Title.sendTitle(player, 10, 100, 10, "§6§lFIN DE PARTIE", "§fVictoire du camp des " + winners.getColor() + "§l" +
                        winners.getName() + " §7(§a§l" + gameHandler.getPlayers().size() + "§7/§a" + validProfiles.size() + "§7)");
            }
        }

        long currentTime = System.currentTimeMillis();
        long endTime = currentTime - gameHandler.getStartTime();
        module.onEnd(endTime);
        UHCMode mode = API.getModeHandler().getMode(module.getModeId());
        if (module.mustSaveMatch(endTime) && mode.getStatistics().isEnable()) {
            MatchData<? extends Match> matchData = module.getMatchData();

            if (matchData == null || !(matchData.getMatch() instanceof MatchUHC matchUHC)) {
                return;
            }

            matchUHC.setStartTime(gameHandler.getStartTime());
            matchUHC.setEndTime(currentTime);
            matchUHC.setGameName(gameHandler.getGameConfiguration().getName());
            matchUHC.setHostUniqueId(gameHandler.getHost());

            MatchWinData winData = matchUHC.getWinData();

            winData.addAllWinners(new HashSet<>(gameHandler.getPlayers()));
            if (winners != null) {
                winData.setTeamName(winners.getColor().toString() + winners.getName());
            } else if (winnersTeam != null) {
                winData.setTeamName(winnersTeam.getName());
            } else {
                GameProfile winner = gameHandler.getPlayers().isEmpty() ? null : gameEngine.getProfileHandler().getProfile(gameHandler.getPlayers().get(0));
                winData.setTeamName(winner == null ? null : "§6" + winner.getName());
            }

            for (UUID uuid : gameHandler.getPlayingPlayers()) {
                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(uuid);

                if (gameProfile.isNPC()) {
                    continue;
                }

                MatchUHCProfile matchProfile = gameProfile.getMatchProfile();
                if (!gameProfile.hasPlayed() || matchProfile == null) {
                    continue;
                }


                gameProfile.incrementMatchStatistics();

                if (winners != null && (gameProfile.getRole() == null || gameProfile.getCamp() == null)) {
                    continue;
                }

                if (winnersTeam != null && (!gameProfile.isAlive() && gameProfile.getDeathLocation() == null)) {
                    continue;
                }

                matchUHC.addProfile(matchProfile);

                API.getStatisticsHandler().loadModel(uuid, statisticModel -> {
                    StatisticData statisticData = mode.getStatistics().getStatistic(statisticModel);
                    if (statisticData instanceof RoleStatisticData roleStatisticData) {
                        gameProfile.incrementRoleStatistics(roleStatisticData);
                    } else {
                        gameProfile.incrementDefaultStatistics(statisticData);
                    }
                    API.getStatisticsHandler().updateModel(uuid, statisticModel);
                });

                API.getProfileHandler().loadProfile(uuid, loadedProfile -> {
                    if (loadedProfile == null) {
                        return;
                    }

                    module.onSave(gameProfile, loadedProfile);

                    loadedProfile.getMatch().addMatchId(matchData.getId());
                    API.getProfileHandler().saveProfile(loadedProfile);
                });
            }

            API.getMatchHandler().saveMatch(matchData);
            TextComponent textComponent = new TextComponent(CC.prefix("Un §erésumé§f de la partie est disponible. §e[§6≡ §eRésumé]", CC.GAME_PREFIX));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/match " + matchData.getId().toString()));
            Bukkit.spigot().broadcast(textComponent);
        }

        ServerHandler serverHandler = API.getServerHandler();
        ServerData serverData = serverHandler.getServer(Bukkit.getIp(), Bukkit.getPort());
        if (!ClientAPI.DEV && !serverData.getId().contains("-Dev") && !gameHandler.isCancelledShutdown()) {
            Bukkit.broadcastMessage(CC.prefix("§cLa partie est terminée, le serveur va s'arrêter dans §c§lquelques minutes§c.", CC.UHC_PREFIX));

            BukkitAPI.getExecutorService().execute(() -> {
                long discordCurrentTime = System.currentTimeMillis();
                String serverName = serverData.getId();
                String discordTimeStamp = "<t:" + discordCurrentTime / 1000 + ">";
                String serverDisplay = serverName == null ? "" : " (" + serverName + " | HOST-" + serverData.getServerId().substring(0, 6) + ")";

                String fullMessage = "> " + discordTimeStamp + serverDisplay + " `" + gameHandler.getHostProfile().getName() + "`";


                try {
                    File logsFile = new File(Bukkit.getWorldContainer().getAbsolutePath().replace("/./", "/") + "/logs");
                    StringBuilder logs = SpigotLogFetcher.fetchLog(logsFile);
                    String url = HasteBin.paste(logs.toString());

                    fullMessage = fullMessage + " [Lien vers les logs]" + "(" + url + ")" + " (Suppression <t:" + (discordCurrentTime / 1000 + 300) + ":R>)";

                    API.getProtocolHandler().sendPacket(new DiscordMessagePacket(
                            Channel.LOGS_SERVERS,
                            fullMessage
                    ));

                    Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                        Bukkit.getOnlinePlayers().forEach(player -> player.kickPlayer("§cArrêt du serveur..."));

                        StopCommand.sendDiscordMessage(null);

                        serverHandler.setStopped(true);
                        serverHandler.removeServer(Bukkit.getIp(), Bukkit.getPort());

                        Bukkit.shutdown();
                    }, 20 * 60 * 5);
                } catch (Exception e) {
                    fullMessage = fullMessage + " Le serveur est dans l'incapacité de récupérer les logs, veuillez les récupérer manuellement. (<@&1124016681505800272>)";

                    API.getProtocolHandler().sendPacket(new DiscordMessagePacket(
                            Channel.LOGS_SERVERS,
                            fullMessage
                    ));
                }
            });


        }
    }

    @Override
    public void spawnFireworks(Location location, int amount) {
        Firework fw = (Firework) location.getWorld().spawnEntity(location, EntityType.FIREWORK);
        FireworkMeta fwm = fw.getFireworkMeta();

        fwm.setPower(2);
        fwm.addEffect(FireworkEffect.builder().withColor(Color.LIME).flicker(true).build());

        fw.setFireworkMeta(fwm);
        fw.detonate();

        for (int i = 0; i < amount; i++) {
            Location newLocation = location.add(new Vector(Random.RANDOM.nextDouble() - 0.5, 0, Random.RANDOM.nextDouble() - 0.5).multiply(5));
            Firework fw2 = (Firework) location.getWorld().spawnEntity(newLocation, EntityType.FIREWORK);
            fw2.setFireworkMeta(fwm);
        }
    }
}
