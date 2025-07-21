package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class PlayerPVEAlert extends EngineAlert {
    private final String message;

    public PlayerPVEAlert(GameEngine gameEngine) {
        super(gameEngine, "Mort", new ItemStack(Material.IRON_BARDING), gameEngine.getGameHandler().getDuration());
        this.message = "§8[§c§lS§8] (§4Mort§8) §4%s §8» §cPVE";
        variables.put("Tueur", "PVE");
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }
}