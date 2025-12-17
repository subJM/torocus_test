package com.torocus23.view;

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
public class CommonDialog {
    private Context context;
    private Dialog dialog;
    private Display display;
    private String title,content;

    public CommonDialog(Context context) {
        this.context = context;
        WindowManager windowManager = (WindowManager) context
                .getSystemService(Context.WINDOW_SERVICE);
        display = windowManager.getDefaultDisplay();
    }

    public CommonDialog builder() {
        // 获取Dialog布局
        View view = LayoutInflater.from(context).inflate(
                R.layout.dialog_common, null);

        // 设置Dialog最小宽度为屏幕宽度
        view.setMinimumWidth(display.getWidth());
        TextView tvTitle = view.findViewById(R.id.title);
        TextView tvContent = view.findViewById(R.id.content);
        TextView tvCancel = view.findViewById(R.id.cancel);
        TextView tvSure = view.findViewById(R.id.sure);
        tvContent.setText(title);
        tvContent.setText(content);
        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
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
        Window dialogWindow = dialog.getWindow();
        dialogWindow.setGravity(Gravity.CENTER);
        WindowManager.LayoutParams lp = dialogWindow.getAttributes();
        lp.x = 0;
        lp.y = 0;
        dialogWindow.setAttributes(lp);

        return this;
    }
    public CommonDialog setTitle(String title) {
        this.title = title;
        return this;
    }
    public CommonDialog setContent(String content) {
        this.content = content;
        return this;
    }

    /**
     * 是击返回按钮是否取消
     * @param cancel
     * @return
     */
    public CommonDialog setCancelable(boolean cancel) {
        dialog.setCancelable(cancel);
        return this;
    }
    /**
     * 点击区域外是否可取消
     * @param cancel
     * @return
     */
    public CommonDialog setCanceledOnTouchOutside(boolean cancel) {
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
