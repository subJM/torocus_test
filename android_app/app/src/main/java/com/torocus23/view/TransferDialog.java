package com.torocus23.view;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.torocus23.R;

public class TransferDialog extends Dialog{
    private Context context;
    private Dialog dialog;

    public TransferDialog(Context context) {
        super(context);
    }

    public TransferDialog(Context context, int themeResId) {
        super(context, themeResId);
    }

    protected TransferDialog(Context context, boolean cancelable, OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }


    public static class Builder {
        public Context mContext;

        public Builder(Context mContext) {
            this.mContext = mContext;
        }

        public TransferDialog create() {
            TransferDialog dialog = new TransferDialog(mContext, R.style.ChronomancerDialogStyle);
            // 获取Dialog布局
            View view = LayoutInflater.from(mContext).inflate(
                    R.layout.dialog_transfer, null);

            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);//加上这一句，取消原来的标题栏，没加这句之前，发现在三星的手机上会有一条蓝色的线
            dialog.setContentView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            dialog.setCanceledOnTouchOutside(true);//点击空白处消失
            View tvTransfer1 = view.findViewById(R.id.tv_transfer1);
            View tvTransfer2 = view.findViewById(R.id.tv_transfer2);
            View tvTransfer3 = view.findViewById(R.id.tv_transfer3);
            View tvTransfer4 = view.findViewById(R.id.tv_transfer4);
            tvTransfer1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mOntemClickListener.onClick(1);
                    dialog.dismiss();
                }
            });
            tvTransfer2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mOntemClickListener.onClick(2);
                    dialog.dismiss();
                }
            });
            tvTransfer3.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mOntemClickListener.onClick(4);
                    dialog.dismiss();
                }
            });
            tvTransfer4.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mOntemClickListener.onClick(6);
                    dialog.dismiss();
                }
            });
            return dialog;
        }
        private OntemClickListener mOntemClickListener;
        public interface OntemClickListener {
            void onClick(int type);
        }

        public void setOnItemClickListener(OntemClickListener ontemClickListener) {
            mOntemClickListener = ontemClickListener;
        }
    }


}
