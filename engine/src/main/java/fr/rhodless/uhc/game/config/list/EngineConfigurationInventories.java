package fr.rhodless.uhc.game.config.list;

import fr.rhodless.uhc.util.nms.Base64Inventory;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Setter
@Getter
public class EngineConfigurationInventories implements ConfigurationInventories {
    private transient UUID inventoryEditor;

    private String startInventoryBase = Base64Inventory.itemStackArrayToBase64(new ItemStack[36]);
    private String startArmorBase = Base64Inventory.itemStackArrayToBase64(new ItemStack[4]);

    @Override
    public ItemStack[] getStartInventory() {
        return Base64Inventory.itemStackArrayFromBase64(startInventoryBase);
    }

    @Override
    public void setStartInventory(ItemStack[] startInventory) {
        this.startInventoryBase = Base64Inventory.itemStackArrayToBase64(startInventory);
    }

    @Override
    public ItemStack[] getStartArmor() {
        return Base64Inventory.itemStackArrayFromBase64(startArmorBase);
    }

    @Override
    public void setStartArmor(ItemStack[] startArmor) {
        this.startArmorBase = Base64Inventory.itemStackArrayToBase64(startArmor);
    }
}
