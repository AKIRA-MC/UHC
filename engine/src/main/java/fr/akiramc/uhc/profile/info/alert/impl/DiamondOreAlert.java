package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.ScheduledAlert;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

@Getter
@Setter
public class DiamondOreAlert extends ScheduledAlert {
    private int minedDiamonds = 0;

    public DiamondOreAlert(GameEngine gameEngine) {
        super(gameEngine, "Diamond Ore", new ItemStack(Material.DIAMOND), gameEngine.getGameHandler().getDuration());
    }

    @Override
    public void onEnable() {
        minedDiamonds++;
        expiredTime = gameEngine.getGameHandler().getDuration() + 3;
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return "§8[§c§lS§8] (§bDiamond§8) §b" + gameProfile.getName() + " §8» §b" + minedDiamonds;
    }

    @Override
    public Map<String, String> getVariables() {
        return Map.of("Diamants", String.valueOf(minedDiamonds));
    }
}
