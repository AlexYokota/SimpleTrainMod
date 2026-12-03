package SimpleTrain.modclass.mob;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;
import SimpleTrain.modclass.texture.LocomotiveTextures;
import SimpleTrain.modclass.item.WagonItemInterface;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.localization.Localization;
import necesse.engine.modifiers.ModifierValue;
import necesse.engine.network.PacketReader;
import necesse.engine.network.PacketWriter;
import necesse.engine.network.packet.PacketMobMount;
import necesse.engine.registries.MobRegistry;
import necesse.engine.save.LoadData;
import necesse.engine.save.SaveData;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.sound.SoundPlayer;
import necesse.engine.util.GameMath;
import necesse.engine.util.GameRandom;
import necesse.entity.levelEvent.explosionEvent.ExplosionEvent;
import necesse.entity.levelEvent.mobAbilityLevelEvent.ToolItemMobAbilityEvent;
import necesse.entity.mobs.Attacker;
import necesse.entity.mobs.MaskShaderOptions;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.MobDrawable;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.buffs.BuffModifiers;
import necesse.entity.mobs.summon.MinecartLinePos;
import necesse.entity.mobs.summon.MinecartLines;
import necesse.entity.mobs.summon.SummonedMob;
import necesse.entity.particle.Particle;
import necesse.entity.pickup.ItemPickupEntity;
import necesse.gfx.GameResources;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawOptions.texture.TextureDrawOptions;
import necesse.gfx.drawOptions.texture.TextureDrawOptionsEnd;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.gfx.gameTexture.GameTexture;
import necesse.inventory.Inventory;
import necesse.inventory.InventoryItem;
import necesse.inventory.lootTable.LootTable;
import necesse.inventory.lootTable.lootItem.LootItem;
import necesse.inventory.item.miscItem.InternalInventoryItemInterface;
import necesse.level.gameObject.GameObject;
import necesse.level.gameObject.MinecartTrackObject;
import necesse.level.gameObject.TrapTrackObject;
import necesse.level.maps.Level;
import necesse.level.maps.light.GameLight;

public class LocomotiveMob extends SummonedMob implements TrainLocomotive {
    public static LootTable lootTable = new LootTable(new LootItem("locomotive"));
    public static int WAGON_SLOTS = 8;
    public float locomotiveSpeed;
    public int locomotiveDir;
    public float collisionMovementBuffer;
    public Point collisionMovementLastPos;
    public Inventory wagonSlots = new Inventory(WAGON_SLOTS);
    public TrailRecorder trail = new TrailRecorder();
    public AbstractWagonMob[] attachedWagons = new AbstractWagonMob[WAGON_SLOTS];
    protected SoundPlayer movingSound;
    protected SoundPlayer breakingSound;
    protected float breakParticleBuffer;
    protected boolean breakParticleAlternate;

    public LocomotiveMob() {
        super(1);
        this.isSummoned = true;
        this.setSpeed(200.0f);
        this.setFriction(3.0f);
        this.accelerationMod = 0.1f;
        this.setKnockbackModifier(0.1f);
        this.collision = new Rectangle(-10, -10, 20, 14);
        this.hitBox = new Rectangle(-14, -15, 28, 24);
        this.selectBox = new Rectangle(-14, -20, 28, 30);
        this.swimMaskMove = 8;
        this.swimMaskOffset = -2;
        this.swimSinkOffset = 0;
        this.overrideMountedWaterWalking = true;
        this.staySmoothSnapped = true;
    }

    @Override
    public void addSaveData(SaveData save) {
        super.addSaveData(save);
        save.addInt("locomotiveDir", this.locomotiveDir);
        save.addFloat("locomotiveSpeed", this.locomotiveSpeed);
        SaveData wagonSlotsData = new SaveData("wagonSlots");
        for (int i = 0; i < this.wagonSlots.getSize(); i++) {
            InventoryItem item = this.wagonSlots.getItem(i);
            if (item != null) {
                SaveData slotData = item.getSaveData("wagonSlot");
                slotData.addInt("index", i);
                wagonSlotsData.addSaveData(slotData);
            }
        }
        save.addSaveData(wagonSlotsData);
    }

