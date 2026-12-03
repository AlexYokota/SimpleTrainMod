package SimpleTrain.modclass.mob;

import necesse.inventory.Inventory;

public interface TrainLocomotive {
    TrailRecorder getTrail();

    Inventory getWagonSlots();

    AbstractWagonMob[] getAttachedWagons();
}