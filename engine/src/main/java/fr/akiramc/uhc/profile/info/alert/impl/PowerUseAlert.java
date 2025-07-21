package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.*;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class PowerUseAlert extends EngineAlert {
    private final String message;

    private final Map<String, String> variables = new HashMap<>();

    public PowerUseAlert(GameEngine gameEngine, Power power) {
        super(gameEngine, "Pouvoir", power instanceof ItemPower ?
                        ((ItemPower) power).getItemStack() :
                        new ItemStack(Material.NETHER_STAR),
                gameEngine.getGameHandler().getDuration());
        this.message = "§8[§c§lS§8] (§ePouvoir§8) §e%s §8» §e" + power.getPowerName();

        if (power instanceof RightClickPower || power instanceof RightClickPlayerPower) {
            variables.put("Type", "Clic droit");
        }

        if (power instanceof LeftClickPower || power instanceof LeftClickPlayerPower) {
            variables.put("Type", "Clic gauche");
        }

        if (power instanceof ClickPlayerPower clickPlayerPower) {
            variables.put("Cible", clickPlayerPower.getTarget().getName());
        }

        if (power instanceof CommandPower commandPower) {
            variables.put("Commande", "/" + gameEngine.getModuleHandler().getCurrentModule().getCommandPrefix()
                    + " " + commandPower.getArgument() + " " + String.join(" ", commandPower.getArgs()));
            variables.put("Type", "Commande");
        }

        if (power instanceof ProjectilePlayerHitPower) {
            variables.put("Type", "Projectile");
        }

        if (power instanceof PlayerDamagePower damagePower) {
            variables.put("Cible", damagePower.getTarget().getName());
            variables.put("Type", "Dégâts");
        }



        variables.put("Max", String.valueOf(power.getMaxUses()));
        variables.put("Utilisation", String.valueOf(power.getUses()));
        variables.put("Nom", power.getPowerName());
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }

    @Override
    public Map<String, String> getVariables() {
        return variables;
    }
}
