package dsa.editor.history;
import dsa.editor.ds.CharNode;
/**
 * QUY TAC VANG CUA EDITACTION:
 *
 * 1. Moi EditAction dai dien cho mot thao tac chinh sua van ban.
 * 2. Luu loai thao tac thong qua ActionType.
 * 3. Luu thong tin node neo va cac node bi tac dong.
 * 4. Luu vi tri con tro truoc va sau thao tac.
 * 5. Cac thuoc tinh su dung public final,
 *    khong thay doi sau khi doi tuong duoc khoi tao.
 * 6. describe() tra ve mo ta ngan gon cua thao tac.
 */
public class EditAction {
    // Loai thao tac: chen, xoa trai, xoa phai hoac xoa toan bo.
    public final ActionType type;
    // Xac dinh thao tac co phai la thao tac chen hay khong.
    public final boolean isInsertion;
    // Hai node nam truoc va sau vi tri thao tac.
    public final CharNode leftAnchor;
    public final CharNode rightAnchor;
     // Node dau tien va node cuoi cung trong nhom node bi tac dong.
    public final CharNode firstNode;
    public final CharNode lastNode;
     // So luong ky tu bi tac dong.
    public final int count;
    // Luu node va chi so con tro truoc khi thao tac xay ra.
    public final CharNode cursorBeforeNode;
    public final int cursorIndexBefore;
     // Luu node va chi so con tro sau khi thao tac hoan tat.
    public final CharNode cursorAfterNode;
    public final int cursorIndexAfter;

    // ham khoi tao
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

    // tra ve mo ta
    public String describe(){
        switch(type){
            case INSERT_CHAR:
                return "Chen 1 ky tu";
            case INSERT_TEXT:
                return "Chen " + count + " ky tu";
            case DELETE_LEFT:
                return "Xoa " + count + " ky tu ben trai";
            case DELETE_RIGHT:
                return "Xoa " + count + "ky tu ben phai";
            case CLEAR_ALL:
                return "Xoa toan bo van ban";
            default:
                return "Thao tac khong xac dinh";
        }
    }

}
