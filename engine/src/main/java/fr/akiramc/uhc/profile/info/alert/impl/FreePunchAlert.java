package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.ScheduledAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class FreePunchAlert extends ScheduledAlert {
    private int hit = 0;

    public FreePunchAlert(GameEngine gameEngine) {
        super(gameEngine, "FreePunch", new ItemStack(Material.BARRIER), gameEngine.getGameHandler().getDuration());
    }

    @Override
    public void onEnable() {
        hit++;
        expiredTime = gameEngine.getGameHandler().getDuration() + 10;
    }

     @Override
    public String getMessage(GameProfile gameProfile) {
        if (hit < 3) {
            return null;
        }

        return "§4⚠ §4" + gameProfile.getName() + " §ca punch §4" + hit + " §cfois §4[FreePunch]";
    }

    @Override
    public Map<String, String> getVariables() {
        return Map.of("hit", String.valueOf(hit));
    }
}
