package com.torocus23.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.os.CountDownTimer;
import android.widget.TextView;

import androidx.annotation.RequiresApi;

import com.torocus23.R;

/**
 * Created by lj on 2019/10/30.
 * Describe:验证码倒计时 重新验证
 * 用法：CountDownTimerUtils mCountDownTimerUtils = new CountDownTimerUtils(mTextView, 60000, 1000);
*          mCountDownTimerUtils.start()；
 **/

public class CountDownTimerUtils extends CountDownTimer {
    private TextView mTextView;
    private boolean isBackground;
    private Context mContext;


    /**
     * @param textView
     * @param millisInFuture
     * @param countDownInterval
     */
    public CountDownTimerUtils(Context context,TextView textView, long millisInFuture, long countDownInterval, boolean isBackground) {
        super(millisInFuture, countDownInterval);
        this.mTextView = textView;
        this.isBackground = isBackground;
        this.mContext = context;
    }

    @SuppressLint("NewApi")
    @Override
    public void onTick(long millisUntilFinished) {
        mTextView.setClickable(false); //设置不可点击
        mTextView.setText(millisUntilFinished / 1000 + "s"+ mContext.getResources().getString(R.string.recapture));  //设置倒计时时间
        /*if(isBackground){
            mTextView.setBackgroundResource(R.drawable.shape_login_btn_corner); //设置按钮为灰色，这时是不能点击的
        }else{
            mTextView.setBackgroundResource(R.drawable.shape_login_btn_corner);
        }*/


        /**
         * 超链接 URLSpan
         * 文字背景颜色 BackgroundColorSpan
         * 文字颜色 ForegroundColorSpan
         * 字体大小 AbsoluteSizeSpan
         * 粗体、斜体 StyleSpan
         * 删除线 StrikethroughSpan
         * 下划线 UnderlineSpan
         * 图片 ImageSpan
         * http://blog.csdn.net/ah200614435/article/details/7914459
         */
//        SpannableString spannableString = new SpannableString(mTextView.getText().toString());  //获取按钮上的文字
//        ForegroundColorSpan span = new ForegroundColorSpan(Color.RED);
        /**
         * public void setSpan(Object what, int start, int end, int flags) {
         * 主要是start跟end，start是起始位置,无论中英文，都算一个。
         * 从0开始计算起。end是结束位置，所以处理的文字，包含开始位置，但不包含结束位置。
         */
//        spannableString.setSpan(span, 0, 2, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);//将倒计时的时间设置为红色
//        mTextView.setText(spannableString);
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
    @Override
    public void onFinish() {
        mTextView.setText(mContext.getResources().getString(R.string.recapture_code));
        mTextView.setClickable(true);//重新获得点击
       /* if(isBackground){
            mTextView.setBackgroundResource(R.drawable.shape_login_btn_corner);//还原背景色
        }else{
            mTextView.setBackgroundResource(R.drawable.shape_login_btn_corner);
        }*/

    }

}
