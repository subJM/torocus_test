package com.torocus23.activitys;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.google.gson.Gson;
import com.orhanobut.logger.Logger;
import com.torocus23.R;
import com.torocus23.base.BaseActivity;
import com.torocus23.base.Constant;
import com.torocus23.im.model.H5GameBean;
import com.torocus23.model.BaseInfo;
import com.torocus23.model.GameReslutBean;
import com.torocus23.model.GameResultBean;
import com.torocus23.model.RandomMatchBean;
import com.torocus23.model.RequstResultBean;
import com.torocus23.network.BaseObserver;
import com.torocus23.network.BaseUrl;
import com.torocus23.network.RetrofitManager;
import com.torocus23.network.RxHelper;
import com.torocus23.util.LogoutUtils;
import com.torocus23.util.ShareUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Random;
import com.torocus23.databinding.ActivityGameBinding;

/**
 * 游戏
 */
public class GameActivity extends BaseActivity {
    private ActivityGameBinding binding;

    String chatId;
    String gameLogId;
    String gameName = "";
    String userInfo;
    String friendScore = "0";
    String myScore = "0";
    String friendHead;
    Long gameEndTime;
    String type;
    String deposit;//押金
    String isWin;
    boolean isFinish = false;//游戏是否结束,防止重复点击结束按钮提交游戏结果
    int perScore;//基础分

    @Override
    public int bindLayout() {
        return 0; // ViewBinding 사용 시 0 반환
    }
    
