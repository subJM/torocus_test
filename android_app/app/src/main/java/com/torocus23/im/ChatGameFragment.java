package com.torocus23.im;

import android.view.View;

import com.google.gson.Gson;
import com.torocus23.R;
import com.torocus23.base.BaseFragment;
import com.torocus23.im.model.MsgGameBean;
import com.torocus23.im.model.SendMessage;
import com.torocus23.model.BaseInfo;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import org.greenrobot.eventbus.EventBus;
import com.torocus23.databinding.FragmentChatGameBinding;
import android.view.LayoutInflater;
import android.view.ViewGroup;

/**
 * 红包
 */
public class ChatGameFragment extends BaseFragment {
    private FragmentChatGameBinding binding;
    private String chatType,chatId;

    public ChatGameFragment(String chatType, String chatId) {
        this.chatType = chatType;
        this.chatId = chatId;
    }

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, android.os.Bundle savedInstanceState) {
        binding = FragmentChatGameBinding.inflate(inflater, container, false);
        mContext = this;
        return binding.getRoot();
    }

    @Override
    public void initData() {
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.xxl.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            invateGame("xxl");
        });
        
        binding.elsfk.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            invateGame("elsfk");
        });
    }

    private void invateGame(String name){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().invateGame(name,chatId, ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<MsgGameBean>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<MsgGameBean> baseInfo) {
                        if(baseInfo.getData() != null){
                            SendMessage sendMessage = new SendMessage();
                            SendMessage.DataBean dataBean = new SendMessage.DataBean();
                            dataBean.setMsgType(Constants.CHAT_GAME);
                            dataBean.setMsg(new Gson().toJson(baseInfo.getData()));
                            dataBean.setInterval(baseInfo.getData().getInterval());
                            sendMessage.setData(dataBean);
                            EventBus.getDefault().post(sendMessage);
                        }
                        hideLoading();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(401 == code){
                            LogoutUtils.logout(getContext());
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }
}
