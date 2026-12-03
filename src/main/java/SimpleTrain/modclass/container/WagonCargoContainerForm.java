package SimpleTrain.modclass.container;

import necesse.engine.network.client.Client;
import necesse.gfx.forms.components.containerSlot.FormContainerSlot;
import necesse.gfx.forms.presets.containerComponent.ContainerForm;

public class WagonCargoContainerForm<T extends WagonCargoContainer> extends ContainerForm<T> {
    public WagonCargoContainerForm(Client client, T container) {
        super(client, 408, container.CARGO_START == -1 ? 48 : ((container.CARGO_END - container.CARGO_START + 10) / 10) * 40 + 38, container);
        if (container.CARGO_START == -1) {
            return;
        }
        int count = container.CARGO_END - container.CARGO_START + 1;
        for (int i = 0; i < count; i++) {
            int slotIndex = i + container.CARGO_START;
            int x = i % 10;
            int y = i / 10;
            this.addComponent(new FormContainerSlot(client, container, slotIndex, 4 + x * 40, 4 + y * 40 + 4));
        }
    }
}