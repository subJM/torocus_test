package com.torocus23.activitys.fragment;


import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestOptions;
import com.torocus23.R;
import com.torocus23.activitys.AssetTransferActivity;
import com.torocus23.activitys.EditPersonalActivity;
import com.torocus23.activitys.FeedBackActivity;
import com.torocus23.activitys.MyBillActivity;
import com.torocus23.activitys.MyEarningsActivity;
import com.torocus23.activitys.MyGameActivity;
import com.torocus23.activitys.MyInviteCodeActivity;
import com.torocus23.activitys.SetActivity;
import com.torocus23.base.BaseFragment;
import com.torocus23.event.MyfragmentEvent;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.UserBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.BaseUrl;
import com.torocus23.network.CommonApi;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import com.torocus23.databinding.FragmentMyBinding;
import android.view.LayoutInflater;
import android.view.ViewGroup;

public class MyFragment extends BaseFragment {
    private FragmentMyBinding binding;

    UserBean user;
    String inviteCode;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, android.os.Bundle savedInstanceState) {
        binding = FragmentMyBinding.inflate(inflater, container, false);
        mContext = this;
        return binding.getRoot();
    }

    @Override
    public void initData() {
        EventBus.getDefault().register(this);
        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.edit.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent();
            intent.setClass(getContext(), EditPersonalActivity.class);
            intent.putExtra("user", user);
            startActivity(intent);
        });

        binding.copy.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(user != null){
                ClipboardManager clipboardManager = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clipData = ClipData.newPlainText("id", user.getId());
                clipboardManager.setPrimaryClip(clipData);
                showShortToast(getResources().getString(R.string.copy_success));
            }
        });

        binding.assetTransferLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            if(user != null){
                Intent intent = new Intent();
                intent.setClass(getContext(), AssetTransferActivity.class);
                intent.putExtra("user", user);
                startActivity(intent);
            }
        });

        binding.myInviteCodeLayout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent();
            intent.setClass(getContext(), MyInviteCodeActivity.class);
            intent.putExtra("inviteCode", inviteCode);
            startActivity(intent);
        });

        binding.myWallet.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(getContext(), MyBillActivity.class));
        });

        binding.myGame.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(getContext(), MyGameActivity.class));
        });

        binding.myEarnings.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent();
            intent.setClass(getContext(), MyEarningsActivity.class);
            intent.putExtra("totalBalance", user == null ? "0" : user.getProceeds());
            startActivity(intent);
        });

        binding.feedback.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(getContext(), FeedBackActivity.class));
        });

        binding.set.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            Intent intent = new Intent();
            intent.setClass(getContext(), SetActivity.class);
            intent.putExtra("payPassword", user == null ? null : user.getPayPassword());
            startActivity(intent);
        });

        binding.logout.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            logout();
        });
    }

    private void logout(){
        showLoading(getResources().getString(R.string.requesting));
        RetrofitManager.getApiService().logout(ShareUtils.getString(getContext(),"sessionId",""))
                .compose(RxHelper.observableIO2Main(getContext()))
                .subscribe(new BaseObserver<Object>(getContext()) {
                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {
                        hideLoading();
                        LogoutUtils.logout(getContext());
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        LogoutUtils.logout(getContext());
                    }
                });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updataUserUI(MyfragmentEvent event){
        if(event != null){
            user = event.getUser();
            Glide.with(mContext)
                    .load(BaseUrl.imageUrl + user.getHeadimgurl())
                    .error(R.mipmap.login_logo)
                    .placeholder(R.mipmap.login_logo)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .apply(RequestOptions.bitmapTransform(new CircleCrop()))
                    .into(binding.head);
            binding.nickname.setText(user.getNickName());
            binding.id.setText("ID:"+user.getId());
            // 게임자산 - 소수점 2자리까지 표시
            try {
                double gameBalance = Double.parseDouble(user.getGameBalance());
                binding.tvGameBalance.setText(String.format("%.2f USDT", gameBalance));
            } catch (Exception e) {
                binding.tvGameBalance.setText(user.getGameBalance() + " USDT");
            }
            inviteCode = user.getInviteCode();
            binding.tvInviteCode.setText(inviteCode);
            // 나의수익 - 소수점 2자리까지 표시
            try {
                double rebateBalance = Double.parseDouble(user.getRebateBalance());
                binding.tvEarnings.setText(String.format("%.2f USDT", rebateBalance));
            } catch (Exception e) {
                binding.tvEarnings.setText(user.getRebateBalance() + " USDT");
            }
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        CommonApi.getUserInfo(getContext(),"MyFragment");
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        if (binding != null) {
            binding = null;
        }
    }


}
