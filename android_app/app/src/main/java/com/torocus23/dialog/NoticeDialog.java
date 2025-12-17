package com.torocus23.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import com.torocus23.R;


/**
 * 公用对话框
 */
public class NoticeDialog {
    private Context context;
    private Dialog dialog;
    private Display display;
    private String title,content;

    public NoticeDialog(Context context) {
        this.context = context;
        WindowManager windowManager = (WindowManager) context
                .getSystemService(Context.WINDOW_SERVICE);
        display = windowManager.getDefaultDisplay();
    }

    public NoticeDialog builder() {
        // 获取Dialog布局
        View view = LayoutInflater.from(context).inflate(
                R.layout.dialog_notice, null);

        // 设置Dialog最小宽度为屏幕宽度
        view.setMinimumWidth(display.getWidth());
        TextView tvContent = view.findViewById(R.id.content);
        TextView tvSure = view.findViewById(R.id.sure);
        tvContent.setText(content);
        tvSure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mOntemClickListener.onClick();
                dialog.dismiss();
            }
        });
        // 定义Dialog布局和参数
        dialog = new Dialog(context, R.style.ActionSheetDialogStyle);
        dialog.setContentView(view);
        dialog.setCancelable(false);
        Window dialogWindow = dialog.getWindow();
        dialogWindow.setGravity(Gravity.CENTER);
        WindowManager.LayoutParams lp = dialogWindow.getAttributes();
        lp.x = 0;
        lp.y = 0;
        dialogWindow.setAttributes(lp);

        return this;
    }
    public NoticeDialog setTitle(String title) {
        this.title = title;
        return this;
    }
    public NoticeDialog setContent(String content) {
        this.content = content;
        return this;
    }

    /**
     * 是击返回按钮是否取消
     * @param cancel
     * @return
     */
    public NoticeDialog setCancelable(boolean cancel) {
        dialog.setCancelable(cancel);
        return this;
    }
    /**
     * 点击区域外是否可取消
     * @param cancel
     * @return
     */
    public NoticeDialog setCanceledOnTouchOutside(boolean cancel) {
        dialog.setCanceledOnTouchOutside(cancel);
        return this;
    }
    public void show() {
        dialog.show();
    }

    private OntemClickListener mOntemClickListener;
    public interface OntemClickListener {
        void onClick();
    }

    public void setOnItemClickListener(OntemClickListener ontemClickListener) {
        mOntemClickListener = ontemClickListener;
    }
}
