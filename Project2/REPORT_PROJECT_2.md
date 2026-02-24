# BÁO CÁO PROJECT 2 - MULTITHREADED SORTING APPLICATION

**Họ và tên:** [Điền tên sinh viên]  
**MSSV:** [Điền MSSV]  
**Lớp:** [Điền lớp]

---

## 1. Tổng quan

Project 2 yêu cầu xây dựng một chương trình sắp xếp đa luồng (multithreaded sorting) hoạt động theo mô hình chia để trị. Chương trình thực hiện các bước sau:

1. **Chia mảng**: Một mảng số nguyên được chia thành hai mảng con có kích thước bằng nhau
2. **Sắp xếp song song**: Hai luồng sắp xếp (sorting threads) độc lập sẽ sắp xếp mỗi mảng con bằng thuật toán Bubble Sort
3. **Trộn kết quả**: Luồng thứ ba (merging thread) sẽ trộn hai mảng con đã được sắp xếp thành một mảng hoàn chỉnh

**Đặc điểm chính:**
- Sử dụng thư viện POSIX Threads (pthread) để tạo và quản lý các luồng
- Dùng mảng toàn cục (global array) để chia sẻ dữ liệu giữa các luồng
- Sử dụng thư viện ncurses để tạo giao diện đồ họa trên terminal, hiển thị trực quan quá trình sắp xếp
- Hỗ trợ nhập mảng động với kích thước tùy ý

Chương trình minh họa rõ khái niệm lập trình đa luồng, đồng bộ hóa giữa các luồng, và cách chia sẻ dữ liệu trong môi trường đa luồng.

---

## 2. Phân tích cấu trúc dữ liệu

### 2.1. Biến toàn cục

Chương trình sử dụng 3 biến toàn cục để chia sẻ dữ liệu giữa các luồng:

```c
int *original;      // Mảng gốc chứa dữ liệu đầu vào (cấp phát động)
int *merged;        // Mảng chứa kết quả sau khi trộn (cấp phát động)
int total_size;     // Kích thước của mảng
```

**Giải thích:**
- `original`: Mảng được cấp phát động, chứa dữ liệu đầu vào và là nơi các luồng sắp xếp thao tác trực tiếp
- `merged`: Mảng được cấp phát động với kích thước bằng `original`, chứa kết quả cuối cùng sau khi trộn
- `total_size`: Lưu trữ số lượng phần tử của mảng, được nhập từ người dùng

### 2.2. Cấu trúc parameters

```c
typedef struct {
    int start_index;    // Chỉ số bắt đầu của đoạn cần sắp xếp
    int end_index;      // Chỉ số kết thúc của đoạn cần sắp xếp
    int y;              // Tọa độ y để vẽ trên màn hình
    int x;              // Tọa độ x để vẽ trên màn hình
    char *title;        // Tiêu đề hiển thị
    int color;          // Mã màu cho giao diện
} parameters;
```

**Giải thích:**
- Struct này được dùng để truyền tham số cho các luồng sắp xếp
- `start_index` và `end_index`: Xác định phạm vi phần tử mà luồng cần xử lý trong mảng `original`
- `y, x, title, color`: Các tham số phục vụ hiển thị giao diện bằng ncurses

---

## 3. Phân tích các hàm

### 3.1. Hàm `draw_pretty_box()`

```c
void draw_pretty_box(int y, int x, char *title, int *arr, int n, int color_pair)
```

**Chức năng:** Vẽ một hộp đẹp mắt trên terminal để hiển thị mảng số nguyên

**Tham số:**
- `y, x`: Tọa độ vị trí vẽ hộp trên màn hình
- `title`: Tiêu đề của hộp
- `arr`: Con trỏ trỏ đến mảng cần hiển thị
- `n`: Số lượng phần tử trong mảng
- `color_pair`: Mã màu sắc

**Cách hoạt động:**
1. Bật màu sắc với `attron(COLOR_PAIR(color_pair))`
2. Tạo cửa sổ mới với kích thước động: chiều rộng = `(n * 4) + 10`, chiều cao = 5
3. Vẽ khung hộp bằng `box()`
4. Hiển thị tiêu đề trên viền trên
5. In các phần tử của mảng vào bên trong hộp
6. Cập nhật màn hình và giải phóng cửa sổ

### 3.2. Hàm `sort_worker()`

```c
void *sort_worker(void *param)
```

**Chức năng:** Hàm được thực thi bởi các luồng sắp xếp

