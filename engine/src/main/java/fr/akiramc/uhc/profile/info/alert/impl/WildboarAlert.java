package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class WildboarAlert extends EngineAlert {
    private final String message;
    public WildboarAlert(GameEngine gameEngine, EngineGameProfile targetProfile) {
        super(gameEngine, "Sanglier", new ItemStack(Material.GOLD_SWORD), gameEngine.getGameHandler().getDuration());
        this.variables.put("Cible", targetProfile.getName());
        this.message = "§4⚠ §4%s §ca tué §4" + targetProfile.getName() + "§c. §4[Sanglier]";
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }


}
