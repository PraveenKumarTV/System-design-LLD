
import java.util.*;

class ParkingFloor {
    int id;
    List<ParkingSpot> spots = new ArrayList<>();

    ParkingFloor(int id, int spotCount) {
        this.id = id;

        for (int i = 1; i <= spotCount; i++) {
            spots.add(new ParkingSpot(i));
        }
    }

    ParkingSpot findAvailableSpot() {
        for (ParkingSpot spot : spots) {
            if (spot.isAvailable()) {
                return spot;
            }
        }
        return null;
    }
}
