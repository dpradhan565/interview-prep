import java.util.*;

/**
 * Problem Description:
 * Implements a time-based key-value store, where you can set values for keys at specific timestamps,
 * and retrieve the value for a key at a given timestamp. If there are multiple values for a key before
 * the given timestamp, return the value with the largest timestamp less than or equal to the given timestamp.
 *
 * Intuition:
 * Store all (value, timestamp) pairs for each key in a list, maintaining the order of insertion.
 * For retrieval, use binary search to efficiently find the most recent value at or before the given timestamp.
 *
 * Code:
 * - Uses a HashMap to map each key to a list of (value, timestamp) pairs.
 * - The set() method appends a new pair to the list for the key.
 * - The get() method performs binary search on the list to find the appropriate value.
 *
 * Time Complexity:
 * - set(): O(1) amortized, as adding to the end of an ArrayList is constant time.
 * - get(): O(log n), where n is the number of values set for the key, due to binary search.
 */
class TimeBasedKeyValueStore {

    private Map<String, List<Pair>> map = null;

    public TimeBasedKeyValueStore() {
        map = new HashMap();
    }

    public void set(String key, String value, int timestamp) {
        if (!map.containsKey(key)) {
            map.put(key, new ArrayList<>());
        }
        map.get(key).add(new Pair(value, timestamp));
    }

    public String get(String key, int timestamp) {
        if (!map.containsKey(key)) {
            return "";
        }
        List<Pair> list = map.get(key);
        int low = 0;
        int high = list.size() - 1;
        String result = "";
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (list.get(mid).getTimestamp() <= timestamp) {
                result = list.get(mid).getValue();
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }
}

 class Pair {

    String value;
    int timestamp;

    Pair(String value, int timestamp) {
        this.value = value;
        this.timestamp = timestamp;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public String getValue() {
        return value;
    }
}
