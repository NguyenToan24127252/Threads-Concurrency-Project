import java.util.concurrent.RecursiveAction;
import java.lang.reflect.Array;


public class MergeSortTask<T extends Comparable<T>> extends RecursiveAction {
    
    private static final long serialVersionUID = 1L;
    
    // Ngưỡng chuyển sang insertion sort
    private static final int THRESHOLD = 100;
    
    private final T[] array;
    private final int start;
    private final int end;
    
    public MergeSortTask(T[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
    }
    
    // Chia nhỏ mảng và xử lý song song với Fork-Join
    @Override
    protected void compute() {
        int size = end - start + 1;
        
        if (size <= THRESHOLD) {
            insertionSort(array, start, end);
            return;
        }
        
        int mid = start + (end - start) / 2;
        
        MergeSortTask<T> leftTask = new MergeSortTask<>(array, start, mid);
        MergeSortTask<T> rightTask = new MergeSortTask<>(array, mid + 1, end);
        
        leftTask.fork();
        rightTask.fork();
        leftTask.join();
        rightTask.join();
        
        merge(array, start, mid, end);
    }
    
    // Gộp hai mảng con đã sắp xếp
    @SuppressWarnings("unchecked")
    private void merge(T[] array, int start, int mid, int end) {
        int leftSize = mid - start + 1;
        int rightSize = end - mid;
        
        T[] leftArray = (T[]) Array.newInstance(
            array.getClass().getComponentType(), leftSize);
        T[] rightArray = (T[]) Array.newInstance(
            array.getClass().getComponentType(), rightSize);
        
        System.arraycopy(array, start, leftArray, 0, leftSize);
        System.arraycopy(array, mid + 1, rightArray, 0, rightSize);
        
        int i = 0, j = 0, k = start;
        
        while (i < leftSize && j < rightSize) {
            if (leftArray[i].compareTo(rightArray[j]) <= 0) {
                array[k++] = leftArray[i++];
            } else {
                array[k++] = rightArray[j++];
            }
        }
        
        while (i < leftSize) {
            array[k++] = leftArray[i++];
        }
        
        while (j < rightSize) {
            array[k++] = rightArray[j++];
        }
    }
    
    // Insertion sort cho mảng con nhỏ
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
