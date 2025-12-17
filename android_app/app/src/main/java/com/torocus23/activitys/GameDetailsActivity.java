package com.torocus23.activitys;

import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.orhanobut.logger.Logger;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.base.Constant;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.GameMatchResultBean;
import com.torocus23.model.DepositBean;
import com.torocus23.model.DepositBean.ListCfgBean;
import com.torocus23.model.RandomMatchBean;
import com.torocus23.model.RequstRandomMatchBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.torocus23.databinding.ActivityGameDetailsBinding;

/**
 * 游戏详情
 */
public class GameDetailsActivity extends BaseActivity
{
  private ActivityGameDetailsBinding binding;
  private String gameName;
  private double serviceRate;
  private List<ListCfgBean> list = new ArrayList<>();

  @Override
  public int bindLayout()
  {
    return 0; // ViewBinding 사용 시 0 반환
  }
  
  @Override
  protected void onCreate(android.os.Bundle savedInstanceState) {
    binding = ActivityGameDetailsBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());
    mContext = this;
    super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
  }

  @Override
  public void initData()
  {
    setStatusBar(STATUSBAR_COLOR);
    gameName = getIntent().getStringExtra("name");
    if ("xxl".equals(gameName))
    {
      binding.tvTitle.setText(getResources().getString(R.string.game_xxl));
      binding.iconGame.setBackgroundResource(R.mipmap.xxl_image);
    }

    if ("elsfk".equals(gameName))
    {
      binding.tvTitle.setText(getResources().getString(R.string.game_tetris));
      binding.iconGame.setBackgroundResource(R.mipmap.elsfk_image);
    }

    if ("cq".equals(gameName))
    {
      binding.tvTitle.setText(getResources().getString(R.string.game_cq));
      binding.iconGame.setBackgroundResource(R.mipmap.cq_img);
    }

    if ("fb".equals(gameName))
    {
      binding.tvTitle.setText(getResources().getString(R.string.game_fb));
      binding.iconGame.setBackgroundResource(R.mipmap.fb_img);
    }

    getDeposit();
    setupClickListeners();
  }
  
  private void setupClickListeners() {
    binding.goBack.setOnClickListener(v -> finish());
    
    binding.selectCoinLayout.setOnClickListener(v -> {
      if (list != null && list.size() > 0)
      {
        Intent in = new Intent(this, DepositActivity.class);
        in.putExtra("data", (Serializable) list);
        startActivityForResult(in, 200);
      }
    });
    
    binding.fastMatching.setOnClickListener(v -> {
      if ("xxl".equals(gameName) || "elsfk".equals(gameName))
      {
        gameRandomMatch();
      }
      if ("cq".equals(gameName) || "fb".equals(gameName))
      {
        gameFingerGuessing();
      }
    });
    
    binding.findFriend.setOnClickListener(v -> {
      Intent ins = new Intent(this, InviteFriendActivity.class);
      ins.putExtra("gameName", gameName);
      startActivity(ins);
    });
  }


  /**
   * 获取押金
   */
  private void getDeposit()
  {
    showLoading(getResources().getString(R.string.requesting));
    RetrofitManager.getApiService().getDeposit(ShareUtils.getString(this, "sessionId", "")).compose(RxHelper.observableIO2Main(this)).subscribe(new BaseObserver<DepositBean>(this)
    {
      @Override
      public void onSuccess(BaseInfo<DepositBean> baseInfo)
      {
        if (baseInfo.getData() != null)
        {
          serviceRate = baseInfo.getData().getServiceRate();
          list = baseInfo.getData().getListCfg();
        }
        hideLoading();
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        hideLoading();
        if (code == 401)
        {
          LogoutUtils.logout(GameDetailsActivity.this);
        }
        else
        {
          showShortToast(errorMsg);
        }
      }
    });
  }

  /**
   * 匹配
   */
  private void gameRandomMatch()
  {
    showLoading(getResources().getString(R.string.requesting));
    RequstRandomMatchBean bean = new RequstRandomMatchBean();
    bean.setGameName(gameName);
    bean.setDeposit(binding.tvTorocusNum.getText().toString().trim());
    RetrofitManager.getApiService().gameRandomMatch(bean, ShareUtils.getString(this, "sessionId", "")).compose(RxHelper.observableIO2Main(this)).subscribe(new BaseObserver<RandomMatchBean>(this)
    {
      @Override
      public void onSuccess(BaseInfo<RandomMatchBean> baseInfo)
      {
        hideLoading();
        if (baseInfo.getData() != null)
        {
          Intent intent = new Intent(GameDetailsActivity.this, GameActivity.class);
          intent.putExtra(Constant.GAME_DATA, baseInfo.getData());
          intent.putExtra(Constant.GAME_NAME, gameName);
          intent.putExtra(Constant.GAME_DEPOSIT, bean.getDeposit());
          //                            intent.putExtra("type", "matching");
          startActivity(intent);
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        hideLoading();
        if (code == 401)
        {
          LogoutUtils.logout(GameDetailsActivity.this);
        }
        else
        {
          showShortToast(errorMsg);
        }
      }
    });
  }

  /**
   * 猜拳，飞镖匹配
   */
  private void gameFingerGuessing()
  {

    showLoading(getResources().getString(R.string.requesting));
    RequstRandomMatchBean bean = new RequstRandomMatchBean();
    bean.setGameName(gameName);
    bean.setDepositAmount(binding.tvTorocusNum.getText().toString().trim());

    RetrofitManager.getApiService().gameFingerGuessing(bean, ShareUtils.getString(this, "sessionId", "")).compose(RxHelper.observableIO2Main(this)).subscribe(new BaseObserver<GameMatchResultBean>(this)
    {
      @Override
      public void onSuccess(BaseInfo<GameMatchResultBean> baseInfo)
      {
        hideLoading();
        if (baseInfo.getData() != null)
        {
          Logger.json(new Gson().toJson(baseInfo.getData()));

          Intent intent = new Intent(GameDetailsActivity.this, GameActivity.class);
          intent.putExtra(Constant.GAME_DATA, new Gson().toJson(baseInfo.getData()));
          intent.putExtra(Constant.GAME_NAME, gameName);
          intent.putExtra(Constant.GAME_DEPOSIT, bean.getDepositAmount());
          //                            intent.putExtra("type", "matching");
          startActivity(intent);
        }
      }

      @Override
      public void onFailure(int code, String errorMsg)
      {
        hideLoading();
        if (code == 401)
        {
          LogoutUtils.logout(GameDetailsActivity.this);
        }
        else
        {
          showShortToast(errorMsg);
        }
      }
    });
  }


  @Override
  protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data)
  {
    super.onActivityResult(requestCode, resultCode, data);
    if (resultCode == RESULT_OK)
    {
      if (requestCode == 200)
      {
        DepositBean.ListCfgBean datas = (DepositBean.ListCfgBean) data.getSerializableExtra("data");
        if (data != null)
        {
          binding.tvTorocusNum.setText(datas.getDeposit());
          String str = String.format(getResources().getString(R.string.game_info), datas.getDeposit(), datas.getIfWin(), String.valueOf(serviceRate * 100));
          binding.tvGameInfo.setText(str);
        }
      }
    }
  }

}
