package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class PlayerDeathAlert extends EngineAlert {
    private final String message;

    public PlayerDeathAlert(GameEngine gameEngine, EngineGameProfile killerProfile) {
        super(gameEngine, "Mort", new ItemStack(Material.IRON_BARDING), gameEngine.getGameHandler().getDuration());
        this.message = "§8[§c§lS§8] (§4Mort§8) §4%s §8» §c" + killerProfile.getName();

        variables.put("Tueur", killerProfile.getName());
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }
}
