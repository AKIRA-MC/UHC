package fr.akiramc.uhc.team;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.profile.info.plate.ProfilePlate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;

import java.util.*;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineTeam implements Team {
    private final UUID uniqueId = UUID.randomUUID();
    private final int index;

    private final String name;
    private final ChatColor chatColor;
    private final DyeColor dyeColor;
    private final String symbol;
    private final boolean invisible;
    private ProfilePlate plate = null;

    private final List<UUID> members = new ArrayList<>();

    @Override
    public void addMember(UUID uuid) {
        this.members.add(uuid);
    }

    @Override
    public void removeMember(UUID uuid) {
        members.remove(uuid);
    }

    @Override
    public String getGroupName() {
        return (invisible ? "-" : "") + index + chatColor.toString() + (symbol == null || symbol.isBlank() || symbol.isEmpty() ? "" : symbol + " ") + name;
    }

    @Override
    public ItemStack getBanner() {
        ItemStack banner = new ItemStack(Material.BANNER);
        BannerMeta meta = (BannerMeta) banner.getItemMeta();
        meta.setBaseColor(dyeColor);
        banner.setItemMeta(meta);
        return banner;
    }

    @Override
    public List<UUID> getMembers() {
        return Collections.unmodifiableList(members);
    }

    @Override
    public String getPrefix() {
        return chatColor + (symbol == null || symbol.isBlank() || symbol.isEmpty() ? "" : symbol + " ");
    }

    @Override
    public boolean isAlive() {
        return members.stream().anyMatch(uuid -> GameAPI.getGameHandler().getPlayers().contains(uuid));
    }
}
