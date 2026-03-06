import java.util.concurrent.RecursiveAction;


public class QuickSortTask<T extends Comparable<T>> extends RecursiveAction {
    
    private static final long serialVersionUID = 1L;
    
    // Ngưỡng chuyển sang insertion sort
    private static final int THRESHOLD = 100;
    
    private final T[] array;
    private final int start;
    private final int end;
    
    public QuickSortTask(T[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
    }
    
    // Phân chia và xử lý song song với Fork-Join
    @Override
    protected void compute() {
        int size = end - start + 1;
        
        if (size <= THRESHOLD) {
            insertionSort(array, start, end);
            return;
        }
        
        int pivotIndex = partition(array, start, end);
        
        QuickSortTask<T> leftTask = new QuickSortTask<>(array, start, pivotIndex - 1);
        QuickSortTask<T> rightTask = new QuickSortTask<>(array, pivotIndex + 1, end);
        
        leftTask.fork();
        rightTask.compute();
        leftTask.join();
    }
    
    // Chọn pivot theo phương pháp median-of-three
    private void medianOfThree(T[] array, int start, int end) {
        int mid = start + (end - start) / 2;
        
        // Sắp xếp ba phần tử: array[start], array[mid], array[end]
        if (array[start].compareTo(array[mid]) > 0) {
            swap(array, start, mid);
        }
        if (array[start].compareTo(array[end]) > 0) {
            swap(array, start, end);
        }
        if (array[mid].compareTo(array[end]) > 0) {
            swap(array, mid, end);
        }
        
        // Đưa pivot (median) về vị trí end
        swap(array, mid, end);
    }
    
    // Phân hoạch mảng theo pivot
    private int partition(T[] array, int start, int end) {
        // Sử dụng median-of-three để chọn pivot
        medianOfThree(array, start, end);
        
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
    
    private void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}
