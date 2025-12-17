package com.torocus23.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.im.GlobalVariable;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.ShareUtils;


/**
 * 公用对话框
 */
public class GameDialog {
    private Context context;
    private Dialog dialog;
    private Display display;
    private String title,deposit,friendId,gameLogId;

    public GameDialog(Context context) {
        this.context = context;
        WindowManager windowManager = (WindowManager) context
                .getSystemService(Context.WINDOW_SERVICE);
        display = windowManager.getDefaultDisplay();
    }

    public GameDialog builder() {
        // 获取Dialog布局
        View view = LayoutInflater.from(context).inflate(
                R.layout.dialog_game, null);

        // 设置Dialog最小宽度为屏幕宽度
        view.setMinimumWidth(display.getWidth());
        TextView tvTitle = view.findViewById(R.id.title_name);
        ImageView myHead = view.findViewById(R.id.my_head);
        ImageView friendHead = view.findViewById(R.id.friend_head);
        TextView tvFriendNickname = view.findViewById(R.id.friend_nickname);
        TextView tvDeposit = view.findViewById(R.id.deposit);
        TextView tvRefuse = view.findViewById(R.id.refuse);
        TextView tvAccept = view.findViewById(R.id.accept);

        if("xxl".equals(title)){
            tvTitle.setText(context.getResources().getString(R.string.game_xxl));
        }else{
            tvTitle.setText(context.getResources().getString(R.string.game_tetris));
        }

        GlideUtils.groupHead(context, ShareUtils.getString(context,"headimgurl",""),myHead);
        String user[] = GlobalVariable.getFriendInfo(friendId);
        if(user != null && user.length >0){
            tvFriendNickname.setText(user[1]);
            GlideUtils.groupHead(context, user[0],friendHead);
        }
        tvDeposit.setText(deposit+context.getResources().getString(R.string.integral));
        tvRefuse.setVisibility(View.VISIBLE);
        tvRefuse.setVisibility(View.VISIBLE);

        tvRefuse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(FastClickUtils.isFastClick())
                    return;
                mOntemClickListener.onRefuseClick();
                dialog.dismiss();
            }
        });
        tvAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(FastClickUtils.isFastClick())
                    return;
                mOntemClickListener.onAcceptClick();
                dialog.dismiss();
            }
        });
        // 定义Dialog布局和参数
        dialog = new Dialog(context, R.style.ActionSheetDialogStyle);
        dialog.setContentView(view);
        Window dialogWindow = dialog.getWindow();
        dialogWindow.setGravity(Gravity.CENTER);
        WindowManager.LayoutParams lp = dialogWindow.getAttributes();
        lp.x = 0;
        lp.y = 0;
        dialogWindow.setAttributes(lp);

        return this;
    }
    public GameDialog setTitle(String title) {
        this.title = title;
        return this;
    }

    /**
     * 本场押金
     * @param deposit
     * @return
     */
    public GameDialog setDeposit(String deposit) {
        this.deposit = deposit;
        return this;
    }

    /**
     * 好友Id
     * @param friendId
     * @return
     */
    public GameDialog setFriendId(String friendId) {
        this.friendId = friendId;
        return this;
    }

    /**
     * 游戏记录id
     * @param gameLogId
     * @return
     */
    public GameDialog setGameLogId(String gameLogId) {
        this.gameLogId = gameLogId;
        return this;
    }



    /**
     * 是击返回按钮是否取消
     * @param cancel
     * @return
     */
    public GameDialog setCancelable(boolean cancel) {
        dialog.setCancelable(cancel);
        return this;
    }
    /**
     * 点击区域外是否可取消
     * @param cancel
     * @return
     */
    public GameDialog setCanceledOnTouchOutside(boolean cancel) {
        dialog.setCanceledOnTouchOutside(cancel);
        return this;
    }
    public void show() {
        dialog.show();
    }

    private OntemClickListener mOntemClickListener;
    public interface OntemClickListener {
        void onAcceptClick();
        void onRefuseClick();
    }

    public void setOnItemClickListener(OntemClickListener ontemClickListener) {
        mOntemClickListener = ontemClickListener;
    }
}
