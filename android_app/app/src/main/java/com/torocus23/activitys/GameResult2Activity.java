package com.torocus23.activitys;

import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.base.Constant;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.GameMatchResultBean;
import com.torocus23.model.H5GameResult;
import com.torocus23.model.RequstRandomMatchBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.GsonUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityGameResultBinding;

/**
 * 游戏结果
 */
public class GameResult2Activity extends BaseActivity {
    private ActivityGameResultBinding binding;

    private String sGameData;
    private String sGameName;
    private String sDeposit;
    private String sGameResult;

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityGameResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
    }

    @Override
    public void initData() {
        setStatusBar(STATUSBAR_COLOR);

        sGameData = getIntent().getStringExtra(Constant.GAME_DATA);
        sGameName = getIntent().getStringExtra(Constant.GAME_NAME);
        sDeposit = getIntent().getStringExtra(Constant.GAME_DEPOSIT);
        sGameResult=getIntent().getStringExtra(Constant.GAME_RESULT);

        if("cq".equals(sGameName)){
            binding.tvGameName.setText(getResources().getString(R.string.game_cq));
        }

        if("fb".equals(sGameName)){
            binding.tvGameName.setText(getResources().getString(R.string.game_fb));
        }

//        Logger.json(sGameData);

        GameMatchResultBean gameData = GsonUtils.getResultBeanFromJsonString(sGameData, GameMatchResultBean.class);
        H5GameResult h5GameResult=GsonUtils.getResultBeanFromJsonString(sGameResult,H5GameResult.class);

        if("L".equals(gameData.getResult())){
//            binding.ivReslut.setBackgroundResource(R.mipmap.game_image_lose);
            binding.tvGameResult.setText("L O S E");
            binding.tvMyAmount.setText("TOROCUS+0");
            binding.tvFriendAmount.setText("TOROCUS+"+gameData.getRivalWinAmount());
            binding.ivMyWin.setVisibility(View.GONE);
            binding.ivMyWinBg.setVisibility(View.GONE);
            binding.ivFriendWin.setVisibility(View.VISIBLE);
            binding.ivFriendWinBg.setVisibility(View.VISIBLE);
        }else{
//            binding.ivReslut.setBackgroundResource(R.mipmap.game_image_win);
            binding.tvGameResult.setText("W I N");
            binding.tvMyAmount.setText("TOROCUS+"+gameData.getUserWinAmount());
            binding.tvFriendAmount.setText("TOROCUS+0");
            binding.ivMyWin.setVisibility(View.VISIBLE);
            binding.ivMyWinBg.setVisibility(View.VISIBLE);
            binding.ivFriendWin.setVisibility(View.GONE);
            binding.ivFriendWinBg.setVisibility(View.GONE);
        }
        binding.tvMyScore.setText(h5GameResult.getUserResult());
        binding.tvFriendScore.setText(h5GameResult.getRivalResult());

//      String s= BaseUrl.imageUrl+friendHead;
//      Log.e("s==>>",s);

//      Log.e("headUrl==>>",BaseUrl.imageUrl+gameData.getRivalHead());

        GlideUtils.groupHead(this,gameData.getRivalHead(),binding.ivFriendHead);
        GlideUtils.groupHead(this, gameData.getUserHead(),binding.ivMyHead);
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.again.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            gameFingerGuessing();
        });
        
        binding.goHome.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(this,MainActivity.class));
            finish();
        });
    }


    /**
     * 猜拳，飞镖匹配
     */
    private void gameFingerGuessing() {
        showLoading(getResources().getString(R.string.requesting));
        RequstRandomMatchBean requstRandomMatchBean = new RequstRandomMatchBean();
        requstRandomMatchBean.setGameName(sGameName);
        requstRandomMatchBean.setDepositAmount(sDeposit);

//        Log.e("game==>>",sGameName);
//        Log.e("ddd==>>",sDeposit);

        RetrofitManager.getApiService().gameFingerGuessing(requstRandomMatchBean, ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<GameMatchResultBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<GameMatchResultBean> baseInfo) {
                        hideLoading();
                        if (baseInfo.getData() != null) {
//                            Logger.json(new Gson().toJson(baseInfo.getData()));

                            Intent intent = new Intent(GameResult2Activity.this, GameActivity.class);
                            intent.putExtra(Constant.GAME_DATA,new Gson().toJson(baseInfo.getData()));
                            intent.putExtra(Constant.GAME_NAME, sGameName);
                            intent.putExtra(Constant.GAME_DEPOSIT, requstRandomMatchBean.getDepositAmount());
//                            intent.putExtra("type", "matching");
                            startActivity(intent);
                        }
                        hideLoading();
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if (code == 401) {
                            LogoutUtils.logout(GameResult2Activity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }



}
