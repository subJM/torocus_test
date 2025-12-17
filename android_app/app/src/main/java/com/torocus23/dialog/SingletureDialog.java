package com.torocus23.dialog;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import com.torocus23.R;


public class SingletureDialog {
    TextView tvSure;
    EditText etContent;
    TextView tvcancel;
    private Context context;
    private Dialog dialog;
    private Display display;


    public SingletureDialog(Context context) {
        this.context = context;
        WindowManager windowManager = (WindowManager) context
                .getSystemService(Context.WINDOW_SERVICE);
        display = windowManager.getDefaultDisplay();
    }

    public SingletureDialog builder() {
        // 获取Dialog布局
        View view = LayoutInflater.from(context).inflate(
                R.layout.dialog_singleture, null);

        // 设置Dialog最小宽度为屏幕宽度
        view.setMinimumWidth(display.getWidth());
        tvSure = view.findViewById(R.id.sure);
        etContent = view.findViewById(R.id.et_content);
        tvcancel = view.findViewById(R.id.cancel);
        tvcancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        tvSure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(TextUtils.isEmpty(etContent.getText().toString().trim())){
                    return;
                }
                mOntemClickListener.onSelect(etContent.getText().toString().trim());
                dialog.dismiss();
            }
        });
        tvcancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
        void onSelect(String str);
    }

    public void setOnItemClickListener(OntemClickListener ontemClickListener) {
        mOntemClickListener = ontemClickListener;
    }

}
