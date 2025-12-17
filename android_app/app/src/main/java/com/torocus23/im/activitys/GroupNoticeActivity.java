package com.torocus23.im.activitys;

import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.databinding.ActivityGroupNoticeBinding;
import com.torocus23.util.FastClickUtils;

/**
 * 群公告
 */
public class GroupNoticeActivity extends BaseActivity {
    private ActivityGroupNoticeBinding binding;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityGroupNoticeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);
        binding.titleLayout.title.setText(getResources().getString(R.string.group_announcement));
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
    }
}