**Tham số:**
- `param`: Con trỏ void trỏ đến struct `parameters`

**Cách hoạt động:**
1. Chuyển đổi tham số từ `void*` sang `parameters*`
2. Hiển thị trạng thái "Sorting..." trên màn hình
3. Thực hiện thuật toán **Bubble Sort** trên đoạn `[start_index, end_index]` của mảng `original`
4. Vòng lặp ngoài: `i` chạy từ `start_index` đến `end_index - 1`
5. Vòng lặp trong: So sánh và hoán đổi các phần tử liền kề nếu chúng không đúng thứ tự
6. Sau khi sắp xếp xong, hiển thị mảng con đã sắp xếp bằng `draw_pretty_box()`
7. Kết thúc luồng bằng `pthread_exit(0)`

**Lưu ý:** Mỗi luồng chỉ làm việc trên một nửa của mảng `original`, không ảnh hưởng đến nửa còn lại

### 3.3. Hàm `merge_worker()`

```c
void *merge_worker(void *param)
```

**Chức năng:** Hàm được thực thi bởi luồng trộn (merging thread)

**Tham số:**
- `param`: Không sử dụng trong hàm này

**Cách hoạt động:**
1. Hiển thị trạng thái "Merging result..."
2. Tính điểm giữa mảng: `mid = total_size / 2`
3. Khởi tạo 3 chỉ số:
   - `i = 0`: Vị trí hiện tại ở nửa trái của `original`
   - `j = mid`: Vị trí hiện tại ở nửa phải của `original`
   - `k = 0`: Vị trí hiện tại trong mảng `merged`
4. Thực hiện thuật toán **Merge** (trộn hai mảng đã sắp xếp):
   - So sánh `original[i]` và `original[j]`
   - Chọn phần tử nhỏ hơn cho vào `merged[k]`
   - Tăng chỉ số tương ứng
5. Xử lý các phần tử còn lại (nếu có)
6. Hiển thị kết quả cuối cùng bằng `draw_pretty_box()`
7. Kết thúc luồng

---

## 4. Phân tích hàm main

Hàm `main()` là điểm khởi đầu của chương trình, thực hiện các bước sau:

### 4.1. Giai đoạn nhập dữ liệu (trước ncurses)

```c
printf("Nhap so luong phan tu cua mang: ");
scanf("%d", &total_size);
```
- Nhập số lượng phần tử từ người dùng
- Kiểm tra tính hợp lệ (`total_size > 0`)

```c
original = (int*)malloc(total_size * sizeof(int));
merged = (int*)malloc(total_size * sizeof(int));
```
- Cấp phát động bộ nhớ cho 2 mảng toàn cục

```c
printf("Nhap %d phan tu: ", total_size);
for (int i = 0; i < total_size; i++) {
    scanf("%d", &original[i]);
}
```
- Nhập các phần tử của mảng

### 4.2. Khởi tạo giao diện ncurses

```c
initscr();              // Khởi tạo ncurses
start_color();          // Bật chế độ màu
init_pair(1, COLOR_CYAN, COLOR_BLACK);      // Màu cho mảng gốc
init_pair(2, COLOR_YELLOW, COLOR_BLACK);    // Màu cho mảng con
init_pair(3, COLOR_GREEN, COLOR_BLACK);     // Màu cho kết quả cuối
curs_set(0);            // Ẩn con trỏ
noecho();               // Không hiển thị ký tự nhập
```

### 4.3. Hiển thị mảng gốc

```c
mvprintw(1, 20, "PROJECT 2: MULTITHREADED SORTING");
draw_pretty_box(3, 20, "ORIGINAL LIST", original, total_size, 1);
```
- Hiển thị tiêu đề và mảng ban đầu

### 4.4. Tạo và quản lý luồng

```c
int mid = total_size / 2;
pthread_t th1, th2, th3;

// Tham số cho 2 luồng sắp xếp
parameters p1 = {0, mid - 1, 10, 5, "Sublist 0", 2};           // Nửa trái
parameters p2 = {mid, total_size - 1, 10, 45, "Sublist 1", 2}; // Nửa phải

// Tạo 2 luồng sắp xếp
pthread_create(&th1, NULL, sort_worker, &p1);
pthread_create(&th2, NULL, sort_worker, &p2);

// Đợi 2 luồng sắp xếp hoàn thành
pthread_join(th1, NULL);
pthread_join(th2, NULL);

// Tạo luồng trộn
pthread_create(&th3, NULL, merge_worker, NULL);
pthread_join(th3, NULL);
```

