package SimpleTrain.modclass.mob;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;
import java.util.stream.Stream;
import SimpleTrain.modclass.texture.PassengerTextures;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.localization.Localization;
import necesse.engine.modifiers.ModifierValue;
import necesse.engine.network.packet.PacketMobMount;
import necesse.engine.util.GameMath;
import necesse.entity.mobs.MaskShaderOptions;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.MobDrawable;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.buffs.BuffModifiers;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawOptions.texture.TextureDrawOptions;
import necesse.gfx.drawOptions.texture.TextureDrawOptionsEnd;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.gfx.gameTexture.GameTexture;
import necesse.level.maps.Level;
import necesse.level.maps.light.GameLight;

public class PassengerWagonMob extends AbstractWagonMob {
    public PassengerWagonMob() {
        super(1);
        this.collision = new Rectangle(-10, -10, 20, 14);
        this.hitBox = new Rectangle(-14, -15, 28, 24);
        this.selectBox = new Rectangle(-14, -20, 28, 30);
        this.swimMaskMove = 8;
        this.swimMaskOffset = -2;
        this.swimSinkOffset = 0;
        this.overrideMountedWaterWalking = true;
    }

    @Override
    public void interact(PlayerMob player) {
        if (this.isServer()) {
            if (player.getUniqueID() == this.rider) {
                player.dismount();
                this.getLevel().getServer().network.sendToClientsWithEntity(new PacketMobMount(player.getUniqueID(), -1, false, player.x, player.y), player);
            } else if (player.mount(this, false)) {
                this.getLevel().getServer().network.sendToClientsWithEntity(new PacketMobMount(player.getUniqueID(), this.getUniqueID(), false, player.x, player.y), player);
            }
        }
    }

    @Override
    public boolean canInteract(Mob mob) {
        return !this.isMounted() || mob.getUniqueID() == this.rider;
    }

    @Override
    protected String getInteractTip(PlayerMob perspective, boolean debug) {
        if (this.isMounted()) {
            return null;
        }
        return Localization.translate("controls", "usetip");
    }

    public Point getAnimSprite(int x, int y, int dir) {
        Point p = new Point(0, dir);
        p.x = (int) (this.getWorldEntity().getTime() / 150L % 4L);
        return p;
    }

    @Override
    public void addDrawables(List<MobDrawable> list, OrderableDrawables tileList, OrderableDrawables topList, Level level, int x, int y, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
        super.addDrawables(list, tileList, topList, level, x, y, tickManager, camera, perspective);
        GameLight light = level.getLightLevel(PassengerWagonMob.getTileCoordinate(x), PassengerWagonMob.getTileCoordinate(y));
        int drawX = camera.getDrawX(x) - 32;
        int drawY = camera.getDrawY(y) - 47;
        Point sprite = this.getAnimSprite(x, y, this.wagonDir);
        drawY += this.getBobbing(x, y);
        final MaskShaderOptions swimMask = this.getSwimMaskShaderOptions(this.inLiquidFloat(x, y));
        final TextureDrawOptionsEnd behind = PassengerTextures.passengerwagon.initDraw().sprite(sprite.x, sprite.y, 64).addMaskShader(swimMask).startGlowOptions(level, this.getID()).light(light).applyEnemyTracker(this, perspective).pos(drawX, drawY += level.getTile(PassengerWagonMob.getTileCoordinate(x), PassengerWagonMob.getTileCoordinate(y)).getMobSinkingAmount(this));
        list.add(new MobDrawable() {

            @Override
            public void draw(TickManager tickManager) {
            }

            @Override
            public void drawBehindRider(TickManager tickManager) {
                swimMask.use();
                behind.draw();
                swimMask.stop();
            }
        });
        this.addShadowDrawables(tileList, level, x, y, light, camera);
    }

    @Override
    protected TextureDrawOptions getShadowDrawOptions(Level level, int x, int y, GameLight light, GameCamera camera) {
        int drawX = camera.getDrawX(x) - 32;
        int drawY = camera.getDrawY(y) - 47;
        drawY += this.getBobbing(x, y);
        return PassengerTextures.passengerwagon_shadow.initDraw().sprite(0, this.wagonDir, 64).light(light).pos(drawX, drawY += level.getTile(PassengerWagonMob.getTileCoordinate(x), PassengerWagonMob.getTileCoordinate(y)).getMobSinkingAmount(this));
    }

    @Override
    public int getRockSpeed() {
        return 10;
    }

    @Override
    public int getWaterRockSpeed() {
        return 10000;
    }

    @Override
    public Point getSpriteOffset(int spriteX, int spriteY) {
        Point p = new Point(0, 0);
        p.x += this.getRiderDrawXOffset();
        p.y += this.getRiderDrawYOffset();
        return p;
    }

    @Override
    public int getRiderDrawYOffset() {
        return this.getSwimMaskShaderOptions((float) this.inLiquidFloat((int) this.getDrawX(), (int) this.getDrawY())).drawYOffset - 6;
    }

    @Override
    public int getRiderArmSpriteX() {
        return 0;
    }

    @Override
    public GameTexture getRiderMask() {
        return PassengerTextures.passengerwagon_mask[GameMath.limit(this.wagonDir, 0, PassengerTextures.passengerwagon_mask.length - 1)];
    }

    @Override
    public int getRiderMaskYOffset() {
        return -10;
    }

    @Override
    public Stream<ModifierValue<?>> getDefaultRiderModifiers() {
        return Stream.of(new ModifierValue<Boolean>(BuffModifiers.WATER_WALKING, true));
    }
}