    @Override
    public void applyLoadData(LoadData save) {
        super.applyLoadData(save);
        this.locomotiveDir = save.getInt("locomotiveDir", this.locomotiveDir);
        this.locomotiveSpeed = save.getFloat("locomotiveSpeed", this.locomotiveSpeed);
        LoadData wagonSlotsData = save.getFirstLoadDataByName("wagonSlots");
        if (wagonSlotsData != null) {
            for (LoadData slotData : wagonSlotsData.getLoadDataByName("wagonSlot")) {
                int index = slotData.getInt("index", -1);
                InventoryItem item = InventoryItem.fromLoadData(slotData);
                if (index >= 0 && index < this.wagonSlots.getSize() && item != null) {
                    this.wagonSlots.setItem(index, item);
                }
            }
            this.wagonSlots.clean();
        }
    }

    @Override
    public void setupMovementPacket(PacketWriter writer) {
        super.setupMovementPacket(writer);
        writer.putNextFloat(this.locomotiveSpeed);
        writer.putNextMaxValue(this.locomotiveDir, 3);
    }

    @Override
    public void applyMovementPacket(PacketReader reader, boolean isDirect) {
        super.applyMovementPacket(reader, isDirect);
        this.locomotiveSpeed = reader.getNextFloat();
        this.locomotiveDir = reader.getNextMaxValue(3);
    }

    @Override
    public void tickCurrentMovement(float delta) {
        super.tickCurrentMovement(delta);
    }

    @Override
    public void tickMovement(float delta) {
        super.tickMovement(delta);
    }

