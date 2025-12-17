package com.torocus23.activitys;

import android.graphics.Color;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.badge.BadgeDrawable;
import com.torocus23.R;
import com.torocus23.activitys.fragment.ContactsFragment;
import com.torocus23.activitys.fragment.AssetsFragment;
import com.torocus23.activitys.fragment.GameFragment;
import com.torocus23.activitys.fragment.MsgFragment;
import com.torocus23.activitys.fragment.MyFragment;
import com.torocus23.base.BaseActivity;
import com.torocus23.event.AddEvent;
import com.torocus23.event.FinishMainEvent;
import com.torocus23.event.UnReadMsgEvent;
import com.torocus23.im.GlobalVariable;
import com.torocus23.network.CommonApi;
import com.torocus23.webscoket.WebSocketClient;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import com.torocus23.databinding.ActivityMainBinding;
import me.leolin.shortcutbadger.ShortcutBadger;

public class MainActivity extends BaseActivity
{

  private ActivityMainBinding binding;

  private MsgFragment msgFragment;
  private ContactsFragment contactsFragment;
  private GameFragment gameFragment;
  private AssetsFragment assetsFragment;
  private MyFragment myFragment;
  private long exitTime = 0;
  //Fragment管理器，和执行器
  private FragmentManager mManager;
  private FragmentTransaction mTransaction;
  private BadgeDrawable messageBadge, contactBadge;
  private int msgNum, addBookNum, total;

  @Override
  public int bindLayout()
  {
    return 0; // ViewBinding 사용
  }

