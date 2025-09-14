public class StandardStrategy implements FareStrategy {

    @Override
    public double calculateFare(double distance,double rate) {
        return rate*distance*20;
    }
    
}
