# Đồ Án Chapter 4 - Threads & Concurrency 

[![C](https://img.shields.io/badge/C-00599C?style=flat&logo=c&logoColor=white)](https://en.wikipedia.org/wiki/C_(programming_language))
[![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Pthreads](https://img.shields.io/badge/Pthreads-blue?style=flat)](https://en.wikipedia.org/wiki/Pthreads)
[![Fork-Join](https://img.shields.io/badge/Fork--Join-green?style=flat)](https://docs.oracle.com/javase/tutorial/essential/concurrency/forkjoin.html)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> Repository chứa 3 programming projects trong sách Abraham-Silberschatz-Operating-System-Concepts-10th-2018 minh họa lập trình đa luồng (multithreading) và song song (parallel computing) sử dụng Pthreads (C) và Fork-Join Framework (Java).

---

## 📋 Mục Lục

- [Giới Thiệu](#-giới-thiệu)
- [Cấu Trúc Thư Mục](#-cấu-trúc-thư-mục)
- [Project 1: Sudoku Solution Validator](#-project-1-sudoku-solution-validator)
- [Project 2: Multithreaded Sorting Application](#-project-2-multithreaded-sorting-application)
- [Project 3: Fork-Join Sorting Application](#-project-3-fork-join-sorting-application)
- [Hướng Dẫn Cài Đặt & Biên Dịch](#-hướng-dẫn-cài-đặt--biên-dịch)

---

## 🎯 Giới Thiệu

Repository này triển khai **3 bài toán kinh điển** trong lập trình đa luồng và xử lý song song:

1. **Sudoku Validator** - Kiểm tra tính hợp lệ của bảng Sudoku sử dụng 11 luồng song song
2. **Multithreaded Sorting** - Sắp xếp mảng bằng kỹ thuật chia để trị với 2 luồng + 1 luồng merge
3. **Fork-Join Sorting** - So sánh hiệu năng QuickSort và MergeSort song song trên Java Fork-Join Framework

---

## 📁 Cấu Trúc Thư Mục

```
├── LICENSE
├── README.md
├── Project1/
│   └── sudoku.c                    # Sudoku validator với 11 threads
├── Project2/
│   ├── multi_sort.c                # Multithreaded sorting với ncurses UI
│   └── REPORT_PROJECT_2.md
└── Project3/
    ├── Main.java                   # Driver class cho Fork-Join demo
    ├── MergeSortTask.java          # Parallel MergeSort implementation
    ├── QuickSortTask.java          # Parallel QuickSort implementation
    └── REPORT_PROJECT_3.md
```

---

## Project 1: Sudoku Solution Validator

### Mục Tiêu

Kiểm tra tính hợp lệ của bảng Sudoku 9×9 bằng cách sử dụng **11 luồng song song**, mỗi luồng kiểm tra một phần riêng biệt của bảng.

### Số Lượng Thread

| Thread ID | Nhiệm Vụ | Tham Số |
|-----------|----------|---------|
| **0** | Kiểm tra 9 cột | `index = 0` |
| **1** | Kiểm tra 9 hàng | `index = 1` |
| **2-10** | Kiểm tra 9 ô vuông 3×3 | `row, col, index` |

### Thiết Kế Chi Tiết

#### Cấu Trúc Dữ Liệu

```c
typedef struct {
    int row;      // Hàng bắt đầu (cho subgrid)
    int col;      // Cột bắt đầu (cho subgrid)
    int index;    // ID của thread (0-10)
} parameters;
```

#### Cách Truyền Tham Số

```c
// Thread kiểm tra cột
params[0] = (parameters *) malloc(sizeof(parameters));
params[0]->index = 0;
pthread_create(&threads[0], NULL, CheckColumm, (void *) params[0]);

// Thread kiểm tra ô vuông 3×3
int count = 2;
for (int h = 0; h < 9; h += 3) {
    for (int c = 0; c < 9; c += 3) {
        params[count]->row = h;      // Hàng bắt đầu
        params[count]->col = c;      // Cột bắt đầu
        params[count]->index = count; // Thread ID
        pthread_create(&threads[count], NULL, CheckSquare, (void *) params[count]);
        count++;
    }
}
```

### Luồng Hoạt Động

```
1. Main Thread khởi tạo mảng sudoku[9][9] và results[11]
2. Tạo 11 threads:
   ├── Thread 0: CheckColumm() - kiểm tra từng cột
   ├── Thread 1: CheckRow() - kiểm tra từng hàng  
   └── Thread 2-10: CheckSquare() - kiểm tra từng ô 3×3
3. Mỗi worker thread:
   ├── Kiểm tra phạm vi [1-9]
   ├── Kiểm tra trùng lặp bằng mảng check[10]
   └── Ghi kết quả vào results[index] (0 = invalid, 1 = valid)
4. Main thread gọi pthread_join() cho 11 threads
5. Kiểm tra mảng results[] - chỉ valid nếu tất cả = 1
```

### Cách Trả Kết Quả

- Sử dụng **mảng global** `int results[11]`
- Mỗi thread ghi `results[index] = 1` (valid) hoặc `0` (invalid)
- Main thread đọc mảng sau khi join tất cả threads
- **Không cần mutex** vì mỗi thread ghi vào index riêng (no race condition)

### Thuật Toán Validation

```c
// Kiểm tra hàng/cột/subgrid
int check[10] = {0};  // Mảng đánh dấu số xuất hiện
for each element in region:
    if (num < 1 || num > 9) -> INVALID
    if (check[num] == 1) -> DUPLICATE -> INVALID
    check[num] = 1;
```

**Logic**: Mỗi số từ 1-9 chỉ xuất hiện đúng 1 lần trong mỗi hàng/cột/subgrid.

---

## Project 2: Multithreaded Sorting Application

### Mục Tiêu

Sắp xếp mảng số nguyên bằng kỹ thuật **divide-and-conquer** với đa luồng, kết hợp **giao diện ncurses** để minh họa trực quan.

### Số Lượng Thread

| Thread ID | Nhiệm Vụ | Phạm Vi |
|-----------|----------|---------|
| **Thread 1** | Sort nửa trái | `[0, mid-1]` |
| **Thread 2** | Sort nửa phải | `[mid, size-1]` |
| **Thread 3** | Merge 2 nửa đã sort | Toàn bộ mảng |

### Thiết Kế Chi Tiết

#### Cấu Trúc Dữ Liệu

```c
typedef struct {
    int start_index;  // Chỉ số bắt đầu trong mảng global
    int end_index;    // Chỉ số kết thúc trong mảng global
    int y, x;         // Tọa độ hiển thị trên ncurses
    char *title;      // Tiêu đề hiển thị
    int color;        // Màu sắc
} parameters;
```

#### Mảng Global

```c
int *original;  // Mảng gốc (được sort in-place bởi 2 threads)
int *merged;    // Mảng kết quả sau merge
int total_size; // Kích thước mảng
```

### Luồng Hoạt Động

```
1. Input Phase (trước ncurses):
   └── Nhập size và các phần tử từ bàn phím
   
2. Display Phase (với ncurses):
   ├── Hiển thị ORIGINAL LIST
   ├── Tạo Thread 1 & 2 song song
   │   ├── Thread 1: Bubble sort trên [0, mid-1]
   │   └── Thread 2: Bubble sort trên [mid, size-1]
   ├── Join cả 2 threads
   ├── Hiển thị 2 sublists đã sort
   ├── Tạo Thread 3 (merge)
   │   └── Trộn 2 nửa đã sort vào mảng merged[]
   ├── Join thread 3
   └── Hiển thị FINAL SORTED LIST
```

### Cách Truyền Tham Số

```c
int mid = total_size / 2;

// Thread 1: Sort nửa trái
parameters p1 = {0, mid - 1, 10, 5, "Sublist 0", 2};
pthread_create(&th1, NULL, sort_worker, &p1);

// Thread 2: Sort nửa phải  
parameters p2 = {mid, total_size - 1, 10, 45, "Sublist 1", 2};
pthread_create(&th2, NULL, sort_worker, &p2);
```

### Cách Chia Dữ Liệu

- **Không copy mảng con** - tất cả threads thao tác trên mảng `original[]` global
- Mỗi thread nhận `start_index` và `end_index` để xác định phần cần xử lý
- **Không có data race** vì 2 threads xử lý 2 phạm vi rời rạc

### Cơ Chế Merge

```c
void *merge_worker(void *param) {
    int mid = total_size / 2;
    int i = 0;         // Con trỏ nửa trái
    int j = mid;       // Con trỏ nửa phải
    int k = 0;         // Con trỏ mảng merged
    
    // Two-pointer merge algorithm
    while (i < mid && j < total_size) {
        if (original[i] < original[j])
            merged[k++] = original[i++];
        else
            merged[k++] = original[j++];
    }
    // Copy phần còn lại
    while (i < mid) merged[k++] = original[i++];
    while (j < total_size) merged[k++] = original[j++];
}
```

### Thuật Toán Sử Dụng

- **Bubble Sort** cho mỗi nửa (O(n²) nhưng đơn giản minh họa)
- **Two-Pointer Merge** để trộn 2 nửa đã sort (O(n))

---

## Project 3: Fork-Join Sorting Application

### Mục Tiêu

So sánh hiệu năng của **QuickSort** và **MergeSort** song song sử dụng **Java Fork-Join Framework**.

### Kiến Trúc Tổng Quan

```
Main.java (Driver)
├── ForkJoinPool (auto-configured với số CPU cores)
├── QuickSortTask.java (extends RecursiveAction)
│   ├── compute() - divide & conquer
│   ├── partition() - Lomuto scheme
│   └── insertionSort() - base case (size <= 100)
└── MergeSortTask.java (extends RecursiveAction)
    ├── compute() - divide & conquer
    ├── merge() - two-pointer merge
    └── insertionSort() - base case (size <= 100)
```

### ForkJoinPool & RecursiveAction

#### ForkJoinPool

```java
ForkJoinPool pool = new ForkJoinPool();
// Tự động sử dụng Runtime.getRuntime().availableProcessors() threads
```

- **Work-stealing algorithm**: Thread rảnh có thể "đánh cắp" task từ thread bận
- Tối ưu cho **recursive divide-and-conquer tasks**

#### RecursiveAction

```java
public class QuickSortTask<T extends Comparable<T>> extends RecursiveAction {
    private static final int THRESHOLD = 100;
    
    @Override
    protected void compute() {
        if (size <= THRESHOLD) {
            insertionSort();  // Base case - sequential
            return;
        }
        
        // Recursive case - parallel
        int pivotIndex = partition();
        QuickSortTask leftTask = new QuickSortTask(...);
        QuickSortTask rightTask = new QuickSortTask(...);
        
        leftTask.fork();        // Async execution
        rightTask.compute();    // Execute in current thread
        leftTask.join();        // Wait for left task
    }
}
```

### QuickSort Implementation

#### Fork-Join Pattern

```
compute()
├── if (size <= 100) -> insertionSort() [BASE CASE]
└── else:
    ├── pivotIndex = partition()
    ├── leftTask = QuickSortTask(start, pivotIndex-1)
    ├── rightTask = QuickSortTask(pivotIndex+1, end)
    ├── leftTask.fork()      // Chạy async
    ├── rightTask.compute()  // Chạy ở thread hiện tại
    └── leftTask.join()      // Đợi left task hoàn thành
```

#### Partition Algorithm (Lomuto Scheme)

```java
private int partition(T[] array, int start, int end) {
    T pivot = array[end];  // Chọn phần tử cuối làm pivot
    int i = start - 1;
    
    for (int j = start; j < end; j++) {
        if (array[j] <= pivot) {
            swap(array, ++i, j);
        }
    }
    swap(array, i + 1, end);
    return i + 1;  // Vị trí cuối cùng của pivot
}
```

### MergeSort Implementation

#### Fork-Join Pattern

```
compute()
├── if (size <= 100) -> insertionSort() [BASE CASE]
└── else:
    ├── mid = (start + end) / 2
    ├── leftTask = MergeSortTask(start, mid)
    ├── rightTask = MergeSortTask(mid+1, end)
    ├── leftTask.fork()   // Chạy async
    ├── rightTask.fork()  // Chạy async
    ├── leftTask.join()   // Đợi left task
    ├── rightTask.join()  // Đợi right task
    └── merge(start, mid, end)
```

#### Merge Algorithm

```java
private void merge(T[] array, int start, int mid, int end) {
    // Tạo 2 mảng tạm
    T[] leftArray = copy(array, start, mid);
    T[] rightArray = copy(array, mid+1, end);
    
    // Two-pointer merge
    int i = 0, j = 0, k = start;
    while (i < leftSize && j < rightSize) {
        if (leftArray[i] <= rightArray[j])
            array[k++] = leftArray[i++];
        else
            array[k++] = rightArray[j++];
    }
    // Copy remaining elements
    while (i < leftSize) array[k++] = leftArray[i++];
    while (j < rightSize) array[k++] = rightArray[j++];
}
```

### Threshold & Base Case

- **THRESHOLD = 100**: Khi subarray có ≤ 100 phần tử
- Chuyển sang **Insertion Sort** (sequential)
- **Lý do**: 
  - Overhead của tạo task > lợi ích song song khi dữ liệu nhỏ
  - Insertion Sort hiệu quả cho mảng nhỏ (O(n²) nhưng constant thấp)

### Cách Truyền Tham Số

```java
// Constructor nhận mảng và phạm vi
public QuickSortTask(T[] array, int start, int end) {
    this.array = array;    // Reference đến mảng gốc
    this.start = start;    // Chỉ số bắt đầu
    this.end = end;        // Chỉ số kết thúc
}
```

- **Không copy mảng** - tất cả tasks chia sẻ cùng 1 mảng
- Mỗi task chỉ xử lý đoạn `[start, end]` của mảng
- **Thread-safe** vì các phạm vi không overlap

### Cách Trả Kết Quả

- Không cần return value - **sort in-place** trên mảng gốc
- RecursiveAction không return giá trị (void compute())
- Fork-Join framework tự động đồng bộ khi `join()`

---

## 🛠 Hướng Dẫn Cài Đặt & Biên Dịch

### Yêu Cầu Hệ Thống

#### Project 1 & 2 (C + Pthreads)

- **GCC** với hỗ trợ Pthreads
- **ncurses library** (cho Project 2)

**Ubuntu/Debian:**
```bash
sudo apt-get update
sudo apt-get install gcc libpthread-stubs0-dev libncurses5-dev libncursesw5-dev
```

**macOS:**
```bash
brew install gcc ncurses
```

**Windows (MinGW/MSYS2):**
```bash
pacman -S mingw-w64-x86_64-gcc mingw-w64-x86_64-ncurses
```

#### Project 3 (Java)

- **JDK 17 hoặc cao hơn**
- Fork-Join framework có sẵn từ Java 7+

```bash
# Kiểm tra version
java -version
javac -version
```

### Biên Dịch & Chạy

#### Project 1: Sudoku Validator

```bash
cd Project1

# Biên dịch
gcc -pthread sudoku.c -o sudoku

# Chạy
./sudoku
```

#### Project 2: Multithreaded Sorting

```bash
cd Project2

# Biên dịch (Linux/macOS)
gcc -pthread multi_sort.c -o multi_sort -lncurses

# Biên dịch (Windows với MinGW)
gcc -pthread multi_sort.c -o multi_sort.exe -lncursesw

# Chạy
./multi_sort

# Input mẫu:
# Nhap so luong phan tu: 10
# Nhap 10 phan tu: 64 34 25 12 22 11 90 88 45 50
```

#### Project 3: Fork-Join Sorting

```bash
cd Project3

# Biên dịch
javac Main.java QuickSortTask.java MergeSortTask.java

# Chạy
java Main
```

---


## 🌟 Tổng Kết

Repository này minh họa **3 mô hình song song** khác nhau:

| Model | Project | Framework | Đặc Điểm |
|-------|---------|-----------|----------|
| **Static Parallelism** | Project 1 | Pthreads | Fixed 11 threads, disjoint tasks |
| **Pipeline Parallelism** | Project 2 | Pthreads | Sort → Merge pipeline |
| **Recursive Parallelism** | Project 3 | Fork-Join | Dynamic task tree, work-stealing |

---

<div align="center">

**⭐ Nếu thấy hữu ích, hãy star repo này! ⭐**

</div>