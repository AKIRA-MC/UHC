package fr.akiramc.uhc.game.configuration.list;

import fr.akiramc.uhc.util.nms.Base64Inventory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EngineConfigurationInventories implements ConfigurationInventories, Cloneable {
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

    // Méthode pour cloner l'objet
    @Override
    public EngineConfigurationInventories clone() {
        return new EngineConfigurationInventories(
                null,
                Base64Inventory.itemStackArrayToBase64(this.getStartInventory()),
                Base64Inventory.itemStackArrayToBase64(this.getStartArmor())
        );
    }
}
