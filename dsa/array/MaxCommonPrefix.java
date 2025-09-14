public class MaxCommonPrefix {
    public static void main(String[] args){
        String[] input ={"lower","lower","low"};
        String match = input[0];
        for(String s : input){
            while(s.indexOf(match)==-1){
                match = match.substring(0,match.length()-1);
            }
            if(match.isEmpty()) break;
        }
        System.out.println("Max common substring: " + match);   
    }
}