**Giải thích:**
- Tính điểm giữa để chia mảng thành 2 phần
- Tạo 2 luồng sắp xếp song song, mỗi luồng xử lý một nửa mảng
- Sử dụng `pthread_join()` để đồng bộ: đảm bảo cả 2 luồng sắp xếp hoàn thành trước khi bắt đầu trộn
- Tạo luồng trộn và đợi nó hoàn thành

### 4.5. Kết thúc chương trình

```c
mvprintw(22, 20, "NHAN PHIM ENTER DE THOAT...");
refresh();
while((ch = getch()) != 10);    // Đợi nhấn Enter

endwin();                        // Kết thúc ncurses
free(original);                  // Giải phóng bộ nhớ
free(merged);
```

---

## 5. Cài đặt chương trình

### 5.1. Biên dịch

```bash
gcc -o multi_sort multi_sort.c -lpthread -lncurses
```

**Giải thích:**
- `-o multi_sort`: Đặt tên file thực thi là `multi_sort`
- `-lpthread`: Liên kết thư viện pthread
- `-lncurses`: Liên kết thư viện ncurses

### 5.2. Chạy chương trình

```bash
./multi_sort
```

### 5.3. Nhập dữ liệu

```
Nhap so luong phan tu cua mang: [nhập số lượng]
Nhap [số lượng] phan tu (cach nhau bang khoang trang): [nhập các số]
```

---

## 6. Kết quả thực thi với test case

### Test case 1: Mảng nhỏ

**Input:**
```
Số lượng phần tử: 8
Các phần tử: 64 34 25 12 22 11 90 88
```

**Screenshot thực thi:**

[Chèn ảnh chụp màn hình khi nhập dữ liệu]

![Input Test Case 1](images/test1_input.png)

[Chèn ảnh chụp giao diện ncurses hiển thị quá trình sắp xếp]

![Sorting Process Test Case 1](images/test1_sorting.png)

[Chèn ảnh chụp kết quả cuối cùng]

![Final Result Test Case 1](images/test1_result.png)

**Expected Output:**
```
Mảng đã sắp xếp: 11 12 22 25 34 64 88 90
```

---

### Test case 2: Mảng lớn hơn

**Input:**
```
Số lượng phần tử: 10
Các phần tử: 100 45 78 12 34 89 23 56 67 91
```

**Screenshot thực thi:**

[Chèn ảnh chụp màn hình khi nhập dữ liệu]

![Input Test Case 2](images/test2_input.png)

[Chèn ảnh chụp giao diện ncurses hiển thị quá trình sắp xếp]

![Sorting Process Test Case 2](images/test2_sorting.png)

[Chèn ảnh chụp kết quả cuối cùng]

![Final Result Test Case 2](images/test2_result.png)

**Expected Output:**
```
Mảng đã sắp xếp: 12 23 34 45 56 67 78 89 91 100
```

---

### Test case 3: Mảng có các phần tử âm

**Input:**
```
Số lượng phần tử: 6
Các phần tử: -5 10 -3 8 -1 6
```

**Screenshot thực thi:**

[Chèn ảnh chụp màn hình khi nhập dữ liệu]

![Input Test Case 3](images/test3_input.png)

[Chèn ảnh chụp giao diện ncurses hiển thị quá trình sắp xếp]

![Sorting Process Test Case 3](images/test3_sorting.png)

[Chèn ảnh chụp kết quả cuối cùng]

![Final Result Test Case 3](images/test3_result.png)

**Expected Output:**
```
Mảng đã sắp xếp: -5 -3 -1 6 8 10
```

---

## Kết luận

Chương trình đã hoàn thành đầy đủ các yêu cầu của Project 2:
- ✅ Chia mảng thành 2 phần bằng nhau
- ✅ Sử dụng 2 luồng để sắp xếp song song 2 mảng con
- ✅ Sử dụng luồng thứ 3 để trộn kết quả
- ✅ Sử dụng mảng toàn cục để chia sẻ dữ liệu
- ✅ Truyền tham số (starting index) cho các luồng
- ✅ Hiển thị kết quả trực quan bằng giao diện ncurses

Chương trình minh họa tốt các khái niệm về lập trình đa luồng, đồng bộ hóa, và cách các luồng chia sẻ dữ liệu thông qua biến toàn cục.