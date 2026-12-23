package dsa.editor.history;
/**
 * QUY TAC VANG CUA ACTIONSTACK:
 *
 * 1. Su dung mang dong, ban dau co 8 phan tu.
 * 2. Khi mang day, goi grow() de tang kich thuoc gap doi.
 * 3. Stack hoat dong theo nguyen tac LIFO.
 * 4. push() them phan tu vao dinh Stack.
 * 5. pop() lay va xoa phan tu tren dinh Stack.
 * 6. peek() chi xem phan tu tren dinh, khong xoa.
 * 7. Khi pop() hoac clear(), phai gan null cho o da giai phong.
 * 8. Xu ly truong hop Stack rong an toan.
 *
 * DO PHUC TAP:
 * - push(): O(1) trung binh (amortized).
 * - pop(), peek(): O(1).
 * - clear(), grow(): O(n).
 */
public class ActionStack {
    private EditAction[] data;
    private int top;
    private static final int INITIAL_CAPACITY =8;
    public ActionStack(){
        data = new EditAction[INITIAL_CAPACITY];
        top = 0;
    }

    // Tra ve so luong phan tu hien co trong Stack.
    public int size(){
        return top; 
    }


    public int capacity(){
        return data.length;
    }

    // Tang kich thuoc mang gap doi khi mang day.
    private void grow(){
        EditAction [] newData = new EditAction[data.length*2];
        for(int i =0; i<top; i++){
            newData[i] = data[i]; 
        }
        data = newData;
    }

    public boolean isEmpty(){
        return top == 0;
    }

    // Them mot thao tac moi vao dinh Stack.
    public void push(EditAction action){
        if(top == data.length){
            grow();
        }
        data[top] = action;
        top+=1;
    }

     // Lay va xoa thao tac tren dinh Stack.
    public EditAction pop(){
        if(top ==0){
            return null;
        }
        top = top -1;
        EditAction action = data[top];
        data[top] = null;
        return action;
    }

     // Xem thao tac tren dinh Stack ma khong xoa no.
    public EditAction peek(){
        if(top==0){
            return null;
        }
        return data[top-1];
    }

    // Xoa toan bo phan tu trong Stack.
    public void clear(){
        for(int i=0; i<top;i++){
            data[i] = null;
        }
        top =0;
    }

    // Tao chuoi mo ta de kiem tra cac phan tu trong Stack.
    public String toDebugString(int maxItems){
        if (maxItems<0){
            maxItems =0;
        }
        String result = "[";
        int count = top;
        if(count > maxItems){
            count = maxItems;
        }
        for( int i=0 ; i<count; i++){
            if (i>0){
                result += ", ";
            }
            result+= data[top - 1 - i].describe();
        }
        result+= "]";
        return result;
    }
}
