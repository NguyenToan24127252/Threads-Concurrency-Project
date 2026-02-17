#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <stdbool.h>
int sudoku[9][9] = {
    {6, 6, 4, 5, 3, 9, 1, 8, 10}, 
    {5, 1, 9, 7, 2, 8, 6, 3, 4},
    {8, 3, 7, 6, 1, 4, 2, 9, 5},
    {1, 4, 3, 8, 6, 5, 7, 2, 9},
    {9, 5, 8, 2, 4, 7, 3, 6, 1},
    {7, 6, 2, 3, 9, 1, 4, 5, 8},
    {3, 7, 1, 9, 5, 6, 8, 4, 2},
    {4, 9, 6, 1, 8, 2, 5, 7, 3},
    {2, 8, 5, 4, 7, 3, 9, 1, 6}
};

int results[11] = {0};

typedef struct {
    int row;
    int col;
    int index;
} parameters;

void *CheckColumm(void *param){
    parameters *data=(parameters *) param;
    printf("[DEBUG] Thread %d: Bat dau kiem tra cac cot\n", data->index);
    
    for (int c = 0; c < 9; c++){
        int check[10] = {0};
        printf("[DEBUG] Thread %d: Kiem tra cot %d: ", data->index, c);
        
        for(int h = 0; h < 9; h++){
            int num = sudoku[h][c];
            printf("%d ", num);
            
            if(num < 1 || num > 9){
                printf("\n[ERROR] Thread %d: So %d tai hang %d, cot %d khong hop le\n", 
                       data->index, num, h, c);
                results[data->index] = 0;
                pthread_exit(0);
            }
            
            if(check[num] == 1){
                printf("\n[ERROR] Thread %d: So %d bi trung lap tai hang %d, cot %d\n", 
                       data->index, num, h, c);
                results[data->index] = 0;
                pthread_exit(0);
            }
            check[num] = 1;
        }
        printf("-> OK\n");
    }
    
    printf("[DEBUG] Thread %d: Tat ca cac cot hop le\n", data->index);
    results[data->index] = 1;
    pthread_exit(0);
}


void *CheckRow(void *param){
    parameters *data=(parameters *) param;
    printf("[DEBUG] Thread %d: Bat dau kiem tra cac hang\n", data->index);
    
    for (int h = 0; h < 9; h++){
        int check[10] = {0};
        printf("[DEBUG] Thread %d: Kiem tra hang %d: ", data->index, h);
        
        for(int c = 0; c < 9; c++){
            int num = sudoku[h][c];
            printf("%d ", num);
            
            if(num < 1 || num > 9){
                printf("\n[ERROR] Thread %d: So %d tai hang %d, cot %d khong hop le (ngoai [1-9])\n", 
                       data->index, num, h, c);
                results[data->index] = 0;
                pthread_exit(0);
            }
            
            if(check[num] == 1){
                printf("\n[ERROR] Thread %d: So %d bi trung lap tai hang %d, cot %d\n", 
                       data->index, num, h, c);
                results[data->index] = 0;
                pthread_exit(0);
            }
            check[num] = 1;
        }
        printf("-> OK\n");
    }
    
    printf("[DEBUG] Thread %d: Tat ca cac hang hop le\n", data->index);
    results[data->index] = 1;
    pthread_exit(0);
}

void *CheckSquare(void *param){
    parameters *data=(parameters *) param;
    int startRow = data->row;
    int startCol = data->col;
    
    printf("[DEBUG] Thread %d: Kiem tra o vuong 3x3 bat dau tu (%d,%d)\n", 
           data->index, startRow, startCol);
    printf("[DEBUG] Thread %d: Cac phan tu: ", data->index);
    
    int check[10] = {0};
    for (int i = startRow; i < startRow + 3; i++){
        for (int j = startCol; j < startCol + 3; j++){
            int num = sudoku[i][j];
            printf("%d ", num);
            
            if(num < 1 || num > 9){
                printf("\n[ERROR] Thread %d: So %d tai (%d,%d) khong hop le\n", 
                       data->index, num, i, j);
                results[data->index] = 0;
                pthread_exit(0);
            }
            
            if(check[num] == 1){
                printf("\n[ERROR] Thread %d: So %d bi trung lap tai vi tri (%d,%d)\n", 
                       data->index, num, i, j);
                results[data->index] = 0;
                pthread_exit(0);
            }
            check[num] = 1;
        }
    }
    
    printf("-> OK\n");
    results[data->index] = 1;
    pthread_exit(0);
}

int main(){
    pthread_t threads[11];
    parameters *params[11];

    params[0]=(parameters *) malloc(sizeof(parameters));
    params[0]->index = 0;
    pthread_create(&threads[0], NULL, CheckColumm, (void *) params[0]);

    params[1]=(parameters *) malloc(sizeof(parameters));
    params[1]->index = 1;
    pthread_create(&threads[1], NULL, CheckRow, (void *) params[1]);

    int count = 2;
    for (int h = 0; h < 9;h+=3){
        for (int c = 0; c < 9; c+=3){
            params[count]=(parameters *) malloc(sizeof(parameters));
            params[count]->row = h;
            params[count]->col = c;
            params[count]->index = count;
            pthread_create(&threads[count], NULL, CheckSquare, (void *) params[count]);
            count++;
        }
    }

    for (int i = 0; i < 11; i++){
        pthread_join(threads[i], NULL);
    }

    bool isValid = true;
    for (int i = 0; i < 11; i++){
        if (results[i] == 0){
            isValid = false;
            break;
        }
    }
    printf("Sudoku is %s\n", isValid ? "valid" : "invalid");

    for (int i = 0; i < 11; i++){
        free(params[i]);
    }
    return 0;
}