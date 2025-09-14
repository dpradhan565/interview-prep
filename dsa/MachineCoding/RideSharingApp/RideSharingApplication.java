
import java.util.ArrayList;
import java.util.List;

public class RideSharingApplication {

//Find nearest available driver
    List<Driver> driverList;

    public RideSharingApplication() {
        driverList = new ArrayList<>();
    }

    public void addDriver(Driver driver) {
        driverList.add(driver);
    }

    public void requestRide(Passenger passenger, Location destination, FareStrategy fareStrategy) {
        if (driverList == null) {
            System.out.println("No drivers available");
            return;
        }
        double minDist = Double.MAX_VALUE;
        Driver allocatedDriver = null;
        for (Driver driver : driverList) {
            double driverDistance = driver.getLocation().findDistance(passenger.getLocation());
            if (minDist > driverDistance) {
                minDist = driverDistance;
                allocatedDriver = driver;
            }
        }
        driverList.remove(allocatedDriver);
//Create ride
        Ride ride = new Ride(destination, allocatedDriver, fareStrategy, passenger);
        ride.setFare(destination, fareStrategy);
        ride.startRide();
        ride.completeRide();
        driverList.add(allocatedDriver);

    }
//Find calculate fare
//release driver

}
