package SimpleTrain.modclass.item;

import necesse.inventory.InventoryItem;
import necesse.inventory.item.Item;
import necesse.inventory.item.miscItem.PouchItem;

public class CargoWagonItem extends PouchItem implements WagonItemInterface {
    @Override
    public int getInternalInventorySize() {
        return 20;
    }

    @Override
    public boolean isValidRequestType(Item.Type type) {
        return true;
    }

    @Override
    public boolean isValidRequestItem(Item item) {
        return true;
    }

    @Override
    public boolean isValidPouchItem(InventoryItem item) {
        return item != null;
    }

    @Override
    public String getWagonMobStringID() {
        return "cargowagon";
    }
}