package com.torocus23.activitys.fragment;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.torocus23.R;
import com.torocus23.activitys.GameDetailsActivity;
import com.torocus23.activitys.K01_SlotMainActivity;
import com.torocus23.activitys.K02_SuddarMainActivity;
import com.torocus23.adapter.GameAdapter;
import com.torocus23.base.BaseFragment;
import com.torocus23.base.MyApplication;
import com.torocus23.decoration.SpacesItemDecoration;
import com.torocus23.model.BannerBean;
import com.torocus23.model.GameItem;
import com.torocus23.util.ConvertUtils;
import com.torocus23.util.FastClickUtils;
import com.torocus23.util.GlideImageLoader;
import com.torocus23.util.PackageUtils;
import com.torocus23.util.ShareUtils;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import com.torocus23.databinding.FragmentGameBinding;
import android.view.LayoutInflater;
import android.view.ViewGroup;

public class GameFragment extends BaseFragment
{
    private FragmentGameBinding binding;
    
    GameAdapter gameAdapter;

  //    int[] GAME_ICON = {R.mipmap.game_image_sg,R.mipmap.game_image_xxl, R.mipmap.game_image_elsfk,R.mipmap.game_image_cq,R.mipmap.game_image_fb};
  int[] GAME_ICON = {R.mipmap.game_image_sg, R.mipmap.game_image_nc, R.mipmap.game_slot, R.mipmap.game_suddar};
  //    int[] GAME_NAME = {R.string.game_sg,R.string.game_xxl, R.string.game_tetris,R.string.game_cq,R.string.game_fb};
  int[] GAME_NAME = {R.string.game_sg, R.string.game_nc, R.string.game_slot, R.string.game_suddar};
  //    String[] NAME = {"sg","xxl", "elsfk","cq","fb"};
  String[] NAME = {"sg", "nc", "slot", "suddar"};

  List<BannerBean> bannerList = new ArrayList<>();
  List<GameItem> gameList = new ArrayList<>();

