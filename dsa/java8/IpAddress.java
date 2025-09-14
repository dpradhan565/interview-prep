import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
public class IpAddress {

    /**4. Given a list of logs with IP addresses in the following format.[
lines = ["10.0.0.1 - GET 2020-08-24", "10.0.0.1 - GET 2020-08-24", "10.0.0.2 - GET 2020-08-20"]

Return the most frequent IP address from the logs. The retuned IP address value must be in a string format. If multiple IP addresses have the count equal to max count, 
then return the address as a comma-separated string with IP addresses in sorted order.**/

    public static void main(String args[]){
        String[] lines ={"10.0.0.1 - GET 2020-08-24", "10.0.0.1 - GET 2020-08-24", "10.0.0.2 - GET 2020-08-20"};
        Map<String,Integer> freqMap = new HashMap();
        for(int i=0;i<lines.length;i++){
            String s = lines[i].split(" - ")[0];
            if(freqMap.containsKey(s)){
                freqMap.put(s,freqMap.get(s)+1);
            }else{
                freqMap.put(s,1);
            }
        }
        PriorityQueue<Map.Entry<String,Integer>> maxHeap = new PriorityQueue<>(( e1,  e2)->{
           return  e2.getValue() - e1.getValue();
        });
        for(Map.Entry entry : freqMap.entrySet()){
            maxHeap.add(entry);
        }
        System.out.println(maxHeap.poll().getKey());
        
    }
}
