package com.torocus23.activitys;

import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.base.Constant;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.GameReslutBean;
import com.torocus23.model.RandomMatchBean;
import com.torocus23.model.RequstRandomMatchBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideUtils;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityGameResultBinding;

/**
 * 游戏结果
 */
public class GameResultActivity extends BaseActivity {
    private ActivityGameResultBinding binding;

    private GameReslutBean gameReslutBean;
    private String gameName,friendHead,deposit;
    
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
        gameReslutBean = (GameReslutBean)getIntent().getSerializableExtra(Constant.GAME_DATA);
        gameName = getIntent().getStringExtra(Constant.GAME_NAME);
        friendHead=getIntent().getStringExtra(Constant.GAME_FRIEND_HEAD);

        if("xxl".equals(gameName)){
            binding.tvGameName.setText(getResources().getString(R.string.game_xxl));
        }

        if("elsfk".equals(gameName)){
            binding.tvGameName.setText(getResources().getString(R.string.game_tetris));
        }

        deposit = getIntent().getStringExtra(Constant.GAME_DEPOSIT);


        if(gameReslutBean != null){
            if("L".equals(gameReslutBean.getResult())){
//                binding.ivReslut.setBackgroundResource(R.mipmap.game_image_lose);
                binding.tvGameResult.setText("L O S E");
                binding.tvMyAmount.setText("TOROCUS+0");
                binding.tvFriendAmount.setText("TOROCUS+"+gameReslutBean.getWinAmount());
                binding.ivMyWin.setVisibility(View.GONE);
                binding.ivMyWinBg.setVisibility(View.GONE);
                binding.ivFriendWin.setVisibility(View.VISIBLE);
                binding.ivFriendWinBg.setVisibility(View.VISIBLE);
            }else{
//                binding.ivReslut.setBackgroundResource(R.mipmap.game_image_win);
                binding.tvGameResult.setText("W I N");
                binding.tvMyAmount.setText("TOROCUS+"+gameReslutBean.getWinAmount());
                binding.tvFriendAmount.setText("TOROCUS+0");
                binding.ivMyWin.setVisibility(View.VISIBLE);
                binding.ivMyWinBg.setVisibility(View.VISIBLE);
                binding.ivFriendWin.setVisibility(View.GONE);
                binding.ivFriendWinBg.setVisibility(View.GONE);
            }
            binding.tvMyScore.setText(gameReslutBean.getStarScore());
            binding.tvFriendScore.setText(gameReslutBean.getRecScore());


            GlideUtils.groupHead(this,friendHead,binding.ivFriendHead);
            GlideUtils.groupHead(this, ShareUtils.getString(this,"headimgurl",""),binding.ivMyHead);
        }
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.titleLayout.back.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            finish();
        });
        
        binding.again.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            gameRandomMatch();
        });
        
        binding.goHome.setOnClickListener(v -> {
            if (FastClickUtils.isFastClick()) return;
            startActivity(new Intent(this,MainActivity.class));
            finish();
        });
    }

    /**
     * 匹配
     */
    private void gameRandomMatch(){
        showLoading(getResources().getString(R.string.requesting));
        RequstRandomMatchBean requstRandomMatchBean = new RequstRandomMatchBean();
        requstRandomMatchBean.setGameName(gameName);
        requstRandomMatchBean.setDeposit(deposit);
        RetrofitManager.getApiService().gameRandomMatch(requstRandomMatchBean,ShareUtils.getString(this,"sessionId",""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<RandomMatchBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<RandomMatchBean> baseInfo) {
                        if(baseInfo.getData() != null){
                            Intent intent = new Intent(GameResultActivity.this,GameActivity.class);
                            intent.putExtra(Constant.GAME_DATA,baseInfo.getData());
                            intent.putExtra(Constant.GAME_NAME,gameName);
                            intent.putExtra(Constant.GAME_DEPOSIT,requstRandomMatchBean.getDeposit());
//                            intent.putExtra("type","matching");
                            startActivity(intent);
                        }
                        hideLoading();
                        finish();
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if(code == 401){
                            LogoutUtils.logout(GameResultActivity.this);
                        }else{
                            showShortToast(errorMsg);
                        }
                    }
                });
    }



}
