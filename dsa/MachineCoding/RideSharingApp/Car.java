public class Car extends Vehicle{
    
    public Car(String numberPlate) {
        super(numberPlate);
    }

    @Override
    public double getRatePerKM() {
        return 15.0;
    }
}
