#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <ncurses.h>

// 1. Dùng mảng global duy nhất (cấp phát động)
int *original;
int *merged;
int total_size;

// 2. Struct truyền tham số chứa starting index
typedef struct {
    int start_index; 
    int end_index;
    int y;
    int x;
    char *title;
    int color;
} parameters;

// Hàm vẽ hộp hiển thị
void draw_pretty_box(int y, int x, char *title, int *arr, int n, int color_pair) {
    attron(COLOR_PAIR(color_pair));
    // Tự động điều chỉnh độ rộng của hộp dựa trên số lượng phần tử (n * 4)
    WINDOW *win = newwin(5, (n * 4) + 10, y, x);
    box(win, 0, 0);
    mvwprintw(win, 0, 2, " %s ", title);
    
    wmove(win, 2, 2);
    for(int i = 0; i < n; i++) {
        wprintw(win, "%d ", arr[i]);
    }
    wrefresh(win);
    delwin(win);
    attroff(COLOR_PAIR(color_pair));
}

// Luồng sắp xếp (Chỉ thao tác từ start_index đến end_index trên mảng global)
void *sort_worker(void *param) {
    parameters *p = (parameters *)param;
    
    mvprintw(p->y - 1, p->x, "Status: Sorting...");
    refresh();
    sleep(2); 

    // Thuật toán Bubble Sort trên nửa mảng được chỉ định
    for (int i = p->start_index; i < p->end_index; i++) {
        for (int j = p->start_index; j < p->end_index - (i - p->start_index); j++) {
            if (original[j] > original[j+1]) {
                int temp = original[j];
                original[j] = original[j+1];
                original[j+1] = temp;
            }
        }
    }
    
    // In ra sublist bằng cách truyền địa chỉ bắt đầu (start_index)
    int n_sub = p->end_index - p->start_index + 1;
    draw_pretty_box(p->y, p->x, p->title, &original[p->start_index], n_sub, 2);
    mvprintw(p->y - 1, p->x, "Status: Done!     ");
    refresh();
    pthread_exit(0);
}

// Luồng trộn
void *merge_worker(void *param) {
    mvprintw(14, 20, "Status: Merging result...");
    refresh();
    sleep(1);
    
    int mid = total_size / 2;
    int i = 0;       // Bắt đầu nửa trái
    int j = mid;     // Bắt đầu nửa phải
    int k = 0;       // Bắt đầu mảng merge
    
    // Trộn 2 nửa của mảng global vào mảng second global array
    while (i < mid && j < total_size) {
        if (original[i] < original[j]) {
            merged[k++] = original[i++];
        } else {
            merged[k++] = original[j++];
        }
    }
    while (i < mid) merged[k++] = original[i++];
    while (j < total_size) merged[k++] = original[j++];

    draw_pretty_box(16, 20, "FINAL SORTED LIST", merged, total_size, 3);
    mvprintw(14, 20, "Status: Complete!       ");
    refresh();
    pthread_exit(0);
}

int main() {
    // --- XỬ LÝ NHẬP MẢNG DYNAMIC (Chạy trước khi bật giao diện ncurses) ---
    printf("Nhap so luong phan tu cua mang: ");
    scanf("%d", &total_size);
    
    if (total_size <= 0) {
        printf("Kich thuoc mang phai lon hon 0!\n");
        return 1;
    }

    // Cấp phát động 2 mảng global bằng nhau
    original = (int*)malloc(total_size * sizeof(int));
    merged = (int*)malloc(total_size * sizeof(int));

    printf("Nhap %d phan tu (cach nhau bang khoang trang): ", total_size);
    for (int i = 0; i < total_size; i++) {
        scanf("%d", &original[i]);
    }

    // --- BẮT ĐẦU GIAO DIỆN NCURSES ---
    initscr();
    start_color();
    init_pair(1, COLOR_CYAN, COLOR_BLACK);
    init_pair(2, COLOR_YELLOW, COLOR_BLACK);
    init_pair(3, COLOR_GREEN, COLOR_BLACK);
    curs_set(0);
    noecho(); 

    mvprintw(1, 20, "PROJECT 2: MULTITHREADED SORTING");
    draw_pretty_box(3, 20, "ORIGINAL LIST", original, total_size, 1);

    // Vẽ mũi tên chỉ luồng
    mvprintw(8, 25, "/"); mvprintw(9, 23, "/");
    mvprintw(8, 45, "\\"); mvprintw(9, 47, "\\");

    // --- CẤU HÌNH THAM SỐ THEO CHUẨN ĐỀ BÀI ---
    int mid = total_size / 2;
    pthread_t th1, th2, th3;
    
    // Thread 1: Chứa starting index là 0, sắp xếp đến mid-1
    parameters p1 = {0, mid - 1, 10, 5, "Sublist 0", 2};
    
    // Thread 2: Chứa starting index là mid, sắp xếp đến phần tử cuối
    parameters p2 = {mid, total_size - 1, 10, 45, "Sublist 1", 2};

    // Tạo các luồng sắp xếp trên các phần cụ thể của mảng global
    pthread_create(&th1, NULL, sort_worker, &p1);
    pthread_create(&th2, NULL, sort_worker, &p2);

    pthread_join(th1, NULL);
    pthread_join(th2, NULL);

    pthread_create(&th3, NULL, merge_worker, NULL);
    pthread_join(th3, NULL);

    mvprintw(22, 20, "NHAN PHIM ENTER DE THOAT...");
    refresh();

    int ch;
    while((ch = getch()) != 10); 

    endwin();
    
    // Thu hồi bộ nhớ
    free(original);
    free(merged);
    
    return 0;
}