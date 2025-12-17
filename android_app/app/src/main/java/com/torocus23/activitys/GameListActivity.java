package com.torocus23.activitys;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.torocus23.R;
import com.torocus23.adapter.GameListAdapter;
import com.torocus23.base.BaseActivity;
import com.torocus23.dialog.GameDialog;
import com.torocus23.im.model.MsgGameBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.GameListBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;
import com.torocus23.databinding.ActivityGameListBinding;

/**
 * 发起游戏列表
 */
public class GameListActivity extends BaseActivity
{
  private ActivityGameListBinding binding;

  private GameListAdapter adapter;
  private String userId, chatId;

  @Override
  public int bindLayout()
  {
    return 0; // ViewBinding 사용 시 0 반환
  }
  
  @Override
  protected void onCreate(android.os.Bundle savedInstanceState) {
    binding = ActivityGameListBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());
    mContext = this;
    super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
  }

  @Override
  public void initData()
  {
    binding.titleLayout.title.setText(getResources().getString(R.string.game));
    userId = ShareUtils.getString(this, "userId", "");

    binding.rv.setLayoutManager(new LinearLayoutManager(this));
    adapter = new GameListAdapter(this);
    binding.rv.setAdapter(adapter);


    adapter.setonItemClickListener(new GameListAdapter.onItemClickListener()
    {
      @Override
      public void onAcceptClick(View view, int position, GameListBean data)
      {
        checkGameStatus(data);
      }

      @Override
      public void onRefuseClick(View view, int position, GameListBean data)
      {
        checkGameStatus(data);
      }
    });
  }

  /**
   * 查看游戏状态
   *
   * @param data
   */
  private void checkGameStatus(GameListBean data)
  {
    showLoading(getResources().getString(R.string.requesting));
    RetrofitManager.getApiService().checkGameStatus(data.getId(), ShareUtils.getString(mContext, "sessionId", ""))
      .compose(RxHelper.observableIO2Main(this))
      .subscribe(new BaseObserver<MsgGameBean>(this)
      {

        @Override
        public void onSuccess(BaseInfo<MsgGameBean> baseInfo)
        {
          hideLoading();
          if (baseInfo.getData() != null)
          {
            if (baseInfo.getData().getStatus() == 0)
            {
              chatId = baseInfo.getData().getRecUid();
              GameDialog gameDialog = new GameDialog(GameListActivity.this);
              gameDialog.setTitle(data.getGameName())
                .setGameLogId(data.getId())
                .setFriendId(baseInfo.getData().getRecUid())
                .setDeposit(data.getDepositAmount())
                .builder()
                .show();
              gameDialog.setOnItemClickListener(new GameDialog.OntemClickListener()
              {
                @Override
                public void onAcceptClick()
                {

                  isJionGame(baseInfo.getData().getStartUidScore(), baseInfo.getData().getRecUidScore(), baseInfo.getData().getEndTime(), data.getGameName(), data.getId(), 1);
                }

                @Override
                public void onRefuseClick()
                {

                  isJionGame(baseInfo.getData().getStartUidScore(), baseInfo.getData().getRecUidScore(), baseInfo.getData().getEndTime(), data.getGameName(), data.getId(), 2);
                }
              });
            } else if (baseInfo.getData().getStatus() == 1)
            {
              showShortToast(getResources().getString(R.string.progressing));
            } else if (baseInfo.getData().getStatus() == 2)
            {
              showShortToast(getResources().getString(R.string.friend_refused));
            } else if (baseInfo.getData().getStatus() == 3)
            {
              showShortToast(getResources().getString(R.string.game_over));
            }
          }
        }

        @Override
        public void onFailure(int code, String errorMsg)
        {
          hideLoading();
          if (401 == code)
          {
            LogoutUtils.logout(GameListActivity.this);
          } else
          {
            showShortToast(errorMsg);
          }
        }
      });
  }

  /**
   * 是否加入游戏
   *
   * @param gameName
   * @param gameLogId
   * @param status
   */

  private void isJionGame(String myScore, String friendScore, Long endTime, String gameName, String gameLogId, int status)
  {
    showLoading(getResources().getString(R.string.requesting));
    RetrofitManager.getApiService().isJionGame(gameLogId, status, ShareUtils.getString(mContext, "sessionId", ""))
      .compose(RxHelper.observableIO2Main(this))
      .subscribe(new BaseObserver<MsgGameBean>(this)
      {

        @Override
        public void onSuccess(BaseInfo<MsgGameBean> baseInfo)
        {
          Intent intent = new Intent(GameListActivity.this, GameActivity.class);
          intent.putExtra("chatId", chatId);
          intent.putExtra("gameLogId", gameLogId);
          intent.putExtra("myScore", baseInfo.getData().getStartUidScore());
          intent.putExtra("friendScore", "0");
          intent.putExtra("gameEndTime", baseInfo.getData().getEndTime());
          if ("xxl".equals(gameName))
          {
            intent.putExtra("name", "xxl");
          } else
          {
            intent.putExtra("name", "elsfk");
          }
          startActivity(intent);
        }

        @Override
        public void onFailure(int code, String errorMsg)
        {
          hideLoading();
          if (401 == code)
          {
            LogoutUtils.logout(GameListActivity.this);
          } else
          {
            showShortToast(errorMsg);
          }
        }
      });
      
    setupClickListeners();
  }
  
  private void setupClickListeners() {
    binding.titleLayout.back.setOnClickListener(v -> finish());
  }


  @Override
  protected void onResume()
  {
    super.onResume();

  }
}
