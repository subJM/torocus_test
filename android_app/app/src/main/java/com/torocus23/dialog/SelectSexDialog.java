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


public class SelectSexDialog {
    TextView tvMale;
    TextView tvFemale;
    TextView cancel;
    private Context context;
    private Dialog dialog;
    private Display display;


    public SelectSexDialog(Context context) {
        this.context = context;
        WindowManager windowManager = (WindowManager) context
                .getSystemService(Context.WINDOW_SERVICE);
        display = windowManager.getDefaultDisplay();
    }

    public SelectSexDialog builder() {
        // 获取Dialog布局
        View view = LayoutInflater.from(context).inflate(
                R.layout.dialog_select_sex, null);

        // 设置Dialog最小宽度为屏幕宽度
        view.setMinimumWidth(display.getWidth());
        tvMale = view.findViewById(R.id.male);
        tvFemale = view.findViewById(R.id.female);
        cancel = view.findViewById(R.id.cancel);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        tvMale.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mOntemClickListener.onSelect(context.getResources().getString(R.string.male),1);
                dialog.dismiss();
            }
        });
        tvFemale.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mOntemClickListener.onSelect(context.getResources().getString(R.string.female),0);
                dialog.dismiss();
            }
        });


        // 定义Dialog布局和参数
        dialog = new Dialog(context, R.style.ActionSheetDialogStyle);
        dialog.setContentView(view);
        Window dialogWindow = dialog.getWindow();
        dialogWindow.setGravity(Gravity.LEFT | Gravity.BOTTOM);
        WindowManager.LayoutParams lp = dialogWindow.getAttributes();
        lp.x = 0;
        lp.y = 0;
        dialogWindow.setAttributes(lp);

        return this;
    }

    public void show() {
        dialog.show();
    }

    private OntemClickListener mOntemClickListener;
    public interface OntemClickListener {
        void onSelect(String str,int sex);
    }

    public void setOnItemClickListener(OntemClickListener ontemClickListener) {
        mOntemClickListener = ontemClickListener;
    }

}
