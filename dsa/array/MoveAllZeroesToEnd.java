
class MoveAllZeroesToEnd {

    public static void main(String args[]) {
        int[] arr = {3, 0, 6, 0, 8};
        moveZeroesToEndBruteForce(arr);
    }
    public static void moveZeroesToEndBruteForce(int[] arr) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == 0) {
                for (int j = i + 1; j < arr.length; j++) {
                    if (arr[j] != 0) {
                        // Swap arr[i] and arr[j]
                        int temp = arr[i];
                        arr[i] = arr[j];
                        arr[j] = temp;
                        break;
                    }
                }
            }
        }

        // Print the updated array
        for (int num : arr) {
            System.out.print(num + " ");
        }
    }
    public static void moveZeroesToEndBrute(int[] arr){
        int count =0;
		for(int i = 0;i< arr.length;i++){
			if(arr[i] != 0){
				swap(arr,count,i);
				count++;
			}
		}
    }
    public static void swap(int[] arr, int i, int j){
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;

    }
}