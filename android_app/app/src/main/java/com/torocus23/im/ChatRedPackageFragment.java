package com.torocus23.im;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseFragment;
import com.torocus23.im.activitys.RedEnvelopesActivity;
import com.torocus23.util.FastClickUtils;
import com.torocus23.databinding.FragmentChatRedPackageBinding;
import android.view.LayoutInflater;
import android.view.ViewGroup;

/**
 * 红包
 */
public class ChatRedPackageFragment extends BaseFragment {
    private FragmentChatRedPackageBinding binding;
    private String chatType,chatId;
    private static String odds;

    public ChatRedPackageFragment(String chatType,String chatId) {
        this.chatType = chatType;
        this.chatId = chatId;
    }

    public static void setRedPacketsOdds(String odd){
        odds = odd;
    }

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, android.os.Bundle savedInstanceState) {
        binding = FragmentChatRedPackageBinding.inflate(inflater, container, false);
        mContext = this;
        return binding.getRoot();
    }

    @Override
    public void initData() {
        if(chatType.equals(Constants.SINGLE_CHAT)){
            binding.thunderEnvelopes.setVisibility(View.GONE);
        }else{
//            binding.thunderEnvelopes.setVisibility(View.VISIBLE);
        }
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.envelopes.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(getContext(), RedEnvelopesActivity.class);
            intent.putExtra("chatType",chatType);
            intent.putExtra("chatId",chatId);
            intent.putExtra("redEnvelops","luck");
            startActivity(intent);
        });
        
        binding.thunderEnvelopes.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent(getContext(), RedEnvelopesActivity.class);
            intent.putExtra("chatType",chatType);
            intent.putExtra("chatId",chatId);
            intent.putExtra("redEnvelops","thunder");
            intent.putExtra("odds",odds);
            startActivity(intent);
        });
    }
}
