package fr.akiramc.uhc.log.impl;

import fr.akiramc.uhc.log.AbstractLog;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.ClickPlayerPower;
import fr.akiramc.uhc.module.power.defaults.CommandPower;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class PowerGameProfileLog extends AbstractLog {

    public static final ItemStack DISPLAY = new ItemStack(Material.NETHER_STAR);

    public PowerGameProfileLog(long time, Power power) {
        super(time, power instanceof ItemPower ? ((ItemPower) power).getItemStack() : DISPLAY);
        registerPlaceholders(power);
    }

    private void registerPlaceholders(Power power) {
        addPlaceholder(new PlaceholderLogValue("power", "Pouvoir", power.getPowerName()));

        if (power.getMaxUses() != -1) {
            addPlaceholder(new PlaceholderLogValue("uses", "Utilisations", "§e" + power.getUses() + " §8(§e" + power.getMaxUses() + "§8)"));
        }

        if (power instanceof ClickPlayerPower clickPlayerPower) {
            addPlaceholder(new PlaceholderLogValue("target", "Cible", clickPlayerPower.getTarget().getName()));
        } else if (power instanceof CommandPower commandPower) {
            addPlaceholder(new PlaceholderLogValue("command", "Commande", "§e/jjk " + commandPower.getArgument() + " " +
                    String.join(" ", commandPower.getArgs())));
        }
    }
}