    @Override
    protected void tickCollisionMovement(float delta, Mob rider) {
        float trailPrevX = this.x;
        float trailPrevY = this.y;
        block60: {
            block59: {
                int tileX = this.getTileX();
                int tileY = this.getTileY();
                GameObject object = this.getLevel().getObject(tileX, tileY);
                if (object instanceof MinecartTrackObject && !(object instanceof TrapTrackObject)) {
                    MinecartTrackObject trackObject = (MinecartTrackObject) object;
                    float colDx = this.colDx / 20.0f;
                    float colDy = this.colDy / 20.0f;
                    float moveX = this.moveX;
                    float moveY = this.moveY;
                    MinecartLines lines = trackObject.getMinecartLines(this.getLevel(), tileX, tileY, moveX, moveY, false);
                    MinecartLinePos pos = lines.getMinecartPos(this.x, this.y, this.locomotiveDir);
                    if (pos != null) {
                        boolean breaking = false;
                        float moving = 0.0f;
                        if (this.locomotiveDir == 0) {
                            if (moveY < 0.0f) {
                                moving = 1.0f;
                            } else if (moveY > 0.0f) {
                                breaking = true;
                                moving = -1.0f;
                            }
                            moving -= colDy;
                            colDx = 0.0f;
                        } else if (this.locomotiveDir == 1) {
                            if (moveX > 0.0f) {
                                moving = 1.0f;
                            } else if (moveX < 0.0f) {
                                breaking = true;
                                moving = -1.0f;
                            }
                            moving += colDx;
                            colDy = 0.0f;
                        } else if (this.locomotiveDir == 2) {
                            if (moveY > 0.0f) {
                                moving = 1.0f;
                            } else if (moveY < 0.0f) {
                                breaking = true;
                                moving = -1.0f;
                            }
                            moving += colDy;
                            colDx = 0.0f;
                        } else {
                            if (moveX < 0.0f) {
                                moving = 1.0f;
                            } else if (moveX > 0.0f) {
                                breaking = true;
                                moving = -1.0f;
                            }
                            moving -= colDx;
                            colDy = 0.0f;
                        }
                        if (colDx != 0.0f || colDy != 0.0f) {
                            if (this.getLevel().entityManager.players.streamArea(this.x, this.y, 100).filter(this::collidesWith).anyMatch(p -> true)) {
                                this.collisionMovementBuffer = (float) ((double) this.collisionMovementBuffer + GameMath.diagonalMoveDistance(colDx, colDy) * (double) delta / 250.0 * 20.0);
                            }
                            this.collisionMovementLastPos = new Point(this.getX(), this.getY());
                            this.movementUpdateTime = Math.min(this.movementUpdateTime, this.getWorldEntity().getTime() - (long) (this.movementUpdateCooldown - 1000));
                        }
                        float friction = rider == null ? 2.0f : 0.0f;
                        float accMod = this.getAccelerationModifier();
                        float speed = this.getSpeed();
                        if (friction != 0.0f) {
                            this.locomotiveSpeed += (speed * friction * moving - friction * this.locomotiveSpeed) * delta / 250.0f * accMod;
                        } else if (moving != 0.0f) {
                            this.locomotiveSpeed += (speed * moving - this.locomotiveSpeed) * delta / 250.0f * accMod;
                        }
                        if (this.locomotiveSpeed < 0.0f) {
                            this.locomotiveDir = (this.locomotiveDir + 2) % 4;
                            this.locomotiveSpeed = 0.0f;
                        }
                        if (moving == 0.0f && Math.abs(this.locomotiveSpeed) < speed / 40.0f) {
                            this.locomotiveSpeed = 0.0f;
                        }
                        if (this.locomotiveSpeed > 0.0f) {
                            MinecartLinePos resultPos = pos.progressLines(this.locomotiveDir, this.locomotiveSpeed * delta / 250.0f, null);
                            this.x = resultPos.x;
                            this.y = resultPos.y;
                            this.locomotiveDir = resultPos.dir;
                            this.setDir(this.locomotiveDir);
                            int dir = this.getDir();
                            float f = dir == 1 || dir == 3 ? this.locomotiveSpeed * (float) (dir == 1 ? 1 : -1) : (this.dx = 0.0f);
                            float f2 = dir == 0 || dir == 2 ? this.locomotiveSpeed * (float) (dir == 2 ? 1 : -1) : (this.dy = 0.0f);
                            if (resultPos.distanceRemainingToTravel > 0.0f) {
                                if (!this.isServer() && this.locomotiveSpeed > 25.0f) {
                                    SoundManager.playSound(GameResources.cling, (SoundEffect) SoundEffect.effect(this).volume(0.6f).pitch(0.8f));
                                }
                                this.locomotiveSpeed = 0.0f;
                            } else if (!this.isServer()) {
                                if (breaking && moving < 0.0f) {
                                    if (this.locomotiveSpeed > 10.0f) {
                                        this.breakParticleBuffer += delta;
                                        if (this.breakParticleBuffer > 10.0f) {
                                            this.breakParticleBuffer -= 10.0f;
                                            float xOffset = GameRandom.globalRandom.floatGaussian();
                                            float yOffset = GameRandom.globalRandom.floatGaussian();
                                            boolean alternate = this.breakParticleAlternate;
                                            if (this.locomotiveDir == 0) {
                                                xOffset += alternate ? 8.0f : -8.0f;
                                                yOffset += 4.0f;
                                            } else if (this.locomotiveDir == 1) {
                                                yOffset += alternate ? 6.0f : -6.0f;
                                                xOffset -= 4.0f;
                                            } else if (this.locomotiveDir == 2) {
                                                xOffset += alternate ? 8.0f : -8.0f;
                                                yOffset -= 4.0f;
                                            } else {
                                                yOffset += alternate ? 6.0f : -6.0f;
                                                xOffset += 4.0f;
                                            }
                                            this.getLevel().entityManager.addParticle(this.x + xOffset, this.y + yOffset, Particle.GType.IMPORTANT_COSMETIC).color(new Color(210, 160, 8)).sizeFadesInAndOut(4, 8, 50, 200).movesConstant(this.dx / 10.0f, this.dy / 10.0f).lifeTime(300).height(2.0f);
                                            boolean bl = this.breakParticleAlternate = !this.breakParticleAlternate;
                                        }
                                    }
                                    if (this.breakingSound == null || this.breakingSound.isDone()) {
                                        this.breakingSound = SoundManager.playSound(GameResources.trainBrake, (SoundEffect) SoundEffect.effect(this).falloffDistance(1400).volume(0.0f));
                                    }
                                    if (this.breakingSound != null) {
                                        this.breakingSound.effect.volume(GameMath.limit((this.locomotiveSpeed - 10.0f) / 100.0f, 0.0f, 1.0f) * 1.5f);
                                        this.breakingSound.refreshLooping(0.5f);
                                    }
                                }
                                if (this.movingSound == null || this.movingSound.isDone()) {
                                    this.movingSound = SoundManager.playSound(GameResources.train, (SoundEffect) SoundEffect.effect(this).falloffDistance(1400).volume(0.0f));
                                }
                                if (this.movingSound != null) {
                                    this.movingSound.effect.volume(Math.min(this.locomotiveSpeed / 200.0f, 1.0f) / 1.5f);
                                    this.movingSound.refreshLooping(0.2f);
                                }
                            }
                        } else {
                            this.x = pos.x;
                            this.y = pos.y;
                            if (pos.dir == 1 || pos.dir == 3) {
                                if (this.locomotiveDir == 0 || this.locomotiveDir == 2) {
                                    this.locomotiveDir = pos.dir;
                                }
                            } else if (this.locomotiveDir == 1 || this.locomotiveDir == 3) {
                                this.locomotiveDir = pos.dir;
                            }
                            this.setDir(this.locomotiveDir);
                            this.dx = 0.0f;
                            this.dy = 0.0f;
                        }
                    } else {
                        this.locomotiveSpeed = 0.0f;
                        this.locomotiveDir = rider == null ? this.getDir() : rider.getDir();
                        this.dx = 0.0f;
                        this.dy = 0.0f;
                    }
                } else {
                    this.locomotiveDir = rider == null ? this.getDir() : rider.getDir();
                    this.dx = 0.0f;
                    this.dy = 0.0f;
                    if (this.colDx != 0.0f || this.colDy != 0.0f) {
                        if (this.getLevel().entityManager.players.streamArea(this.x, this.y, 100).filter(this::collidesWith).anyMatch(p -> true)) {
                            this.collisionMovementBuffer = (float) ((double) this.collisionMovementBuffer + GameMath.diagonalMoveDistance(this.colDx, this.colDy) * (double) delta / 250.0);
                        }
                        this.collisionMovementLastPos = new Point(this.getX(), this.getY());
                        this.movementUpdateTime = Math.min(this.movementUpdateTime, this.getWorldEntity().getTime() - (long) (this.movementUpdateCooldown - 1000));
                    }
                    super.tickCollisionMovement(delta, rider);
                }
                if (this.collisionMovementBuffer >= 5.0f) break block59;
                if (this.collisionMovementLastPos == null) break block60;
                Point point = new Point(this.getX(), this.getY());
                if (!(GameMath.diagonalMoveDistance(this.collisionMovementLastPos, point) > 32.0)) break block60;
            }
            this.collisionMovementBuffer = 0.0f;
            this.collisionMovementLastPos = null;
            this.sendMovementPacket(false);
        }
        float trailMoved = (float) Math.hypot(this.x - trailPrevX, this.y - trailPrevY);
        this.trail.record(trailMoved, this.x, this.y, this.locomotiveDir, (WAGON_SLOTS + 1) * AbstractWagonMob.COUPLING_DISTANCE);
    }

