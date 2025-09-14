import java.util.Arrays;

public class MergeTwoSortedArrays {
    public static void main(String[] args){
        int[] arr1 = new int[]{1,2,3};
        int [] arr2 = new int[]{4,5,6};
        int n = arr1.length+arr2.length;
        int[] result = new int[n];
        int i=0,j=0,k=0;
        while(i<arr1.length && j<arr2.length){
            if(arr1[i]<arr2[j]){
                result[k]=arr1[i];
                i++;
                k++;
            }else if(arr2[j]<arr1[i]){
                result[k]=arr2[j];
                j++;
                k++;
            }
        }
        while(i<arr1.length ){
                result[k]=arr1[i];
                i++;
                k++;

        }
        while( j<arr2.length){
                result[k]=arr2[j];
                j++;
                k++;
        }
        System.out.println(Arrays.toString(result));

    }
}
