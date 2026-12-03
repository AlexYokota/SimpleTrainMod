package SimpleTrain.modclass.item;

import necesse.inventory.item.Item;

public class PassengerWagonItem extends Item implements WagonItemInterface {
    public PassengerWagonItem() {
        super(1);
    }

    @Override
    public String getWagonMobStringID() {
        return "passengerwagon";
    }
}