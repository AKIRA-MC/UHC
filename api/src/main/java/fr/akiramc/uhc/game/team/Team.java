package fr.akiramc.uhc.game.team;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.plate.ProfilePlate;
import fr.akiramc.uhc.utils.ColorUtils;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;

import java.util.*;
import java.util.List;

@Getter
@Setter
public class Team {
    private final String id;
    private final String name;

    private final ChatColor baseColor;
    private final DyeColor dyeColor;

    private final String prefix;
    private final String symbol;

    private final boolean invisible;

    private final Inventory inventory;
    private ProfilePlate plate = null;

    private Camp camp = null;

    public Team(Camp camp) {
        this(camp.getName(), camp.getColor(), true);
        this.camp = camp;
    }

    public Team(String name, ChatColor baseColor, boolean invisible, ChatColor... chatColor) {
        this(name, baseColor, invisible, null, chatColor);
    }

    public Team(String name, ChatColor baseColor, boolean invisible, String symbol, ChatColor... chatColor) {
        this.name = name;
        this.baseColor = baseColor;
        this.symbol = symbol;
        this.invisible = invisible;
        this.dyeColor = ColorUtils.getDyeByColor(baseColor);
        this.inventory = Bukkit.createInventory(null, 9 * 4, "Team Inventory - " + name);

        StringBuilder builder = new StringBuilder();
        builder.append(baseColor)
                .append(!hasSymbol() ? "" : symbol);
        for (ChatColor color : chatColor) {
            builder.append(color);
        }

        if (hasSymbol()) {
            builder.append(" ");
        }

        this.prefix = builder.toString();
        this.id = (this.hasSymbol() ? symbol + "_" : "") + this.name.replace(" ", "_");
    }

    public Team(ChatColor baseColor, boolean invisible, String symbol, ChatColor... chatColor) {
        this.name = ColorUtils.getAllNamesByColor(baseColor);
        this.baseColor = baseColor;
        this.symbol = symbol;
        this.invisible = invisible;
        this.dyeColor = ColorUtils.getDyeByColor(baseColor);
        this.inventory = Bukkit.createInventory(null, 9 * 4, "Team Inventory - " + name);

        StringBuilder builder = new StringBuilder();
        builder.append(baseColor)
                .append(!hasSymbol() ? "" : symbol);
        for (ChatColor color : chatColor) {
            builder.append(color);
        }

        if (hasSymbol()) {
            builder.append(" ");
        }

        this.prefix = builder.toString();
        this.id = (this.hasSymbol() ? symbol + "_" : "") + this.name.replace(" ", "_");
    }

    public boolean hasSymbol() {
        return symbol != null && !symbol.isEmpty() && !symbol.isBlank();
    }

    public String getGroupName() {
        int symbol = hasSymbol() ? this.symbol.charAt(0) : ' ';
        String groupName = (invisible ? "-" : "") + "z" + baseColor.getChar() + name + symbol;
        if (groupName.length() > 16) {
            groupName = groupName.substring(0, 16);
        }
        return groupName;
    }

    public boolean isAlive() {
        return getMembers().stream().
                anyMatch(GameProfile::isAlive);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Team team = (Team) obj;
        return Objects.equals(id, team.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public List<GameProfile> getMembers() {
        List<GameProfile> members = new ArrayList<>();

        for(GameProfile profile : GameAPI.getProfileHandler().getProfiles()) {
            if (profile.getTeam() != null && profile.getTeam().equals(this)) {
                members.add(profile);
            }
        }

        return members;
    }
}
