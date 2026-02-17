import java.util.concurrent.RecursiveAction;
import java.lang.reflect.Array;

/**
 * ForkJoin MergeSort Implementation using RecursiveAction.
 * 
 * This class implements the divide-and-conquer MergeSort algorithm
 * using Java's Fork-Join framework for parallel execution.
 * 
 * @param <T> The type of elements to sort, must be Comparable
 */
public class MergeSortTask<T extends Comparable<T>> extends RecursiveAction {
    
    private static final long serialVersionUID = 1L;
    
    // Threshold for switching to insertion sort (sequential processing)
    private static final int THRESHOLD = 100;
    
    private final T[] array;
    private final int start;
    private final int end;
    
    /**
     * Constructor for MergeSortTask.
     * 
     * @param array The array to sort
     * @param start Starting index (inclusive)
     * @param end Ending index (inclusive)
     */
    public MergeSortTask(T[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
    }
    
    /**
     * The core compute method required by RecursiveAction.
     * 
     * Fork-Join Framework Logic:
     * 1. Check if the problem is small enough (size <= THRESHOLD)
     * 2. If yes, solve it directly using insertion sort (base case)
     * 3. If no, divide the problem into two halves:
     *    - Create left subtask for first half
     *    - Create right subtask for second half
     *    - Fork both tasks to run in parallel
     *    - Wait for both to complete using join()
     *    - Merge the sorted halves
     * 4. This creates a parallel divide-and-conquer tree where both
     *    branches can execute simultaneously on different CPU cores
     */
    @Override
    protected void compute() {
        int size = end - start + 1;
        
        // Base case: If subarray is small, use sequential insertion sort
        if (size <= THRESHOLD) {
            insertionSort(array, start, end);
            return;
        }
        
        // Divide: Split the array into two halves
        int mid = start + (end - start) / 2;
        
        // Conquer: Create subtasks for left and right halves
        MergeSortTask<T> leftTask = new MergeSortTask<>(array, start, mid);
        MergeSortTask<T> rightTask = new MergeSortTask<>(array, mid + 1, end);
        
        // Fork-Join Pattern:
        // Fork both tasks to potentially run in parallel
        leftTask.fork();
        rightTask.fork();
        
        // Wait for both tasks to complete
        leftTask.join();
        rightTask.join();
        
        // Combine: Merge the two sorted halves
        merge(array, start, mid, end);
    }
    
    /**
     * Merges two sorted subarrays into one sorted subarray.
     * 
     * @param array The array containing the subarrays
     * @param start Starting index of the first subarray
     * @param mid Ending index of the first subarray (start of second is mid+1)
     * @param end Ending index of the second subarray
     */
    @SuppressWarnings("unchecked")
    private void merge(T[] array, int start, int mid, int end) {
        // Create temporary arrays for left and right halves
        int leftSize = mid - start + 1;
        int rightSize = end - mid;
        
        // Use reflection to create generic arrays
        T[] leftArray = (T[]) Array.newInstance(
            array.getClass().getComponentType(), leftSize);
        T[] rightArray = (T[]) Array.newInstance(
            array.getClass().getComponentType(), rightSize);
        
        // Copy data to temporary arrays
        System.arraycopy(array, start, leftArray, 0, leftSize);
        System.arraycopy(array, mid + 1, rightArray, 0, rightSize);
        
        // Merge the temporary arrays back into the original array
        int i = 0, j = 0, k = start;
        
        while (i < leftSize && j < rightSize) {
            if (leftArray[i].compareTo(rightArray[j]) <= 0) {
                array[k++] = leftArray[i++];
            } else {
                array[k++] = rightArray[j++];
            }
        }
        
        // Copy remaining elements from left array, if any
        while (i < leftSize) {
            array[k++] = leftArray[i++];
        }
        
        // Copy remaining elements from right array, if any
        while (j < rightSize) {
            array[k++] = rightArray[j++];
        }
    }
    
    /**
     * Insertion sort for small subarrays.
     * Efficient for small datasets and used when size <= THRESHOLD.
     * 
     * @param array The array to sort
     * @param start Starting index
     * @param end Ending index
     */
    private void insertionSort(T[] array, int start, int end) {
        for (int i = start + 1; i <= end; i++) {
            T key = array[i];
            int j = i - 1;
            
            while (j >= start && array[j].compareTo(key) > 0) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = key;
        }
    }
}
