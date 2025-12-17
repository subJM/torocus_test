package com.torocus23.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.widget.TextView;

import com.torocus23.R;


/**
 * 加载框
 */


public class LoadingView extends Dialog {

    public TextView messageTv;

    public LoadingView(Context context) {
        this(context, R.style.MyDialogStyle);
    }
    public LoadingView(Context context, int theme) {
        super(context, theme);
        setContentView(R.layout.loading);
        messageTv = findViewById(R.id.tv_message);
        setCanceledOnTouchOutside(true);
        getWindow().getAttributes().gravity = Gravity.CENTER;
        getWindow().getAttributes().dimAmount = 0f;
    }

    public void setMessage(String msg){
        messageTv.setText(msg);
    }

    @Override
    public void dismiss() {
        super.dismiss();
    }

}