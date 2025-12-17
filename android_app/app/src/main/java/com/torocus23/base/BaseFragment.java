package com.torocus23.base;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.torocus23.dialog.LoadingView;
import com.torocus23.util.LanguageUtil;
import com.torocus23.util.ShareUtils;
import com.torocus23.util.ToastUtils;


/**
 * BaseFragment基类
 */
public abstract  class BaseFragment extends Fragment {
    private View view;
    private LoadingView loadingView;
    public BaseFragment mContext;
    /**
     * attach对应语言环境下的context
     */
    @Override
    public void onAttach(@NonNull Context context) {
        String language = ShareUtils.getString(context,"language","en_US");
        super.onAttach(LanguageUtil.attachBaseContext(context, language));
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (view == null) {
            // 需要inflate一个布局文件 填充Fragment
            // ViewBinding을 사용하는 경우 bindLayout()이 0을 반환하고 각 Fragment에서 직접 처리
            int layoutId = bindLayout();
            if (layoutId != 0) {
                view = inflater.inflate(layoutId, container, false);
            }
            mContext = this;
        }
        return view;
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // ViewBinding 사용 여부와 관계없이 모든 Fragment에서 initData() 호출
        initData();
    }
    
    public abstract int bindLayout();
    public abstract void initData();

    /**
     * 初始化进度条
     * @param msg      进度条提示信息
     */
    public void showLoading(String msg) {
        loadingView = new LoadingView(getContext());
        loadingView.setMessage(msg);
        loadingView.show();
    }

    /**
     * 关闭进度条
     */
    public void hideLoading() {
        if(loadingView !=null && loadingView.isShowing()){
            loadingView.dismiss();
        }
    }

    /**
     * toast弹框显示时间短一点
     * @param msg
     */
    public void showShortToast(String msg){
        ToastUtils.showShortToast(getContext(),msg);
    }

    /**
     * toast弹框显示时间长一点
     * @param msg
     */
    public void showLongToast(String msg){
        ToastUtils.showLongToast(getContext(),msg);
    }




    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }


    @Override
    public void onStop() {
        super.onStop();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if(loadingView !=null && loadingView.isShowing()){
            loadingView.dismiss();
        }
    }


}
