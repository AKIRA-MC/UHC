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
public class GoldOreAlert extends ScheduledAlert {
    private int minedGold = 0;

    public GoldOreAlert(GameEngine gameEngine) {
        super(gameEngine, "Gold Ore", new ItemStack(Material.GOLD_INGOT), gameEngine.getGameHandler().getDuration());
    }

    @Override
    public void onEnable() {
        minedGold++;
        expiredTime = gameEngine.getGameHandler().getDuration() + 3;
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return "§8[§c§lS§8] (§6Gold§8) §6" + gameProfile.getName() + " §8» §6" + minedGold;
    }

    @Override
    public Map<String, String> getVariables() {
        return Map.of("Or", String.valueOf(minedGold));
    }
}
