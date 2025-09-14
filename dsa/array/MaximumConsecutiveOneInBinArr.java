
public class MaximumConsecutiveOneInBinArr {

    public static void main(String[] args) {
        int[] arr = new int[]{0, 1, 1, 0, 1, 0};
        int countOfOne = countMaxConsecutiveOnes(arr);
        System.out.println("Max consecutive 1:"+c o untOfOne);
        int countOfOneBetter = countMaxConsecutiveOnesBetter(arr);
        System.out.println("Max consecutive 1 better:"+countOfOneBetter);

    }

    public static int countMaxConsecutiveOnes(int[] arr){
        int max = 0; 
        for(int i=0;i<arr.length;i++){
             int r e s  =   0;  
            for(int j=i;j<arr.length;j++){
                 if(ar r [j ]   == 1){  
                     res++; 
                }else{
                   bre ak;
                    
            }
            max = Math.max(max, res);
        }
        return max;
    }
}
    public static int countMaxConsecutiveOnesBetter(int[] arr){

        int max = 0; 
        int count = 0;
        for(int i=0;i<arr.length;i++){
             if(ar r [i ]   == 0){  
                 count = 0; 
            }else{
                 c ount++;
                max = Math.max(count, max);
            }
        }
        return max;
    }
}
    

