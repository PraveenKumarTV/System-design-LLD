
import java.util.*;

class ParkingLot {
    int id;
    String name;
    List<ParkingFloor> floors = new ArrayList<>();

    ParkingLot(int id, String name) {
        this.id = id;
        this.name = name;
    }

    void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    ParkingSpot findAvailableSpot() {
        for (ParkingFloor floor : floors) {
            ParkingSpot spot = floor.findAvailableSpot();

            if (spot != null) {
                return spot;
            }
        }
        return null;
    }

    Ticket parkVehicle(Vehicle vehicle) {
        ParkingSpot spot = findAvailableSpot();

        if (spot == null) {
            System.out.println("Parking full!");
            return null;
        }

        spot.occupy();

        Ticket ticket = new Ticket(vehicle, spot);

        System.out.println(vehicle.name + " parked at spot " + spot.id);

        return ticket;
    }

    void unparkVehicle(Ticket ticket) {
        if (ticket == null || ticket.completed) {
            System.out.println("Invalid ticket!");
            return;
        }

        ticket.completed = true;
        ticket.endTime = System.currentTimeMillis();

        ticket.spot.release();

        long duration = ticket.endTime - ticket.startTime;
        ticket.price = Math.max(1, (duration / 3600000) + 1) * 20;

        System.out.println("Vehicle exited. Parking fee: Rs." + ticket.price);
    }

    static class Ticket {
        Vehicle vehicle;
        ParkingSpot spot;
        long startTime;
        long endTime;
        long price;
        boolean completed;

        Ticket(Vehicle vehicle, ParkingSpot spot) {
            this.vehicle = vehicle;
            this.spot = spot;
            this.startTime = System.currentTimeMillis();
        }
    }
}
