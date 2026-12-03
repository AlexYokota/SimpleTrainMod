package SimpleTrain;

import SimpleTrain.modclass.container.SimpleTrainContainers;
import SimpleTrain.modclass.item.CargoWagonItem;
import SimpleTrain.modclass.item.LocomotiveMountItem;
import SimpleTrain.modclass.item.PassengerWagonItem;
import SimpleTrain.modclass.mob.LocomotiveMob;
import SimpleTrain.modclass.mob.LocomotiveMountMob;
import SimpleTrain.modclass.mob.PassengerWagonMob;
import SimpleTrain.modclass.mob.WagonMob;
import SimpleTrain.modclass.recipe.SimpleTrainRecipeSetup;
import SimpleTrain.modclass.texture.LocomotiveTextures;
import SimpleTrain.modclass.texture.PassengerTextures;
import SimpleTrain.modclass.texture.WagonTextures;
import necesse.engine.localization.message.LocalMessage;
import necesse.engine.modLoader.annotations.ModEntry;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.MobRegistry;

@ModEntry
public class SimpleTrainMod {

    public void init() {
        MobRegistry.registerMob("locomotive", LocomotiveMob.class, false);
        MobRegistry.registerMob("locomotivemount", LocomotiveMountMob.class, false, false, new LocalMessage("mob", "locomotive"), null);
        MobRegistry.registerMob("cargowagon", WagonMob.class, false);
        MobRegistry.registerMob("passengerwagon", PassengerWagonMob.class, false);
        ItemRegistry.registerItem("locomotive", new LocomotiveMountItem(), 500.0f, true);
        ItemRegistry.registerItem("cargowagon", new CargoWagonItem(), 300.0f, true);
        ItemRegistry.registerItem("passengerwagon", new PassengerWagonItem(), 300.0f, true);
        SimpleTrainContainers.register();
    }

    public void initResources() {
        LocomotiveTextures.load();
        WagonTextures.load();
        PassengerTextures.load();
    }

    public void postInit() {
        SimpleTrainRecipeSetup.registerAll();
    }
}