  @Override
  public int bindLayout()
  {
    return 0; // ViewBinding 사용
  }

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container, android.os.Bundle savedInstanceState) {
    binding = FragmentGameBinding.inflate(inflater, container, false);
    mContext = this;
    return binding.getRoot();
  }

  @Override
  public void initData()
  {
    // Banner legacy API removed; keep static image (ivBanner)

    //      getBanner();

    gameAdapter = new GameAdapter();
    binding.rvGame.setNestedScrollingEnabled(false);//防止滑动不流畅必须加的代码
    binding.rvGame.setLayoutManager(new GridLayoutManager(getContext(), 2));
    binding.rvGame.setAdapter(gameAdapter);

    SpacesItemDecoration itemDecoration = new SpacesItemDecoration(ConvertUtils.dp2px(MyApplication.getMyApplication(), 10), ConvertUtils.dp2px(MyApplication.getMyApplication(), 10));
    binding.rvGame.addItemDecoration(itemDecoration);

    for (int i = 0; i < GAME_ICON.length; i++)
    {
      GameItem gameItem = new GameItem();
      gameItem.setGameIcon(GAME_ICON[i]);
      gameItem.setGameName(GAME_NAME[i]);
      gameItem.setName(NAME[i]);
      gameList.add(gameItem);
    }
    gameAdapter.setList(gameList);

    gameAdapter.setOnItemClickListener(new OnItemClickListener()
    {
      @Override
      public void onItemClick(@NonNull @NotNull BaseQuickAdapter<?, ?> adapter, @NonNull @NotNull View view, int position)
      {
        GameItem item = gameAdapter.getItem(position);
        String name = item.getName();
        if (!name.equals("sg"))
        {
          if (name.equals("nc"))
          {
            Uri uri = Uri.parse("http://nc.nonofish.com/farmer/");
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
          }
          else if (name.equals("slot"))
          {
            /*
            Uri uri = Uri.parse("https://svip.dfabu.com/ZFN7");
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
            */
            Log.d("sessionId是什么", ShareUtils.getString(getContext(), "sessionId", ""));
            Intent intent = new Intent(getContext(), K01_SlotMainActivity.class);
            intent.putExtra("name", name);
            startActivity(intent);
          }
          else if (name.equals("suddar"))
          {
            Log.d("sessionId", ShareUtils.getString(getContext(), "sessionId", ""));
            Intent intent = new Intent(getContext(), K02_SuddarMainActivity.class);
            intent.putExtra("name", name);
            startActivity(intent);
          }
          else
          {
            Intent intent = new Intent(getContext(), GameDetailsActivity.class);
            intent.putExtra("name", name);
            startActivity(intent);
          }

        }
        else
        {
          goSanguo();
        }
      }
    });

  }

  @Override
  public void onViewCreated(@NonNull View view, @Nullable android.os.Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    setupClickListeners();
  }

  private void setupClickListeners() {
    binding.outBankPay.setOnClickListener(v -> {
      if (FastClickUtils.isFastClick()) return;
      // 기능 없음
    });

    binding.outToroPay.setOnClickListener(v -> {
      if (FastClickUtils.isFastClick()) return;
      Intent out = new Intent(Intent.ACTION_VIEW);
      //将url解析为Uri对象，再传递出去
      out.setData(Uri.parse("https://play.google.com/store/apps/details?id=kr.torocus.toropay"));
      //启动
      startActivity(out);
    });

    binding.ivBanner.setOnClickListener(v -> {
      if (FastClickUtils.isFastClick()) return;
      goSanguo();
    });
  }
      /* case R.id.out_toro_pay:
       *//* if(CheckAppInstalledUtil.isInstalled(getContext(),"kr.torocus.toropay")){
                    CheckAppInstalledUtil.openApp(getContext(),"kr.torocus.toropay");
                }else{
                    Intent outToro = new Intent(Intent.ACTION_VIEW);
                    //将url解析为Uri对象，再传递出去
                    outToro.setData(Uri.parse("http://47.241.7.115:8899/static/toroPay.apk"));
                    //启动
                    startActivity(outToro);
                }*//*
                break;*/


      //            case R.id.game3_layout:
      //               /* if(CheckAppInstalledUtil.isInstalled(getContext(),"com.torocus.torosuddar")){
      //                    CheckAppInstalledUtil.openApp(getContext(),"com.torocus.torosuddar");
      //                }else{
      //                    Intent intent3 = new Intent(Intent.ACTION_VIEW);
      //                    //将url解析为Uri对象，再传递出去
      //                    intent3.setData(Uri.parse("http://jindown.kr/APK/ToroSuddar.apk"));
      //                    //启动
      //                    startActivity(intent3);
      //                }*/
      //
      //                break;

  //    /**
  //     * 获取游戏顶部Banner
  //     */
  //    private void getBanner(){
  //
  //        showLoading(getResources().getString(R.string.requesting));
  //        RetrofitManager.getApiService().getBanner(ShareUtils.getString(getContext(),"sessionId",""),"1")
  //                .compose(RxHelper.observableIO2Main(getContext()))
  //                .subscribe(new BaseObserver<List<BannerBean>>(getContext()) {
  //                    @Override
  //                    public void onSuccess(BaseInfo<List<BannerBean>> baseInfo) {
  //                        if (baseInfo.getData() != null) {
  //                            bannerList.clear();
  //                            bannerList = baseInfo.getData();
  //                            banner.setImageLoader(new GlideImageLoader()); //设置图片加载器
  //                            List<String> imgList = new ArrayList<>();
  //                            for (BannerBean b : bannerList) {
  //                                imgList.add(b.getDataUrl());
  //                            }
  //                            banner.setImages(imgList); //设置图片集合
  //                            banner.start();  //banner设置方法全部调用完毕时最后调用
  //                        }
  //                        hideLoading();
  //                    }
  //
  //                    @Override
  //                    public void onFailure(int code, String errorMsg) {
  //                        hideLoading();
  //                    }
  //                });
  //
  //    }


  /**
   * 跳转到三国游戏逻辑处理
   */
  private void goSanguo()
  {
    if (checkPackInfo("com.jimei.sanguozhidalu"))
    {
      PackageUtils.openPackage(getContext(), "com.jimei.sanguozhidalu");
    }
    else
    {
      Uri uri = Uri.parse("https://vips.dfabu.com/am67");
      Intent intent = new Intent(Intent.ACTION_VIEW, uri);
      startActivity(intent);
    }
  }


  /**
   * 检查包是否存在
   *
   * @param packname
   * @return
   */
  private boolean checkPackInfo(String packname)
  {
    PackageInfo packageInfo = null;
    try
    {
      packageInfo = MyApplication.getMyApplication().getPackageManager().getPackageInfo(packname, 0);
    }
    catch (PackageManager.NameNotFoundException e)
    {
      e.printStackTrace();
    }
    return packageInfo != null;
  }

  @Override
  public void onDestroy() {
    super.onDestroy();
    if (binding != null) {
      binding = null;
    }
  }
}
