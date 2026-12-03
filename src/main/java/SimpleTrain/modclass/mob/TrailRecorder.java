package SimpleTrain.modclass.mob;

import java.util.LinkedList;

public class TrailRecorder {
    public static class Sample {
        public final float distance;
        public final float x;
        public final float y;
        public final int dir;

        public Sample(float distance, float x, float y, int dir) {
            this.distance = distance;
            this.x = x;
            this.y = y;
            this.dir = dir;
        }
    }

    private final LinkedList<Sample> samples = new LinkedList<>();
    private float totalDistance = 0.0f;

    public void record(float deltaDistance, float x, float y, int dir, float maxHistoryDistance) {
        if (deltaDistance <= 0.0f && !this.samples.isEmpty()) {
            return;
        }
        this.totalDistance += deltaDistance;
        this.samples.addLast(new Sample(this.totalDistance, x, y, dir));
        while (this.samples.size() > 1 && this.totalDistance - this.samples.getFirst().distance > maxHistoryDistance) {
            this.samples.removeFirst();
        }
    }

    public float getTotalDistance() {
        return this.totalDistance;
    }

    public Sample getAt(float targetDistance) {
        if (this.samples.isEmpty()) {
            return null;
        }
        if (targetDistance <= this.samples.getFirst().distance) {
            return this.samples.getFirst();
        }
        if (targetDistance >= this.samples.getLast().distance) {
            return this.samples.getLast();
        }
        Sample previous = this.samples.getFirst();
        for (Sample current : this.samples) {
            if (current.distance >= targetDistance) {
                float span = current.distance - previous.distance;
                float t = span <= 0.0f ? 0.0f : (targetDistance - previous.distance) / span;
                float x = previous.x + (current.x - previous.x) * t;
                float y = previous.y + (current.y - previous.y) * t;
                return new Sample(targetDistance, x, y, previous.dir);
            }
            previous = current;
        }
        return this.samples.getLast();
    }
}