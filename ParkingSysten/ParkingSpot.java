
class ParkingSpot {
    int id;
    boolean occupied;

    ParkingSpot(int id) {
        this.id = id;
        this.occupied = false;
    }

    boolean isAvailable() {
        return !occupied;
    }

    void occupy() {
        if (occupied) {
            throw new IllegalStateException("Spot already occupied");
        }
        occupied = true;
    }

    void release() {
        occupied = false;
    }
}
