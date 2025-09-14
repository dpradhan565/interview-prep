public class Bike extends Vehicle {
    
    public Bike(String numberPlate) {
        super(numberPlate);
    }

    @Override
    public double getRatePerKM() {
        return 10.0;
    }
}
