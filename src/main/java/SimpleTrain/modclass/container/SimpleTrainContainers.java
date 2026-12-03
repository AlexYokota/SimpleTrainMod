package SimpleTrain.modclass.container;

import SimpleTrain.modclass.mob.WagonMob;
import necesse.engine.registries.ContainerRegistry;

public class SimpleTrainContainers {
    public static int WAGON_CARGO_CONTAINER;

    public static void register() {
        WAGON_CARGO_CONTAINER = ContainerRegistry.registerMobContainer(
            (client, uniqueSeed, mob, content) -> new WagonCargoContainerForm<WagonCargoContainer>(client, new WagonCargoContainer(client.getClient(), uniqueSeed, (WagonMob) mob, content)),
            (client, uniqueSeed, mob, content, serverObject) -> new WagonCargoContainer(client, uniqueSeed, (WagonMob) mob, content)
        );
    }
}