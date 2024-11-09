package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.utils.GlobalUtils;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public abstract class ItemPower extends Power {
    public static final String RIGHT_CLICK = "§8▎ §7Clic-droit";
    public static final String LEFT_CLICK = "§8▎ §7Clic-gauche";
    public static final String IN_HAND = "§8▎ §7Item en main";

    private boolean given = true;
    private boolean glint = false;

    public ItemPower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }

    public abstract Material getMaterial();

    public void onGive(Player player) {
    }

    public void setGlint(boolean glint) {
        this.glint = glint;
    }

    public boolean hasGlint() {
        return glint;
    }

    public boolean onPreInteraction(Player player) {
        return false;
    }

    public int getData() {
        return 0;
    }

    public boolean isGlow() {
        return true;
    }

    public boolean isGive() {
        return true;
    }

    public boolean isCancelInteraction(Player player) {
        return true;
    }

    public boolean isOnlySneaking() {
        return false;
    }

    public boolean isSneakDisabled() {
        return false;
    }

    public boolean isHideItemFlags() {
        return !this.getMaterial().name().contains("SWORD") && this.getMaterial() != Material.BOW;
    }

    public boolean isShowCooldown() {
        return true;
    }

    public int getPlayerGlowingDistance() {
        return -1;
    }

    public ItemStack getItemStack() {
        return this.format(this.getMaterial(), this.getPowerName()).toItemStack();
    }

    public boolean isGiven() {
        return given;
    }

    public void setGiven(boolean given) {
        this.given = given;
    }

    public int first(Player player) {
        int i = 0;
        for (ItemStack content : player.getInventory().getContents()) {
            if (content != null && isSimilar(content)) {
                return i;
            }
            i++;
        }

        return -1;
    }

    public boolean isSimilar(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName()) {
            return false;
        }

        String targetName = itemStack.getItemMeta().getDisplayName();
        String powerName = getFormattedName();

        return this.getMaterial() == itemStack.getType() && targetName.equals(powerName);
    }

    protected String getFormattedName() {
        return "§8» " + getColor() + "§l" + getPowerName() + " §8«";
    }

    protected ItemBuilder format(ItemStack it) {
        ItemBuilder itemBuilder = new ItemBuilder(it).setDurability(this.getData()).setName(getFormattedName());
        if (this.isGlow()) {
            itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
        }

        if (this.isHideItemFlags()) {
            itemBuilder.hideItemFlags();
        }

        itemBuilder.addLoreLine("");
        List<String> description = new ArrayList<>();
        description.add("");
        for (String s : getDescription()) {
            for (String s1 : GlobalUtils.formatLineList(s, 40, 40, 4)) {
                description.add("§f" + s1);
            }
        }
        description.add("");
        itemBuilder.setLore(description);

        return itemBuilder;
    }

    protected ItemBuilder format(Material material, String name) {
        return format(new ItemStack(material));
    }

    public static boolean isPowerName(String name) {
        return name.startsWith("§8» §") && name.endsWith(" §8«");
    }
}
