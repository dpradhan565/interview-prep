public class MaximumDifference {
    public static void main(String[] args) {
        int[] arr = new int[]{4,6,7,8,3,2,1};
        int maxDiff1 = findMAxDiffBruteForce(arr);
        int maxDiffBetter = findMAxDiffBetter(arr);
        System.err.println("Max Diff: "+maxDiff1);
        System.err.println("Max Diff: "+maxDiffBetter);
    }
    public static int findMAxDiffBruteForce(int[] arr){
        if(arr.length < 2){
            return 0;
        }
        int maxDiff = Integer.MIN_VALUE;
        for(int i=0;i<arr.length;i++){
            for(int j=i;j<arr.length;j++){
                maxDiff = Math.max(maxDiff,Math.abs(arr[j]-arr[i]));
            }
        }
        return maxDiff;
    }
        public static int findMAxDiffBetter(int[] arr){
        if(arr.length < 2){
            return 0;
        }
        int maxVal = Integer.MIN_VALUE;
        int minVal = Integer.MAX_VALUE;
        for(int i=0;i<arr.length;i++){
            maxVal = Math.max(maxVal, arr[i]);
            minVal = Math.min(minVal, arr[i]);
        }
        return maxVal-minVal;
    }
}
