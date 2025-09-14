public class SharedStrategy implements FareStrategy{

    @Override
    public double calculateFare(double distance,double rate) {
        return rate*distance*10.0;
    }


    
}
