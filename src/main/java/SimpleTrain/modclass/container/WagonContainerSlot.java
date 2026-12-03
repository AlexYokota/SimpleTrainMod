package SimpleTrain.modclass.container;

import SimpleTrain.modclass.item.WagonItemInterface;
import necesse.inventory.Inventory;
import necesse.inventory.InventoryItem;
import necesse.inventory.container.slots.ContainerSlot;

public class WagonContainerSlot extends ContainerSlot {
    public WagonContainerSlot(Inventory inventory, int inventorySlot) {
        super(inventory, inventorySlot);
    }

    @Override
    public String getItemInvalidError(InventoryItem item) {
        if (item == null || item.item instanceof WagonItemInterface) {
            return null;
        }
        return "";
    }
}