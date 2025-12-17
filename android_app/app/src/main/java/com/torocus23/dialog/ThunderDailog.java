package com.torocus23.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.torocus23.R;
import com.torocus23.adapter.ThunderAdapter;
import com.torocus23.view.GridSpacingItemDecoration;

import java.util.ArrayList;
import java.util.List;


/**
 * 雷值对话框
 */
public class ThunderDailog extends Dialog {
    public ThunderDailog(@NonNull Context context) {
        super(context, R.style.MyDialogStyle);
    }

    public ThunderDailog(@NonNull Context context, int themeResId) {
        super(context, themeResId);
    }

    protected ThunderDailog(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }
    public static class Builder {
        public Context mContext;
        public String value = "";

        public Builder(Context context, String value) {
            this.mContext = context;
            this.value = value;
        }

        public ThunderDailog create() {
            final ThunderDailog dialog = new ThunderDailog(mContext);
            View view = LayoutInflater.from(mContext).inflate(R.layout.dailog_thunder, null);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);//加上这一句，取消原来的标题栏，没加这句之前，发现在三星的手机上会有一条蓝色的线
            dialog.setContentView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            dialog.setCanceledOnTouchOutside(false);//点击空白处消失
            RecyclerView mRecyclerView = view.findViewById(R.id.rv);

            List<String> mList = new ArrayList<>();

            for(int i=1;i<10;i++){
               mList.add(i+"");
            }
            mList.add("error");
            mList.add("0");
            mList.add("right");
            mRecyclerView.setLayoutManager(new GridLayoutManager(mContext,3));
            mRecyclerView.addItemDecoration(new GridSpacingItemDecoration(3, 50, true));
            mRecyclerView.setHasFixedSize(true);
            ThunderAdapter adapter = new ThunderAdapter(mContext,mList,value);
            mRecyclerView.setAdapter(adapter);

            adapter.setOnClickListener(new ThunderAdapter.OnClickListener() {
                @Override
                public void sure(String s) {
                    onClickListener.setOnClick(s);
                    dialog.dismiss();
                }

            });

            return dialog;
        }
        public interface OnClickListeners {
            void setOnClick(String num);
        }

        private OnClickListeners onClickListener;//声明自定义的接口

        //定义方法并传给外面的使用者
        public void setOnClickListener(OnClickListeners listener) {
            this.onClickListener = listener;
        }

    }



}