    @Override
    public void serverTick() {
        super.serverTick();
        if (!this.isMounted()) {
            this.moveX = 0.0f;
            this.moveY = 0.0f;
        }
        this.reconcileWagons();
    }

    protected void reconcileWagons() {
        if (!this.wagonSlots.isDirty()) {
            return;
        }
        for (int i = 0; i < this.wagonSlots.getSize(); i++) {
            boolean hasItem = !this.wagonSlots.isSlotClear(i);
            AbstractWagonMob attached = this.attachedWagons[i];
            if (hasItem && attached == null) {
                InventoryItem wagonItem = this.wagonSlots.getItem(i);
                if (wagonItem != null && wagonItem.item instanceof WagonItemInterface) {
                    Mob mob = MobRegistry.getMob(((WagonItemInterface) wagonItem.item).getWagonMobStringID(), this.getLevel());
                    if (mob instanceof AbstractWagonMob) {
                        AbstractWagonMob wagon = (AbstractWagonMob) mob;
                        wagon.locomotiveUniqueID = this.getUniqueID();
                        wagon.wagonSlotIndex = i;
                        wagon.resetUniqueID();
                        this.getLevel().entityManager.addMob(wagon, this.x, this.y);
                        this.attachedWagons[i] = wagon;
                    }
                }
            } else if (!hasItem && attached != null) {
                attached.remove(0.0f, 0.0f, null, true);
                this.attachedWagons[i] = null;
            }
        }
        this.wagonSlots.clean();
    }