    @Override
    protected void onCreate(android.os.Bundle savedInstanceState) {
        binding = ActivityGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mContext = this;
        super.onCreate(savedInstanceState); // BaseActivity의 onCreate 호출
        
        setStatusBar(STATUSBAR_IMG);
        gameName = getIntent().getStringExtra(Constant.GAME_NAME);
        if ("xxl".equals(gameName) || "elsfk".equals(gameName)) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);//横屏
        }
        if ("cq".equals(gameName) || "fb".equals(gameName)) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);//竖屏
        }
    }

    @Override
    public void initData() {
        deposit = getIntent().getStringExtra(Constant.GAME_DEPOSIT);

        //消消乐,俄罗斯方块
        if ("xxl".equals(gameName) || "elsfk".equals(gameName)) {
            H5GameBean h5GameBean = new H5GameBean();
            RandomMatchBean randomMatchBean = (RandomMatchBean) getIntent().getSerializableExtra(Constant.GAME_DATA);
            if (randomMatchBean != null) {
                gameLogId = randomMatchBean.getGameLogId();
                gameEndTime = randomMatchBean.getEndTime();
                friendHead = randomMatchBean.getHead();
                h5GameBean.setFriendHeadUrl(BaseUrl.imageUrl + randomMatchBean.getHead());
                h5GameBean.setFriendNickName(getResources().getString(R.string.opponent));
            }

            if (TextUtils.isEmpty(ShareUtils.getString(this, "headimgurl", ""))) {
                h5GameBean.setMyHeadUrl("http://47.241.7.115:8899/icon/login_logo.png");
            } else {
                h5GameBean.setMyHeadUrl(BaseUrl.imageUrl + ShareUtils.getString(this, "headimgurl", ""));
            }

            if (TextUtils.isEmpty(ShareUtils.getString(this, "nickname", ""))) {
                h5GameBean.setMyNickName("");
            } else {
                h5GameBean.setMyNickName(ShareUtils.getString(this, "nickname", ""));
            }

            h5GameBean.setMyScore("0");
            h5GameBean.setFriendScore(TextUtils.isEmpty(friendScore) ? "0" : friendScore);
            h5GameBean.setGameEndTime(gameEndTime);

            userInfo = new Gson().toJson(h5GameBean);
            Logger.json(userInfo);
            startGame();
        }

        //猜拳
        if ("cq".equals(gameName) || "fb".equals(gameName)) {
            userInfo = getIntent().getStringExtra(Constant.GAME_DATA);
            initWeb();
        }

    }


    /**
     * 初始化WebView
     */
    private void initWeb() {
        WebSettings webSettings = binding.webView.getSettings();
        // 让WebView能够执行javaScript
        webSettings.setJavaScriptEnabled(true);
        // 让JavaScript可以自动打开windows
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        // 将图片调整到合适的大小
        webSettings.setUseWideViewPort(true);
        // 支持内容重新布局,一共有四种方式
        // 默认的是NARROW_COLUMNS
        webSettings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.SINGLE_COLUMN);
        webSettings.setDomStorageEnabled(true);
        try {
            if (Build.VERSION.SDK_INT >= 16) {
                Class<?> clazz = binding.webView.getSettings().getClass();
                Method method = clazz.getMethod(
                        "setAllowUniversalAccessFromFileURLs", boolean.class);
                if (method != null) {
                    method.invoke(binding.webView.getSettings(), true);
                }
            }
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }

        String gameUrl = "";
        if ("xxl".equals(gameName)) {
            perScore = 5;
            gameUrl = BaseUrl.imageUrl + "/xxl/web-mobile/index.html";
        }

        if ("elsfk".equals(gameName)) {
            perScore = 10;
            gameUrl = BaseUrl.imageUrl + "/elsfk/web-mobile/index.html";
        }

        if ("cq".equals(gameName)) {
            gameUrl = "http://47.241.7.115:9977/";
        }

        if ("fb".equals(gameName)) {
            gameUrl = "http://47.241.7.115:9966/";
        }

        binding.webView.setWebViewClient(new WebViewClient());//防止加载网页时调起系统浏览器
        binding.webView.addJavascriptInterface(new JsApi(), "JsApi");
        binding.webView.loadUrl(gameUrl);

    }

    public class JsApi {

        /**
         * 获取自己的分数
         *
         * @param score
         */
        @JavascriptInterface
        public void getScore(String score) {
            myScore = score;
            Log.e("自己的分数：", score);
            if (!TextUtils.isEmpty(isWin)) {
                if (!TextUtils.isEmpty(score) && !"0".equals(score)) {
                    int randomScore = 0;
                    Random random = new Random();
                    if ("W".equals(isWin)) {
                        int level = (Integer.parseInt(myScore) - Integer.parseInt(friendScore)) / perScore;
                        if (level > 0) {
                            randomScore = random.nextInt(level);
                        }
                        friendScore = (Integer.parseInt(friendScore) + (randomScore * perScore)) + "";
                    } else {
                        if ("xxl".equals(gameName)) {
                            randomScore = random.nextInt(10) + 1;
                        } else {
                            randomScore = random.nextInt(3) + 1;
                        }
                        if ("0".equals(score) || TextUtils.isEmpty(score)) {
                            friendScore = (Integer.parseInt(myScore) + randomScore * perScore) + "";
                        } else {
                            if (Integer.parseInt(friendScore) > Integer.parseInt(myScore)) {
                                friendScore = (Integer.parseInt(friendScore) + randomScore * perScore) + "";
                            } else {
                                friendScore = (Integer.parseInt(myScore) + randomScore * perScore) + "";
                            }
                        }

                    }
                    onScoreChanged();
                }
            }
        }

        /**
         * 给H5传递对战双方信息
         *
         * @return
         */
        @JavascriptInterface
        public String getUserInfo() {
            return userInfo;
        }


        @JavascriptInterface
        public void gameResult(String json) {

            Intent intent = new Intent(GameActivity.this, GameResult2Activity.class);
            intent.putExtra(Constant.GAME_DATA, userInfo);
            intent.putExtra(Constant.GAME_NAME, gameName);
            intent.putExtra(Constant.GAME_RESULT,json);
            intent.putExtra(Constant.GAME_DEPOSIT,deposit);
            startActivity(intent);
            finish();

        }


        /**
         * 游戏结束
         */
        @JavascriptInterface
        public void close() {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if ("xxl".equals(gameName) || "elsfk".equals(gameName)) {
                        if (isFinish == false) {
                            isFinish = true;
                            randomResult();
                        }
                    }
                }
            });

        }
    }

    /**
     * 获取游戏结果
     */
    private void resultsBack() {

        // 传递参数调用
        runOnUiThread(new Runnable() {
            @Override
            public void run() {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    binding.webView.evaluateJavascript("javascript:resultsBack()", null);
                } else {
                    binding.webView.loadUrl("javascript:resultsBack()");
                }
            }
        });


    }


    /**
     * app端给H5传递好友分数
     *
     * @return
     */
    private void onScoreChanged() {
        // 传递参数调用
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Log.e("", "javascript:J2N.onScoreChanged(" + friendScore + ")");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    binding.webView.evaluateJavascript("javascript:J2N.onScoreChanged(" + friendScore + ")", null);
                } else {
                    binding.webView.loadUrl("javascript:J2N.onScoreChanged(" + friendScore + ")");
                }
            }
        });
    }

    /**
     * 提醒后台开始游戏了
     */
    private void startGame() {
        RetrofitManager.getApiService().startGame(gameLogId, ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<GameResultBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<GameResultBean> baseInfo) {
                        if (baseInfo.getData() != null) {
                            initWeb();
                            isWin = baseInfo.getData().getResult();
                        }
                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        hideLoading();
                        if (code == 401) {
                            LogoutUtils.logout(GameActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });
    }

    /**
     * 提交分数
     */
    private void submitScore() {
        RetrofitManager.getApiService().submitScore(gameLogId, TextUtils.isEmpty(myScore) ? "0" : myScore,
                ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<Object>(this) {

                    @Override
                    public void onSuccess(BaseInfo<Object> baseInfo) {

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        if (code == 401) {
                            LogoutUtils.logout(GameActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });

    }

    /**
     * 随机提交分数
     */
    private void randomResult() {
        if (TextUtils.isEmpty(isWin))
            return;
        showLoading(getResources().getString(R.string.requesting));
        RequstResultBean requstResultBean = new RequstResultBean();
        requstResultBean.setGameLogId(gameLogId);
        requstResultBean.setGameScore(TextUtils.isEmpty(myScore) ? "0" : myScore);
        requstResultBean.setRecScore(TextUtils.isEmpty(friendScore) ? "0" : friendScore);

        RetrofitManager.getApiService().randomResult(requstResultBean,
                ShareUtils.getString(this, "sessionId", ""))
                .compose(RxHelper.observableIO2Main(this))
                .subscribe(new BaseObserver<GameReslutBean>(this) {
                    @Override
                    public void onSuccess(BaseInfo<GameReslutBean> baseInfo) {
                        hideLoading();
                        if (baseInfo.getData() != null) {
                            Intent intent = new Intent(GameActivity.this, GameResultActivity.class);
                            intent.putExtra(Constant.GAME_DATA, baseInfo.getData());
                            intent.putExtra(Constant.GAME_NAME, gameName);
                            intent.putExtra(Constant.GAME_FRIEND_HEAD, friendHead);
                            intent.putExtra(Constant.GAME_DEPOSIT, deposit);
                            startActivity(intent);
                        }
                        finish();

                    }

                    @Override
                    public void onFailure(int code, String errorMsg) {
                        if (code == 401) {
                            LogoutUtils.logout(GameActivity.this);
                        } else {
                            showShortToast(errorMsg);
                        }
                    }
                });

    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
//                if (!TextUtils.isEmpty(gameLogId)) {
//                    if ("invite".equals(type)) {
//                        submitScore();
//                    }
//
//                }
//                binding.webView.clearCache(true);
//                binding.webView.clearHistory();
                binding.webView.pauseTimers();
                binding.webView.destroy();
                binding = null;
            }
        });
    }
}
