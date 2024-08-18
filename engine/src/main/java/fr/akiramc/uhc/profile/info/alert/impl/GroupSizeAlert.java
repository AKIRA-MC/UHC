package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.group.EngineGroup;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class GroupSizeAlert extends EngineAlert {
    private final String message;


    public GroupSizeAlert(GameEngine gameEngine, EngineGroup group) {
        super(gameEngine, "Group", new ItemStack(Material.LEASH), gameEngine.getGameHandler().getDuration());
        this.message = "§8[§cS§8] (§bGroup§8) §b%s §8» §b" + group.getPlayersList().size();

        this.variables.put("group", group.getPlayersList().size() + "");
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }
}