    @Override
    public void clientTick() {
        super.clientTick();
        if (!this.isMounted()) {
            this.moveX = 0.0f;
            this.moveY = 0.0f;
        }
    }

    @Override
    public LootTable getLootTable() {
        return lootTable;
    }

    @Override
    public boolean dropsLoot() {
        return false;
    }

    @Override
    protected void onDeath(Attacker attacker, HashSet<Attacker> attackers) {
        super.onDeath(attacker, attackers);
        if (this.isServer()) {
            InventoryItem drop = new InventoryItem("locomotive", 1);
            InternalInventoryItemInterface.setInternalInventory(drop, this.wagonSlots);
            Point dropPos = this.getLootDropsPosition(null);
            ItemPickupEntity pickup = drop.getPickupEntity(this.getLevel(), dropPos.x, dropPos.y);
            this.getLevel().entityManager.pickups.add(pickup);
        }
        this.despawnAllWagons();
    }

    protected void despawnAllWagons() {
        for (int i = 0; i < this.attachedWagons.length; i++) {
            if (this.attachedWagons[i] != null) {
                this.attachedWagons[i].remove(0.0f, 0.0f, null, true);
                this.attachedWagons[i] = null;
            }
        }
    }

    @Override
    public TrailRecorder getTrail() {
        return this.trail;
    }

    @Override
    public Inventory getWagonSlots() {
        return this.wagonSlots;
    }

    @Override
    public AbstractWagonMob[] getAttachedWagons() {
        return this.attachedWagons;
    }

    @Override
    public void spawnDamageText(int damage, int size, boolean isCrit) {
    }

