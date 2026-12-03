package SimpleTrain.modclass.container;

import SimpleTrain.modclass.mob.TrainLocomotive;
import SimpleTrain.modclass.mob.WagonMob;
import necesse.engine.network.NetworkClient;
import necesse.engine.network.Packet;
import necesse.engine.network.PacketReader;
import necesse.engine.network.server.ServerClient;
import necesse.engine.registries.ItemRegistry;
import necesse.inventory.Inventory;
import necesse.inventory.InventoryItem;
import necesse.inventory.container.Container;
import necesse.inventory.container.slots.InternalInventoryItemContainerSlot;
import necesse.inventory.item.Item;
import necesse.inventory.item.miscItem.InternalInventoryItemInterface;

public class WagonCargoContainer extends Container {
    public final WagonMob wagon;
    public final Inventory inventory;
    public final InternalInventoryItemInterface itemInterface;
    public int CARGO_START = -1;
    public int CARGO_END = -1;

    public WagonCargoContainer(NetworkClient client, int uniqueSeed, WagonMob wagon, Packet content) {
        super(client, uniqueSeed);
        this.wagon = wagon;
        PacketReader reader = new PacketReader(content);
        int itemID = reader.getNextShortUnsigned();
        Item item = ItemRegistry.getItem(itemID);
        this.itemInterface = item instanceof InternalInventoryItemInterface ? (InternalInventoryItemInterface) item : null;
        if (client.isServer()) {
            InventoryItem wagonItem = this.getWagonItem();
            this.inventory = wagonItem != null && this.itemInterface != null ? this.itemInterface.getInternalInventory(wagonItem) : null;
        } else {
            this.inventory = Inventory.getInventory(reader);
        }
        if (this.inventory != null) {
            for (int i = 0; i < this.inventory.getSize(); i++) {
                int index = this.addSlot(new InternalInventoryItemContainerSlot(this.inventory, i, this.itemInterface));
                if (this.CARGO_START == -1) {
                    this.CARGO_START = index;
                }
                this.CARGO_END = index;
            }
            this.addInventoryQuickTransfer(this.CARGO_START, this.CARGO_END);
        }
    }

    private InventoryItem getWagonItem() {
        TrainLocomotive locomotive = this.wagon.getLocomotive();
        if (locomotive == null) {
            return null;
        }
        return locomotive.getWagonSlots().getItem(this.wagon.wagonSlotIndex);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.inventory == null || !this.client.isServer()) {
            return;
        }
        if (this.inventory.isDirty()) {
            InventoryItem wagonItem = this.getWagonItem();
            if (wagonItem != null && this.itemInterface != null) {
                this.itemInterface.saveInternalInventory(wagonItem, this.inventory);
            }
            this.inventory.clean();
        }
    }

    @Override
    public boolean isValid(ServerClient client) {
        if (!super.isValid(client)) {
            return false;
        }
        if (this.wagon == null || this.wagon.removed()) {
            return false;
        }
        return this.getWagonItem() != null;
    }
}