package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class FreeKillAlert extends EngineAlert {
    private final String message;

    public FreeKillAlert(GameEngine gameEngine, EngineGameProfile targetProfile) {
        super(gameEngine, "FreeKill", new ItemStack(Material.DIAMOND_SWORD), gameEngine.getGameHandler().getDuration());
        this.message = "§8[§c§lS§8] (§4FreeKill§8) §4%s §8» §c" + targetProfile.getName();

        this.variables.put("target", targetProfile.getName());
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }
}
