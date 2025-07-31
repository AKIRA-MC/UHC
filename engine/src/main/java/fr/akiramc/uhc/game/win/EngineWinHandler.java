package fr.akiramc.uhc.game.win;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.protocol.MessageSendPacket;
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
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.protocol.discord.Channel;
import fr.akiramc.shared.protocol.discord.DiscordMessagePacket;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerHandler;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.defaults.RoleStatisticData;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.win.WinHandler;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.color.WrappedColor;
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

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        
        Map<Object, Integer> winConditions = new HashMap<>();

        for (UUID uuid : gameHandler.getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }

            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
            Object winKey = gameProfile.getTeam();
            
            if (winKey != null) {
                winConditions.put(winKey, winConditions.getOrDefault(winKey, 0) + 1);
            } else {
                winConditions.put(gameProfile, winConditions.getOrDefault(gameProfile, 0) + 1);
            }
        }

        if (winConditions.size() != 1) {
            return;
        }

        Object winner = winConditions.keySet().iterator().next();

        if (winner instanceof Team team && team.getCamp() != null) {
            Camp camp = team.getCamp();

            if (camp.isSolo()) {
                long members = team.getMembers().stream().filter(GameProfile::isAlive).count();

                if (members != 1) {
                    return;
                }
            }
        }

        if (module.isCancelVictory(winner)) {
            return;
        }

        this.setWon(true);
        
        announceVictory(winner, module);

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
            if (winner instanceof Team team) {
                winData.setTeamName(team.getPrefix() + team.getName());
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

                    API.getProfileHandler().saveProfile(loadedProfile);
                });
            }

            API.getMatchHandler().saveMatch(matchData);
            TextComponent textComponent = new TextComponent(CC.prefix("Un §erésumé§f de la partie est disponible. §e[§6≡ §eRésumé]", CC.GAME_PREFIX));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/match " + matchData.getId().toString()));
            Bukkit.spigot().broadcast(textComponent);
        }

        for (EngineGameProfile profile : gameEngine.getProfileHandler().getProfiles()) {
            handleExperience(profile, module);
        }

        ServerHandler serverHandler = API.getServerHandler();
        ServerData serverData = serverHandler.getServer(Bukkit.getIp(), Bukkit.getPort());
        if (!ClientAPI.DEV && !serverData.getId().contains("-Dev") && !gameHandler.isCancelledShutdown()) {
            Bukkit.broadcastMessage(CC.prefix("§7Vous serez renvoyé au Lobby dans 1 minute...", CC.UHC_PREFIX));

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

    private void handleExperience(EngineGameProfile profile, Module module) {
        boolean alive = profile.isAlive();

        int participationExperience = 10;
        int deathsBeforePlayerExperience = 0;

        int assistsExperience = profile.getAssists() * 25;
        int killExperience = profile.getKills() * 40;
        int victoryExperience = alive ? 250 : 0;

        int correctColorExperience = 0;

        for (EngineGameProfile engineGameProfile : gameEngine.getProfileHandler().getProfiles()) {
            if (engineGameProfile.hasPlayed() && !engineGameProfile.isAlive()) {
                if (alive || engineGameProfile.getDeathTime() < profile.getDeathTime()) {
                    deathsBeforePlayerExperience += 5;
                }

                if (module.hasRoles()) {
                    WrappedColor color = engineGameProfile.getColor().getColor(engineGameProfile);
                    if (color != null && profile.getTeam() != null && color.getChatColor() == profile.getTeam().getBaseColor()) {
                        correctColorExperience += 10;
                    }
                }
            }
        }

        int totalExperience = participationExperience + deathsBeforePlayerExperience + assistsExperience + killExperience + victoryExperience + correctColorExperience;
        if (totalExperience <= 0) {
            return;
        }

        BukkitAPI.getPlayerHandler().addExperience(profile.getUniqueId(), totalExperience, "experience_uhc_game");
    }

    private void announceVictory(Object winner, Module module) {
        Collection<EngineGameProfile> validProfiles = gameEngine.getProfileHandler().getProfiles()
                .stream()
                .filter(EngineGameProfile::hasPlayed)
                .toList();
        EngineGameHandler gameHandler = gameEngine.getGameHandler();

        Map<Team, String> teamText = new HashMap<>();

        for (GameProfile profile : validProfiles) {
            Team team = profile.getTeam();
            if (team != null) {
                teamText.put(team, "\n  " + team.getBaseColor() + "§l┃ " + team.getPrefix() + "§l" + team.getName());
            }
        }

        StringBuilder ffaPlayers = new StringBuilder();

        for (GameProfile profile : validProfiles) {
            Team team = profile.getTeam();
            if (team != null) {
                Role role = profile.getRole();

                String text = teamText.get(team);
                text += "\n" + "  " + team.getBaseColor() + "▪ §f" + team.getPrefix() + (profile.isAlive() ? "" : "§m") + profile.getName() +
                        "§r §7(§c" + profile.getKills() + "§7)" + (role != null ? " §8» " + team.getBaseColor() + role.getName() : "");
                teamText.put(team, text);
            } else {
                ffaPlayers.append("\n").append("  §f▪ §f").append(profile.isAlive() ? "" : "§m").append(profile.getName())
                        .append("§r §7(§c").append(profile.getKills()).append("§7)");
            }
        }

        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        Bukkit.broadcastMessage(" ");
        
        if (winner instanceof GameProfile winnerProfile) {
            Bukkit.broadcastMessage(" §8» §6§lVictoire §7▪ §e§l" + winnerProfile.getName());
        } else if (winner instanceof Team winnerTeam) {
            Bukkit.broadcastMessage(" §8» §6§lVictoire §7▪ " + winnerTeam.getPrefix() + ChatColor.BOLD + winnerTeam.getName());
        } else {
            Bukkit.broadcastMessage(" §8» §6§lVictoire §7▪ §c§lIndéterminée");
        }

        teamText = teamText.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getKey().getMembers().size(), e1.getKey().getMembers().size()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (e1, _) -> e1, LinkedHashMap::new));

        for (Map.Entry<Team, String> entry : teamText.entrySet()) {
            String text = entry.getValue();
            if (text != null && !text.trim().isEmpty()) {
                Bukkit.broadcastMessage(text);
            }
        }

        if (!ffaPlayers.isEmpty()) {
            Bukkit.broadcastMessage(ffaPlayers.toString());
        }

        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        Bukkit.broadcastMessage(" ");
        if (module.hasRoles()) {
            Bukkit.broadcastMessage(" §8» §6§lRésumé §7▪ §e§l" + module.getName());
        } else {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                boolean won = gameHandler.getPlayers().contains(onlinePlayer.getUniqueId());

                String msg = !won ? "§4§l» §c§lDEFAITE §4§l«" : "§2§l» §a§lVICTOIRE §2§l«";
                onlinePlayer.sendMessage("               " + msg);
            }
        }
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("  §7■ §eDurée: §b§l" + TimeUtil.niceTimeOM(gameHandler.getDuration()) + " §8- §eJoueurs: §b§l" +
                gameHandler.getPlayers().size() + "§7/§b" + validProfiles.size());

        Pair<GameProfile, Integer> topKiller = module.getTopKiller();
        Pair<GameProfile, Integer> topDamager = module.getTopDamager();

        if (topKiller != null) {
            Bukkit.broadcastMessage("  §7■ §eTop killer: §b§l" + topKiller.getLeft().getName() + " §8- §eKills: §a§l" + topKiller.getRight());
        }

        if (topDamager != null) {
            Bukkit.broadcastMessage("  §7■ §eTop dégâts: §b§l" + topDamager.getLeft().getName() + " §8- §eDégâts: §a§l" + topDamager.getRight());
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

            String victoryMessage;
            if (winner instanceof GameProfile winnerProfile) {
                victoryMessage = "§bLe joueur §e§l" + winnerProfile.getName() +
                    " §bremporte la victoire !";
            } else if (winner instanceof Team winnerTeam) {
                String name = winnerTeam.getCamp() != null ? "du camp des" : "de l'équipe";
                victoryMessage = "§fVictoire " + name + " §7" + winnerTeam.getPrefix() + "§l" + winnerTeam.getName() +
                    " §7(§a§l" + gameHandler.getPlayers().size() + "§7/§a" + validProfiles.size() + "§7)";
            } else {
                victoryMessage = "§fVictoire indéterminée §7(§a§l" + gameHandler.getPlayers().size() + "§7/§a" + validProfiles.size() + "§7)";
            }
            
            Title.sendTitle(player, 10, 100, 10, "§a§lFIN DE PARTIE", victoryMessage);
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