  @Override
  protected void onCreate(android.os.Bundle savedInstanceState) {
    binding = ActivityMainBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());
    mContext = this;
    super.onCreate(savedInstanceState);
  }

  @Override
  public void initData()
  {
    EventBus.getDefault().register(this);
    setStatusBar(STATUSBAR_COLOR);
    
    // Start WebSocket connection on background thread to avoid blocking main thread
    new Thread(new Runnable() {
      @Override
      public void run() {
        try {
          WebSocketClient.getInstance(MainActivity.this).start();
        } catch (Exception e) {
          android.util.Log.e("MainActivity", "Failed to start WebSocket", e);
        }
      }
    }).start();
    
    initTab();
  }

  private void initTab()
  {
    // FragmentManager 초기화 (onTabSelected에서 필요)
    mManager = getSupportFragmentManager();
    
    // Material BottomNavigationView listener
    binding.bottomNavigationBar.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
      @Override
      public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_message) {
          Toast.makeText(MainActivity.this, "준비중 입니다", Toast.LENGTH_SHORT).show();
//          onTabSelected(0);
        } else if (itemId == R.id.nav_contacts) {
          onTabSelected(1);
        } else if (itemId == R.id.nav_assets) {
          onTabSelected(2);
        } else if (itemId == R.id.nav_game) {
          onTabSelected(3);
        } else if (itemId == R.id.nav_me) {
          onTabSelected(4);
        }
        return true;
      }
    });
    
    // Badge for message
    messageBadge = binding.bottomNavigationBar.getOrCreateBadge(R.id.nav_message);
    messageBadge.setBackgroundColor(Color.RED);
    if (GlobalVariable.unReadMsg > 0) {
      if (GlobalVariable.unReadMsg > 99) {
        messageBadge.setNumber(99);
        messageBadge.setMaxCharacterCount(2);
      } else {
        messageBadge.setNumber(GlobalVariable.unReadMsg);
      }
      messageBadge.setVisible(true);
    } else {
      messageBadge.setVisible(false);
    }
    
    // Badge for contacts
    contactBadge = binding.bottomNavigationBar.getOrCreateBadge(R.id.nav_contacts);
    contactBadge.setBackgroundColor(Color.RED);
    if (GlobalVariable.unReadContactMsg > 0) {
      if (GlobalVariable.unReadContactMsg > 99) {
        contactBadge.setNumber(99);
        contactBadge.setMaxCharacterCount(2);
      } else {
        contactBadge.setNumber(GlobalVariable.unReadContactMsg);
      }
      contactBadge.setVisible(true);
    } else {
      contactBadge.setVisible(false);
    }
    
    // Set default selection (assets tab) - 이제 mManager가 초기화되었으므로 안전
    binding.bottomNavigationBar.setSelectedItemId(R.id.nav_assets);
    CommonApi.getUserInfo(this, "Myfragment");
  }

  /**
   * 默认加载界面
   *
   * @param index
   */
  private void setDefaultFragment(int index)
  {
    // mManager는 이미 initTab()에서 초기화됨
    onTabSelected(index);
  }

  private void onTabSelected(int position)
  {
    //获得选中状态时触发，可以做fragmengt页面切换
    //开启事务
    if (mManager == null) {
      android.util.Log.e("MainActivity", "FragmentManager is null!");
      return;
    }
    
    try {
      mTransaction = mManager.beginTransaction();
      // setReorderingAllowed를 false로 설정하여 swap behavior 에러 방지
      mTransaction.setReorderingAllowed(false);
      hideFragment(mTransaction);

    /**
     * fragment 用 add + show + hide 方式
     * 只有第一次切换会创建fragment，再次切换不创建
     *
     * fragment 用 replace 方式
     * 每次切换都会重新创建
     *
     */
    switch (position)
    {
      case 0:   //聊天
        if (msgFragment == null)
        {
          msgFragment = new MsgFragment();
          mTransaction.add(R.id.ll_content, msgFragment);
        } else
        {
          mTransaction.show(msgFragment);
        }

        break;
      case 1:   //通讯录
        if (contactsFragment == null)
        {
          contactsFragment = new ContactsFragment();
          mTransaction.add(R.id.ll_content, contactsFragment);
        } else
        {
          mTransaction.show(contactsFragment);
        }

        break;
      case 2:   //资产
        if (assetsFragment == null)
        {
          assetsFragment = new AssetsFragment();
          mTransaction.add(R.id.ll_content, assetsFragment);
        } else
        {
          mTransaction.show(assetsFragment);
        }
        break;
      case 3:   //游戏
        if (gameFragment == null)
        {
          gameFragment = new GameFragment();
          mTransaction.add(R.id.ll_content, gameFragment);
        } else
        {
          mTransaction.show(gameFragment);
        }
        break;
      case 4:   //我的
        if (myFragment == null)
        {
          myFragment = new MyFragment();
          mTransaction.add(R.id.ll_content, myFragment);
        } else
        {
          mTransaction.show(myFragment);
        }
        break;
    }
    // 事务提交
    try {
      mTransaction.commitAllowingStateLoss();
    } catch (Exception e) {
      android.util.Log.e("MainActivity", "Error committing fragment transaction", e);
      // 에러 발생 시 일반 commit 시도
      try {
        if (mTransaction != null) {
          mTransaction.commit();
        }
      } catch (Exception e2) {
        android.util.Log.e("MainActivity", "Error with regular commit", e2);
      }
    }
    } catch (Exception e) {
      android.util.Log.e("MainActivity", "Error in onTabSelected", e);
    }
  }


  /**
   * 隐藏当前fragment
   *
   * @param transaction
   */
  private void hideFragment(FragmentTransaction transaction)
  {
    if (msgFragment != null)
    {
      transaction.hide(msgFragment);
    }
    if (contactsFragment != null)
    {
      transaction.hide(contactsFragment);
    }
    if (gameFragment != null)
    {
      transaction.hide(gameFragment);
    }
    if (assetsFragment != null)
    {
      transaction.hide(assetsFragment);
    }
    if (myFragment != null)
    {
      transaction.hide(myFragment);
    }

  }

  public boolean onKeyDown(int keyCode, KeyEvent event)
  {
    if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_DOWN)
    {

      if ((System.currentTimeMillis() - exitTime) > 2000)
      {
        showShortToast(getResources().getString(R.string.exit_app));
        exitTime = System.currentTimeMillis();
      } else
      {
        finish();
        System.exit(0);
      }
      return true;
    }
    return super.onKeyDown(keyCode, event);
  }

  @Subscribe(threadMode = ThreadMode.MAIN)
  public void finishMain(FinishMainEvent event)
  {
    finish();
  }

  @Override
  protected void onDestroy()
  {
    super.onDestroy();
    EventBus.getDefault().unregister(this);
    if (binding != null) {
      binding = null;
    }
  }


  @Subscribe(threadMode = ThreadMode.MAIN)
  public void bigde(UnReadMsgEvent event)
  {
    msgNum = event.getNum();
    if (msgNum > 0)
    {
      if (messageBadge != null) {
        messageBadge.setVisible(true);
        if (msgNum > 99)
        {
          messageBadge.setNumber(99);
          messageBadge.setMaxCharacterCount(2);
        } else
        {
          messageBadge.setNumber(msgNum);
        }
      }
    } else
    {
      if (messageBadge != null) {
        messageBadge.setVisible(false);
      }
    }
    showBadge();
  }

  @Subscribe(threadMode = ThreadMode.MAIN)
  public void bigdeContact(AddEvent event)
  {
    addBookNum = event.getNum();
    if (addBookNum > 0)
    {
      if (contactBadge != null) {
        contactBadge.setVisible(true);
        if (addBookNum > 99)
        {
          contactBadge.setNumber(99);
          contactBadge.setMaxCharacterCount(2);
        } else
        {
          contactBadge.setNumber(addBookNum);
        }
      }
    } else
    {
      if (contactBadge != null) {
        contactBadge.setVisible(false);
      }
    }
    showBadge();
  }

  private void showBadge()
  {
    total = msgNum + addBookNum;
    if (total > 0)
    {
      //应用图标显示未读消息
      ShortcutBadger.applyCount(this, total);
    } else
    {
      //应用图标不显示消息
      ShortcutBadger.applyCount(this, 0);
    }
  }

}
