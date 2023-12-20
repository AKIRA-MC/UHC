package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.utils.GlobalUtils;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public abstract class ItemPower extends Power {
    public static final String RIGHT_CLICK = "§8[§7Clic-droit§8] §f";
    public static final String LEFT_CLICK = "§8[§7Clic-gauche§8] §f";
    public static final String IN_HAND = "§8[§7Item en main§8] §f";

    public ItemPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }

    /**
     * @return l'item qui permet d'activer le pouvoir
     */
    public ItemStack getItemStack() {
        return this.format(this.getMaterial(), this.getPowerName()).toItemStack();
    }

    /**
     * Permet de savoir si l'item est similaire à celui du pouvoir
     *
     * @param itemStack l'item à comparer
     * @return true si l'item est similaire à celui du pouvoir
     */
    public boolean isSimilar(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName())
            return false;

        String targetName = removeClickFormat(itemStack.getItemMeta().getDisplayName());
        String powerName = "§6§l" + this.getPowerName();

        return this.getMaterial() == itemStack.getType() && targetName.equals(powerName);
    }

    public Material getMaterial() {
        return Material.NETHER_STAR;
    }

    public boolean handlePreInteraction(Player player) {
        return false;
    }

    public int getData() {
        return 0;
    }

    /**
     * Permet de formater l'item en ajoutant le type de clic à la fin du nom
     *
     * @param it   l'item à formater
     * @param name le nom du pouvoir
     * @return l'item formaté
     */
    protected ItemBuilder format(ItemStack it, String name) {
        ItemBuilder itemBuilder = new ItemBuilder(it).setDurability(this.getData()).setName("§6§l" + name + " §8▪ §f" + this.getClickFormat());
        if (this.shouldGlow()) {
            itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
        }

        if (this.shouldHideItemFlags()) {
            itemBuilder.hideItemFlags();
        }

        itemBuilder.addLoreLine(" ");
        List<String> description = new ArrayList<>();
        for (String s : getDescription()) {
            for (String s1 : GlobalUtils.formatLineList(s, 52, 52, 0)) {
                description.add("§f" + s1);
            }
        }
        itemBuilder.setLore(description);

        return itemBuilder;
    }

    public boolean shouldGlow() {
        return true;
    }

    public String getClickFormat() {
        if (this instanceof LeftClickPower || this instanceof LeftClickPlayerPower || this instanceof PlayerDamagePower) {
            return "Clic-gauche";
        }

        if (this instanceof RightClickPower || this instanceof RightClickPlayerPower) {
            return "Clic-droit";
        }

        return "Clic";
    }

    protected String removeClickFormat(String name) {
        String[] split = name.split(" §8▪ §f");

        if (split.length == 2) {
            return split[0];
        }

        return name;
    }

    /**
     * Permet de formater l'item en ajoutant le type de clic à la fin du nom
     *
     * @param material le type de l'item
     * @param name     le nom du pouvoir
     * @return l'item formaté
     */
    protected ItemBuilder format(Material material, String name) {
        return format(new ItemStack(material), name);
    }

    /**
     * Permet de savoir si le pouvoir doit être donné au joueur.
     * Si la méthode retourne false alors l'item ne sera pas donné au joueur lors de l'annonce des rôles.
     *
     * @return true si le pouvoir doit être donné au joueur
     */
    public boolean shouldGiveAtDistribution() {
        return true;
    }

    /**
     * Permet de savoir si l'interaction avec l'item doit être annulée.
     * Par exemple, si l'item est une canne à pêche, alors le clic-droit ne lancera pas la canne à pêche.
     *
     * @param player le joueur qui a fait l'interaction
     * @return true si l'interaction avec l'item doit être annulée
     */
    public boolean shouldCancelInteraction(Player player) {
        return true;
    }

    public boolean onlyWorksWhileSneaking() {
        return false;
    }

    public boolean doesntWorkWhileSneaking() {
        return false;
    }

    public boolean shouldHideItemFlags() {
        return true;
    }

    public void onGive(Player player) {
    }
}
