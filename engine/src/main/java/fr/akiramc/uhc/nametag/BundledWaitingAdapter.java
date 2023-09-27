package fr.akiramc.uhc.nametag;

import com.mojang.authlib.yggdrasil.response.User;
import fr.akiramc.bukkit.nametag.BufferedNametag;
import fr.akiramc.bukkit.nametag.NametagAdapter;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.Rank;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class BundledWaitingAdapter implements NametagAdapter {
    private final Map<Rank, String> alphabetRank = new HashMap<>();

    public BundledWaitingAdapter() {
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

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Profile profile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (profile == null) {
                continue;
            }

            Rank rank = profile.getRanks().getActiveGrant().getRank();

            String prefixFormatted = rank.getPrefix() + (rank.isSpaceAfterPrefix() ? " " : "");
            nametags.add(new BufferedNametag(alphabetRank.get(rank) + onlinePlayer.getUniqueId().toString().substring(0, 6), "§" +
                    alphabetRank.get(rank) + prefixFormatted, " §8[§71§8]", false, true, onlinePlayer.getName()));
        }

        return nametags;
    }

    @Override
    public boolean showHealthBelowName(Player player) {
        return false;
    }
}
