package SimpleTrain.modclass.container;

import SimpleTrain.modclass.mob.LocomotiveMob;
import necesse.engine.network.NetworkClient;
import necesse.engine.network.Packet;
import necesse.inventory.container.Container;

public class LocomotiveContainer extends Container {
    public final LocomotiveMob locomotive;
    public final int WAGON_START;
    public final int WAGON_END;

    public LocomotiveContainer(NetworkClient client, int uniqueSeed, LocomotiveMob locomotive, Packet content) {
        super(client, uniqueSeed);
        this.locomotive = locomotive;
        int start = -1;
        int end = -1;
        for (int i = 0; i < locomotive.wagonSlots.getSize(); i++) {
            int index = this.addSlot(new WagonContainerSlot(locomotive.wagonSlots, i));
            if (start == -1) {
                start = index;
            }
            end = index;
        }
        this.WAGON_START = start;
        this.WAGON_END = end;
    }
}