
public class Main {
    public static void main(String[] args) {

        ParkingLot lot = new ParkingLot(1, "City Mall");

        ParkingFloor floor1 = new ParkingFloor(1, 1);
        ParkingFloor floor2 = new ParkingFloor(2, 1);

        lot.addFloor(floor1);
        lot.addFloor(floor2);

        Vehicle v1 = new Vehicle(1, "Car", "9876543210", "CAR");
        Vehicle v2 = new Vehicle(2, "Bike", "9876543211", "BIKE");
        Vehicle v3 = new Vehicle(1, "Bus", "9876543211", "BUS");

        ParkingLot.Ticket t1 = lot.parkVehicle(v1);
        ParkingLot.Ticket t2 = lot.parkVehicle(v2);
        ParkingLot.Ticket t3 = lot.parkVehicle(v3);

        lot.unparkVehicle(t1);
        lot.unparkVehicle(t2);
    }
}
