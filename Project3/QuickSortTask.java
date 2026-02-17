import java.util.concurrent.RecursiveAction;

/**
 * ForkJoin QuickSort Implementation using RecursiveAction.
 * 
 * This class implements the divide-and-conquer QuickSort algorithm
 * using Java's Fork-Join framework for parallel execution.
 * 
 * @param <T> The type of elements to sort, must be Comparable
 */
public class QuickSortTask<T extends Comparable<T>> extends RecursiveAction {
    
    private static final long serialVersionUID = 1L;
    
    // Threshold for switching to insertion sort (sequential processing)
    private static final int THRESHOLD = 100;
    
    private final T[] array;
    private final int start;
    private final int end;
    
    /**
     * Constructor for QuickSortTask.
     * 
     * @param array The array to sort
     * @param start Starting index (inclusive)
     * @param end Ending index (inclusive)
     */
    public QuickSortTask(T[] array, int start, int end) {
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
     * 3. If no, divide the problem:
     *    - Choose a pivot and partition the array
     *    - Fork left subtask (runs asynchronously in parallel)
     *    - Compute right subtask (runs in current thread)
     *    - Join left subtask (wait for completion)
     * 4. This creates a parallel divide-and-conquer tree
     */
    @Override
    protected void compute() {
        int size = end - start + 1;
        
        // Base case: If subarray is small, use sequential insertion sort
        if (size <= THRESHOLD) {
            insertionSort(array, start, end);
            return;
        }
        
        // Divide: Partition the array around a pivot
        int pivotIndex = partition(array, start, end);
        
        // Conquer: Create subtasks for left and right partitions
        QuickSortTask<T> leftTask = new QuickSortTask<>(array, start, pivotIndex - 1);
        QuickSortTask<T> rightTask = new QuickSortTask<>(array, pivotIndex + 1, end);
        
        // Fork-Join Pattern:
        // Fork the left task to run in parallel
        leftTask.fork();
        
        // Compute the right task in the current thread
        rightTask.compute();
        
        // Wait for the left task to complete
        leftTask.join();
    }
    
    /**
     * Partitions the array around a pivot element.
     * Uses the last element as pivot (Lomuto partition scheme).
     * 
     * @param array The array to partition
     * @param start Starting index
     * @param end Ending index
     * @return The final position of the pivot
     */
    private int partition(T[] array, int start, int end) {
        T pivot = array[end];
        int i = start - 1;
        
        for (int j = start; j < end; j++) {
            if (array[j].compareTo(pivot) <= 0) {
                i++;
                swap(array, i, j);
            }
        }
        
        swap(array, i + 1, end);
        return i + 1;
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
    
    /**
     * Swaps two elements in the array.
     * 
     * @param array The array
     * @param i First index
     * @param j Second index
     */
    private void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}
