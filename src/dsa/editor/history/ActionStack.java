package dsa.editor.history;

public class ActionStack {
    private EditAction[] data;
    private int top;
    private static final int INITIAL_CAPACITY =8;
    public ActionStack(){
        data = new EditAction[INITIAL_CAPACITY];
        top = 0;
    }


    public int size(){
        return top; 
    }


    public int capacity(){
        return data.length;
    }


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


    public void push(EditAction action){
        if(top == data.length){
            grow();
        }
        data[top] = action;
        top+=1;
    }


    public EditAction pop(){
        if(top ==0){
            return null;
        }
        top = top -1;
        EditAction action = data[top];
        data[top] = null;
        return action;
    }


    public EditAction peek(){
        if(top==0){
            return null;
        }
        return data[top-1];
    }


    public void clear(){
        for(int i=0; i<top;i++){
            data[i] = null;
        }
        top =0;
    }

    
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
            result+= data[i].describe();
        }
        result+= "]";
        return result;

    }
}
