package dsa.editor.history;
import dsa.editor.ds.CharNode;
public class EditAction {
    public final ActionType type;
    public final boolean isInsertion;
    public final CharNode leftAnchor;
    public final CharNode rightAnchor;
    public final CharNode firstNode;
    public final CharNode lastNode;
    public final int count;
    public final CharNode cursorBeforeNode;
    public final int cursorIndexBefore;
    public final CharNode cursorAfterNode;
    public final int cursorIndexAfter;


    public EditAction(
        ActionType type,
        boolean isInsertion,
        CharNode leftAnchor,
        CharNode rightAnchor,
        CharNode firstNode,
        CharNode lastNode,
        int count,
        CharNode cursorBeforeNode,
        int cursorIndexBefore,
        CharNode cursorAfterNode,
        int cursorIndexAfter
    ){
        this.type = type;
        this.isInsertion = isInsertion;
        this.leftAnchor = leftAnchor;
        this.rightAnchor = rightAnchor;
        this.firstNode = firstNode;
        this.lastNode = lastNode;
        this.count = count;
        this.cursorBeforeNode = cursorBeforeNode;
        this.cursorIndexBefore = cursorIndexBefore;
        this.cursorAfterNode = cursorAfterNode;
        this.cursorIndexAfter = cursorIndexAfter;
    }

    
    public String describe(){
        switch(type){
            case INSERT_CHAR:
                return "Chen 1 ky tu";
            case INSERT_TEXT:
                return "Chen " + count + " ky tu";
            case DELETE_LEFT:
                return "Xoa " + count + " ky tu ben trai";
            case DELETE_RIGHT:
                return "Xoa" + count + "ky tu ben phai";
            case CLEAR_ALL:
                return "Xoa toan bo van ban";
            default:
                return "Thao tac khong xac dinh";
        }
    }

}