    @Override
    public boolean canBeHit(Attacker attacker) {
        if (!super.canBeHit(attacker)) {
            return false;
        }
        if (attacker instanceof ToolItemMobAbilityEvent || attacker instanceof ExplosionEvent) {
            return attacker.getAttackOwners().stream().anyMatch(m -> m.isPlayer);
        }
        return false;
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

    @Override
    public void addDrawables(List<MobDrawable> list, OrderableDrawables tileList, OrderableDrawables topList, Level level, int x, int y, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
        super.addDrawables(list, tileList, topList, level, x, y, tickManager, camera, perspective);
        GameLight light = level.getLightLevel(LocomotiveMob.getTileCoordinate(x), LocomotiveMob.getTileCoordinate(y));
        int drawX = camera.getDrawX(x) - 32;
        int drawY = camera.getDrawY(y) - 47;
        Point sprite = this.getAnimSprite(x, y, this.locomotiveDir);
        drawY += this.getBobbing(x, y);
        final MaskShaderOptions swimMask = this.getSwimMaskShaderOptions(this.inLiquidFloat(x, y));
        final TextureDrawOptionsEnd behind = LocomotiveTextures.locomotive.initDraw().sprite(sprite.x, sprite.y, 64).addMaskShader(swimMask).startGlowOptions(level, this.getID()).light(light).applyEnemyTracker(this, perspective).pos(drawX, drawY += level.getTile(LocomotiveMob.getTileCoordinate(x), LocomotiveMob.getTileCoordinate(y)).getMobSinkingAmount(this));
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

    public static void drawPlacePreview(Level level, int levelX, int levelY, int dir, GameCamera camera) {
        Mob mob = MobRegistry.getMob("locomotive", level);
        if (mob != null) {
            mob.setPos(levelX, levelY, true);
            int tileX = mob.getTileX();
            int tileY = mob.getTileY();
            GameObject object = level.getObject(tileX, tileY);
            if (object instanceof MinecartTrackObject) {
                MinecartTrackObject trackObject = (MinecartTrackObject) object;
                float moveX = 0.0f;
                float moveY = 0.0f;
                if (dir == 0) {
                    moveY = -1.0f;
                } else if (dir == 1) {
                    moveX = 1.0f;
                } else if (dir == 2) {
                    moveY = 1.0f;
                } else {
                    moveX = -1.0f;
                }
                MinecartLines lines = trackObject.getMinecartLines(level, tileX, tileY, moveX, moveY, false);
                MinecartLinePos pos = lines.getMinecartPos(levelX, levelY, dir);
                if (pos != null) {
                    int drawX = camera.getDrawX(pos.x) - 32;
                    int drawY = camera.getDrawY(pos.y) - 47;
                    Point sprite = mob.getAnimSprite((int) pos.x, (int) pos.y, pos.dir);
                    drawY += mob.getBobbing((int) pos.x, (int) pos.y);
                    LocomotiveTextures.locomotive.initDraw().sprite(sprite.x, sprite.y, 64).alpha(0.5f).draw(drawX, drawY += level.getTile(LocomotiveMob.getTileCoordinate(pos.x), LocomotiveMob.getTileCoordinate(pos.y)).getMobSinkingAmount(mob));
                    return;
                }
            }
        }
        int drawX = camera.getDrawX(levelX) - 32;
        int drawY = camera.getDrawY(levelY) - 47;
        LocomotiveTextures.locomotive.initDraw().sprite(0, dir, 64).alpha(0.5f).draw(drawX, drawY += level.getLevelTile(LocomotiveMob.getTileCoordinate(levelX), LocomotiveMob.getTileCoordinate(levelY)).getLiquidBobbing());
    }

    @Override
    public Point getAnimSprite(int x, int y, int dir) {
        Point p = new Point(0, dir);
        if (!this.inLiquid(x, y)) {
            p.x = (int) (this.getWorldEntity().getTime() / 150L % 4L);
        }
        return p;
    }

    @Override
    protected TextureDrawOptions getShadowDrawOptions(Level level, int x, int y, GameLight light, GameCamera camera) {
        return LocomotiveMob.getShadowDrawOptions(this, level, x, y, 0, this.locomotiveDir, light, camera);
    }

    public static TextureDrawOptions getShadowDrawOptions(Mob mob, Level level, int x, int y, int yOffset, int dir, GameLight light, GameCamera camera) {
        GameTexture shadowTexture = LocomotiveTextures.locomotive_shadow;
        int drawX = camera.getDrawX(x) - 32;
        int drawY = camera.getDrawY(y) - 47 + yOffset;
        drawY += mob.getBobbing(x, y);
        return shadowTexture.initDraw().sprite(0, dir, 64).light(light).pos(drawX, drawY += level.getTile(LocomotiveMob.getTileCoordinate(x), LocomotiveMob.getTileCoordinate(y)).getMobSinkingAmount(mob));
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
        return LocomotiveTextures.locomotive_mask[GameMath.limit(this.locomotiveDir, 0, LocomotiveTextures.locomotive_mask.length - 1)];
    }

    @Override
    public int getRiderMaskYOffset() {
        return -10;
    }

    @Override
    public boolean isWaterWalking() {
        GameObject object = this.getLevel().getObject(this.getTileX(), this.getTileY());
        if (object instanceof MinecartTrackObject) {
            return true;
        }
        return super.isWaterWalking();
    }

    @Override
    public Stream<ModifierValue<?>> getDefaultRiderModifiers() {
        return Stream.of(new ModifierValue<Boolean>(BuffModifiers.WATER_WALKING, true));
    }

    @Override
    public void playHitSound() {
    }

    @Override
    public void playHitDeathSound() {
    }

    @Override
    public void playDeathSound() {
    }
}