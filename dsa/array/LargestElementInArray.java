public class LargestElementInArray {
    public static void main(String args[]){
        int[] arr = {3,4,2,6,8};
        int largestIndex = 0;
        for(int i=1;i<arr.length;i++){
            largestIndex = arr[i]<arr[largestIndex]?largestIndex:i;
        }
        System.out.println("Largest element is at index: " + largestIndex);
    }
}
// This code finds the index of the largest element in an array by iterating through the array and comparing each element with the current largest element.