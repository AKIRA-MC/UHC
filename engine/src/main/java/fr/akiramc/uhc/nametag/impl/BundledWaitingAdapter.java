package fr.akiramc.uhc.nametag.impl;

import fr.akiramc.bukkit.nametag.BufferedNametag;
import fr.akiramc.bukkit.nametag.HealthView;
import fr.akiramc.bukkit.nametag.NametagAdapter;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.list.MysteryTeamsScenario;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.game.team.TeamHandler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class BundledWaitingAdapter implements NametagAdapter {
    private final GameEngine gameEngine;

    private final Map<Rank, String> alphabetRank = new HashMap<>();

    public BundledWaitingAdapter(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        List<Rank> allRanks = new ArrayList<>(API.getRankHandler().getRanks());
        allRanks.sort(Comparator.comparingInt(Rank::getWeight).reversed());

        String alphabet = "abcdefghijklmnopqrstuvwxyz";
        for (Rank allRank : allRanks) {
            alphabetRank.put(allRank, alphabet.substring(0, 1));
            alphabet = alphabet.substring(1);
        }
    }

    @Override
    public List<BufferedNametag> getPlate(Player player) {
        List<BufferedNametag> nametags = new ArrayList<>();

        TeamHandler teamHandler = gameEngine.getGameHandler().getTeamHandler();
        MysteryTeamsScenario mysteryTeams = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);
            Profile profile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (profile == null) {
                continue;
            }

            Rank rank = profile.getDisplayRank();


            String prefixFormatted = rank.getPrefix() + (rank.isSpaceAfterPrefix() ? " " : "");
            String groupName = alphabetRank.get(rank) + profile.getDisplayName();

            if (groupName.length() > 16) {
                groupName = groupName.substring(0, 16);
            }

            if (!teamHandler.hasTeams() && mysteryTeams == null) {
                nametags.add(new BufferedNametag(groupName,
                        prefixFormatted, profile.getStaff().isStaff() ? " §8[§c§lS§8]" : "",
                        false, true, profile.getDisplayName()));
            } else {
                Team team = gameProfile.getTeam();

                if (team == null) {
                    nametags.add(new BufferedNametag(groupName,
                            prefixFormatted, profile.getStaff().isStaff() ? " §8[§c§lS§8]" : "",
                            false, true, profile.getDisplayName()));
                    continue;
                }

                nametags.add(new BufferedNametag(team.getGroupName(), team.getPrefix(), "", false, true, onlinePlayer.getDisplayName()));
            }
        }

        return nametags;
    }

    @Override
    public HealthView showHealthBelowName(Player player) {
        return null;
    }
}
