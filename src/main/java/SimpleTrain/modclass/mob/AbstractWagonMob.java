package SimpleTrain.modclass.mob;

import necesse.engine.network.PacketReader;
import necesse.engine.network.PacketWriter;
import necesse.engine.save.LoadData;
import necesse.engine.save.SaveData;
import necesse.entity.mobs.Attacker;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.summon.SummonedMob;

public abstract class AbstractWagonMob extends SummonedMob {
    public static float COUPLING_DISTANCE = 48.0f;
    public int locomotiveUniqueID = -1;
    public int wagonSlotIndex = -1;
    protected int wagonDir;

    public AbstractWagonMob(int health) {
        super(health);
        this.isSummoned = true;
        this.staySmoothSnapped = true;
    }

    @Override
    public void addSaveData(SaveData save) {
        super.addSaveData(save);
        save.addInt("locomotiveUniqueID", this.locomotiveUniqueID);
        save.addInt("wagonSlotIndex", this.wagonSlotIndex);
        save.addInt("wagonDir", this.wagonDir);
    }

    @Override
    public void applyLoadData(LoadData save) {
        super.applyLoadData(save);
        this.locomotiveUniqueID = save.getInt("locomotiveUniqueID", this.locomotiveUniqueID);
        this.wagonSlotIndex = save.getInt("wagonSlotIndex", this.wagonSlotIndex);
        this.wagonDir = save.getInt("wagonDir", this.wagonDir);
    }

    @Override
    public void setupMovementPacket(PacketWriter writer) {
        super.setupMovementPacket(writer);
        writer.putNextMaxValue(this.wagonDir, 3);
    }

    @Override
    public void applyMovementPacket(PacketReader reader, boolean isDirect) {
        super.applyMovementPacket(reader, isDirect);
        this.wagonDir = reader.getNextMaxValue(3);
    }

    @Override
    public void serverTick() {
        super.serverTick();
        this.followLocomotive();
    }

    @Override
    public void clientTick() {
        super.clientTick();
        this.followLocomotive();
    }

    public TrainLocomotive getLocomotive() {
        if (this.locomotiveUniqueID == -1 || this.getLevel() == null) {
            return null;
        }
        Mob mob = this.getLevel().entityManager.mobs.get(this.locomotiveUniqueID, false);
        if (mob instanceof TrainLocomotive) {
            return (TrainLocomotive) mob;
        }
        return null;
    }

    protected void followLocomotive() {
        TrainLocomotive locomotive = this.getLocomotive();
        if (locomotive == null) {
            return;
        }
        AbstractWagonMob[] attachedWagons = locomotive.getAttachedWagons();
        if (this.wagonSlotIndex >= 0 && this.wagonSlotIndex < attachedWagons.length) {
            attachedWagons[this.wagonSlotIndex] = this;
        }
        float lookback = (this.wagonSlotIndex + 1) * COUPLING_DISTANCE;
        float targetDistance = locomotive.getTrail().getTotalDistance() - lookback;
        TrailRecorder.Sample sample = locomotive.getTrail().getAt(targetDistance);
        if (sample != null) {
            this.x = sample.x;
            this.y = sample.y;
            this.wagonDir = sample.dir;
            this.setDir(sample.dir);
            if (sample.dir == 1) {
                this.dx = 1.0f;
                this.dy = 0.0f;
            } else if (sample.dir == 3) {
                this.dx = -1.0f;
                this.dy = 0.0f;
            } else if (sample.dir == 2) {
                this.dx = 0.0f;
                this.dy = 1.0f;
            } else {
                this.dx = 0.0f;
                this.dy = -1.0f;
            }
            this.sendMovementPacket(false);
        }
    }

    @Override
    public boolean canBeHit(Attacker attacker) {
        return false;
    }

    @Override
    public boolean canPushMob(Mob other) {
        return false;
    }
}