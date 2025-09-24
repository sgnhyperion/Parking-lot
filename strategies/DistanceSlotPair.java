package strategies;

public class DistanceSlotPair implements Comparable<DistanceSlotPair> {
    private final double distanceInMeters;
    private final int slotId;

    public DistanceSlotPair(double distanceInMeters, int slotId) {
        this.distanceInMeters = distanceInMeters;
        this.slotId = slotId;
    }

    @Override
    public int compareTo(DistanceSlotPair other) {
        int distanceComparison = Double.compare(this.distanceInMeters, other.distanceInMeters);
        if (distanceComparison != 0) {
            return distanceComparison;
        }
        return Integer.compare(this.slotId, other.slotId);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DistanceSlotPair that = (DistanceSlotPair) obj;
        return slotId == that.slotId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(slotId);
    }

    public double getDistanceInMeters() {
        return distanceInMeters;
    }

    public int getSlotId() {
        return slotId;
    }

    @Override
    public String toString() {
        return String.format("Slot %d (%.1fm)", slotId, distanceInMeters);
    }
}
