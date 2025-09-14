import java.util.List;

enum Status{
    SCHEDULED,ON_GOING,COMPLETED;
}

class Ride {

Driver driver;
Passenger passenger;
FareStrategy fareStrategy;
Location desLocation;
double rideFare;
Status status;
List<Observer> list;

    public Ride(Location desLocation, Driver driver, FareStrategy fareStrategy, Passenger passenger) {
        this.desLocation = desLocation;
        this.driver = driver;
        this.fareStrategy = fareStrategy;
        this.passenger = passenger;
        this.status=Status.SCHEDULED;
        list = new java.util.ArrayList<>();
        list.add(driver);
        list.add(passenger);
    }

    public void setFare(Location desLocation, FareStrategy fareStrategy){
        double distance = passenger.getLocation().findDistance(desLocation);
        this.rideFare = fareStrategy.calculateFare(distance, driver.getVehicle().getRatePerKM());
        notifyUsers("Ride Status: " + Status.SCHEDULED+" with distance: "+distance+" Fare: "+rideFare);
    }

    public void notifyUsers(String msg) {
       for(Observer user : list){
        user.notify(msg);
       }
    }

    public void startRide(){
        this.status = Status.ON_GOING;
        notifyUsers("Ride Status: " + Status.ON_GOING);
    }
        public void completeRide(){
        this.status = Status.COMPLETED;
        notifyUsers("Ride Status: " + Status.COMPLETED);
    }

}
