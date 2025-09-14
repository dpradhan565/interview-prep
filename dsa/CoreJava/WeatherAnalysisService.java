import java.util.*;
import java.util.stream.Collectors;

public class WeatherAnalysisService {

    // ✅ Task 1: Calculate the average temperature
    public double calculateAverageTemperature(List<WeatherData> dataList) {
        if (dataList == null || dataList.isEmpty()) return 0.0;
        double total = 0.0;
        for (WeatherData data : dataList) {
            total += data.getTemperature();
        }
        return total / dataList.size();
    }

    // ✅ Task 2: Calculate the maximum temperature
    public double calculateMaxTemperature(List<WeatherData> dataList) {
        return dataList.stream()
                       .mapToDouble(WeatherData::getTemperature)
                       .max()
                       .orElse(Double.MIN_VALUE);
    }

    // ✅ Task 3: Calculate the minimum temperature
    public double calculateMinTemperature(List<WeatherData> dataList) {
        return dataList.stream()
                       .mapToDouble(WeatherData::getTemperature)
                       .min()
                       .orElse(Double.MAX_VALUE);
    }

    // ✅ Task 4: Find the location with the highest humidity
    public String getLocationWithHighestHumidity(List<WeatherData> dataList) {
        return dataList.stream()
                       .max(Comparator.comparingDouble(WeatherData::getHumidity))
                       .map(WeatherData::getLocation)
                       .orElse(null);
    }

    // ✅ Task 5: Calculate average humidity
    public double calculateAverageHumidity(List<WeatherData> dataList) {
        if (dataList == null || dataList.isEmpty()) return 0.0;
        return dataList.stream()
                       .mapToDouble(WeatherData::getHumidity)
                       .average()
                       .orElse(0.0);
    }

    // ✅ Task 6: Calculate average wind speed
    public double calculateAverageWindSpeed(List<WeatherData> dataList) {
        if (dataList == null || dataList.isEmpty()) return 0.0;
        return dataList.stream()
                       .mapToDouble(WeatherData::getWindSpeed)
                       .average()
                       .orElse(0.0);
    }

    // ✅ Task 7: Count how many days had a specific condition
    public long countDaysWithCondition(List<WeatherData> dataList, String condition) {
        if (condition == null || condition.isEmpty()) return 0;
        return dataList.stream()
                       .filter(data -> condition.equalsIgnoreCase(data.getCondition()))
                       .count();
    }

    // ✅ Task 8: Get all locations with temperature above a threshold
    public List<String> getLocationsWithTemperatureAbove(List<WeatherData> dataList, double threshold) {
        return dataList.stream()
                       .filter(data -> data.getTemperature() > threshold)
                       .map(WeatherData::getLocation)
                       .distinct()
                       .collect(Collectors.toList());
    }

    // ✅ Task 9: Group weather data by condition
    public Map<String, List<WeatherData>> groupByCondition(List<WeatherData> dataList) {
        return dataList.stream()
                       .collect(Collectors.groupingBy(WeatherData::getCondition));
    }

    // ✅ Task 10: Sort weather data by temperature descending
    public List<WeatherData> sortByTemperatureDescending(List<WeatherData> dataList) {
        return dataList.stream()
                       .sorted(Comparator.comparingDouble(WeatherData::getTemperature).reversed())
                       .collect(Collectors.toList());
    }

    // ✅ Task 11: Find the most common weather condition
    public String getMostCommonCondition(List<WeatherData> dataList) {
        return dataList.stream()
                       .collect(Collectors.groupingBy(WeatherData::getCondition, Collectors.counting()))
                       .entrySet().stream()
                       .max(Map.Entry.comparingByValue())
                       .map(Map.Entry::getKey)
                       .orElse(null);
    }

    // ✅ Task 12: Filter data by location
    public List<WeatherData> filterByLocation(List<WeatherData> dataList, String location) {
        if (location == null || location.isEmpty()) return Collections.emptyList();
        return dataList.stream()
                       .filter(data -> location.equalsIgnoreCase(data.getLocation()))
                       .collect(Collectors.toList());
    }
}
