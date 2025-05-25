package fr.akiramc.uhc.game.team;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.module.camp.Camp;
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
public class Team implements Camp {
    private final String id;
    private final String name;

    private final ChatColor baseColor;
    private final DyeColor dyeColor;

    private final String prefix;
    private final String symbol;

    private final boolean invisible;

    private final Inventory inventory;
    private final Map<UUID, TeamMember> members = new HashMap<>();
    private ProfilePlate plate = null;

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

    private boolean hasSymbol() {
        return symbol != null && !symbol.isEmpty() && !symbol.isBlank();
    }

    public final void addMember(UUID uuid) {
        if (members.containsKey(uuid)) {
            return;
        }
        this.members.put(uuid, new TeamMember(this, uuid));
    }

    public final void removeMember(UUID uuid) {
        members.remove(uuid);
    }

    public String getGroupName() {
        String groupName = (invisible ? "-" : "") + "z" + baseColor.getChar() + name;
        if (groupName.length() > 16) {
            groupName = groupName.substring(0, 16);
        }
        return groupName;
    }

    public ItemStack getBanner() {
        ItemStack banner = new ItemStack(Material.BANNER);
        BannerMeta meta = (BannerMeta) banner.getItemMeta();
        meta.setBaseColor(dyeColor);
        banner.setItemMeta(meta);
        return banner;
    }

    public List<TeamMember> getMembers() {
        return List.copyOf(members.values());
    }

    public boolean isAlive() {
        return members.keySet().stream().anyMatch(uuid -> GameAPI.getGameHandler().getPlayers().contains(uuid));
    }

    @Override
    public ChatColor getColor() {
        return baseColor;
    }

    @Override
    public ChatColor getDarkColor() {
        return baseColor;
    }

    @Override
    public ItemStack getDisplay() {
        return this.getBanner();
    }

    @Override
    public boolean isSolo() {
        return false;
    }

    @Override
    public boolean isDisplayAsSolo() {
        return false;
    }
}
