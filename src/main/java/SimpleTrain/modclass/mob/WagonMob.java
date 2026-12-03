package SimpleTrain.modclass.mob;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;
import SimpleTrain.modclass.container.SimpleTrainContainers;
import SimpleTrain.modclass.texture.WagonTextures;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.network.Packet;
import necesse.engine.network.PacketWriter;
import necesse.engine.network.packet.PacketOpenContainer;
import necesse.engine.network.server.ServerClient;
import necesse.engine.registries.ContainerRegistry;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.MobDrawable;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawOptions.texture.TextureDrawOptions;
import necesse.gfx.drawOptions.texture.TextureDrawOptionsEnd;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.inventory.Inventory;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.miscItem.InternalInventoryItemInterface;
import necesse.level.maps.Level;
import necesse.level.maps.light.GameLight;

public class WagonMob extends AbstractWagonMob {
    public WagonMob() {
        super(1);
        this.collision = new Rectangle(-10, -10, 20, 14);
        this.hitBox = new Rectangle(-14, -15, 28, 24);
        this.selectBox = new Rectangle(-14, -20, 28, 30);
    }

    @Override
    public void interact(PlayerMob player) {
        if (this.isServer() && player.isServerClient()) {
            TrainLocomotive locomotive = this.getLocomotive();
            InventoryItem wagonItem = locomotive != null ? locomotive.getWagonSlots().getItem(this.wagonSlotIndex) : null;
            if (wagonItem != null && wagonItem.item instanceof InternalInventoryItemInterface) {
                Inventory inventory = ((InternalInventoryItemInterface) wagonItem.item).getInternalInventory(wagonItem);
                Packet content = new Packet();
                PacketWriter writer = new PacketWriter(content);
                writer.putNextShortUnsigned(wagonItem.item.getID());
                inventory.writeContent(writer);
                ServerClient client = player.getServerClient();
                PacketOpenContainer p = PacketOpenContainer.Mob(SimpleTrainContainers.WAGON_CARGO_CONTAINER, this, content);
                ContainerRegistry.openAndSendContainer(client, p);
            }
        }
    }

    @Override
    public boolean canInteract(Mob mob) {
        return true;
    }

    public Point getAnimSprite(int x, int y, int dir) {
        Point p = new Point(0, dir);
        p.x = (int) (this.getWorldEntity().getTime() / 150L % 4L);
        return p;
    }

    @Override
    public void addDrawables(List<MobDrawable> list, OrderableDrawables tileList, OrderableDrawables topList, Level level, int x, int y, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
        super.addDrawables(list, tileList, topList, level, x, y, tickManager, camera, perspective);
        GameLight light = level.getLightLevel(WagonMob.getTileCoordinate(x), WagonMob.getTileCoordinate(y));
        int drawX = camera.getDrawX(x) - 32;
        int drawY = camera.getDrawY(y) - 47;
        Point sprite = this.getAnimSprite(x, y, this.wagonDir);
        final TextureDrawOptionsEnd behind = WagonTextures.cargowagon.initDraw().sprite(sprite.x, sprite.y, 64).light(light).pos(drawX, drawY += level.getTile(WagonMob.getTileCoordinate(x), WagonMob.getTileCoordinate(y)).getMobSinkingAmount(this));
        list.add(new MobDrawable() {

            @Override
            public void draw(TickManager tickManager) {
                behind.draw();
            }

            @Override
            public void drawBehindRider(TickManager tickManager) {
            }
        });
        this.addShadowDrawables(tileList, level, x, y, light, camera);
    }

    @Override
    protected TextureDrawOptions getShadowDrawOptions(Level level, int x, int y, GameLight light, GameCamera camera) {
        int drawX = camera.getDrawX(x) - 32;
        int drawY = camera.getDrawY(y) - 47;
        drawY += this.getBobbing(x, y);
        return WagonTextures.cargowagon_shadow.initDraw().sprite(0, this.wagonDir, 64).light(light).pos(drawX, drawY += level.getTile(WagonMob.getTileCoordinate(x), WagonMob.getTileCoordinate(y)).getMobSinkingAmount(this));
    }
}