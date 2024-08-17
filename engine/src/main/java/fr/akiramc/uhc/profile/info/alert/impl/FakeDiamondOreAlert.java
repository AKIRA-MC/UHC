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
public class FakeDiamondOreAlert extends ScheduledAlert {
    private int minedDiamonds = 0;

    public FakeDiamondOreAlert(GameEngine gameEngine) {
        super(gameEngine, "Faux Diamond Ore", new ItemStack(Material.DIAMOND_ORE), gameEngine.getGameHandler().getDuration());
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return "§4⚠ §4" + gameProfile.getName() + " §ca miné §4" + minedDiamonds + " §cfaux diamants ! §4[Diamond]";
    }

    @Override
    public void onEnable() {
        minedDiamonds++;
        expiredTime = gameEngine.getGameHandler().getDuration() + 3;
    }

    @Override
    public Map<String, String> getVariables() {
        return Map.of("Diamants", String.valueOf(minedDiamonds));
    }
}
