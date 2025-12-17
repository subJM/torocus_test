package com.torocus23.view;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.util.FastClickUtils;


public class UpdateDialog extends Dialog {
    public UpdateDialog(Context context) {
        super(context);
    }

    public UpdateDialog(Context context, int themeResId) {
        super(context, themeResId);
    }

    protected UpdateDialog(Context context, boolean cancelable, OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }

    public static class Builder {
        private Context context;
        private String title;
        private String content;
        private String sure;
        private String cancel;
        public Builder(Context context) {
            this.context = context;
        }
        public Builder add(String title,String content,String sureStr,String cancelStr) {
            this.title = title;
            this.content = content;
            this.sure = sureStr;
            this.cancel = cancelStr;
            return this;
        }
        public UpdateDialog create() {
            final UpdateDialog dialog = new UpdateDialog(context);
            View view = LayoutInflater.from(context).inflate(R.layout.dialog_update, null);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);//加上这一句，取消原来的标题栏，没加这句之前，发现在三星的手机上会有一条蓝色的线
            dialog.setContentView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            dialog.setCanceledOnTouchOutside(false);//点击空白处不消失
            dialog.setCancelable(false);
            TextView tvCance = view.findViewById(R.id.dialog_cancel);
            TextView tvTtile = view.findViewById(R.id.dialog_title);
            TextView tvContent = view.findViewById(R.id.dialog_content);
            TextView tvSure = view.findViewById(R.id.dialog_sure);
            tvTtile.setText(title);
            tvContent.setText(content);
            tvSure.setText(sure);
            tvCance.setText(cancel);

            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            tvSure.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(FastClickUtils.isFastClick()){
                        return;
                    }
                    mOnItemClickListener.onClick();
                    dialog.dismiss();
                }
            });
            tvCance.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mOnItemClickListener.onCancel();
                    dialog.dismiss();
                }
            });


            return dialog;
        }
        public interface OnItemClickListener {
            void onClick();
            void onCancel();
        }

        private OnItemClickListener mOnItemClickListener;//声明自定义的接口

        //定义方法并传给外面的使用者
        public void setOnItemClickListener(OnItemClickListener listener) {
            this.mOnItemClickListener = listener;
        }
    }
}