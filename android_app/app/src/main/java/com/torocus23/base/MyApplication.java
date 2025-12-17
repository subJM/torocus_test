package com.torocus23.base;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.multidex.MultiDex;

import com.orhanobut.logger.AndroidLogAdapter;
import com.orhanobut.logger.FormatStrategy;
import com.orhanobut.logger.Logger;
import com.orhanobut.logger.PrettyFormatStrategy;
import com.torocus23.im.model.DaoMaster;
import com.torocus23.im.model.DaoSession;
import com.torocus23.util.LanguageUtil;
import com.torocus23.util.ShareUtils;

import net.sqlcipher.database.SQLiteDatabase;

import org.greenrobot.greendao.database.Database;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

//import cn.jiguang.api.JCoreInterface;
//import cn.jpush.android.api.JPushInterface;


public class MyApplication extends Application {

    private static final String TAG = "MyApplication";
    private static final String DB_ENCRYPTION_KEY = "torocus-secure-key";
    private static final long INIT_TIMEOUT_MS = 10000; // 10 seconds timeout

    private static boolean debug = false;

    private static MyApplication myApplication;
    private DaoSession daoSession;
    private volatile boolean isInitialized = false;
    private CountDownLatch initLatch = new CountDownLatch(1);
    private HandlerThread initThread;
    private Handler initHandler;
    private Handler mainHandler;

    public static MyApplication getMyApplication() {
        synchronized (MyApplication.class) {
            if (myApplication == null) {
                myApplication = new MyApplication();
            }
            return myApplication;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        myApplication = this;
        mainHandler = new Handler(Looper.getMainLooper());
        
        // Initialize language and logger on main thread (lightweight operations)
        String language = ShareUtils.getString(this,"language","en_US");
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            LanguageUtil.changeAppLanguage(this, language);
        }
        initLogger();

        // Start background initialization thread
        initThread = new HandlerThread("AppInitThread");
        initThread.start();
        initHandler = new Handler(initThread.getLooper());
        
        // Perform heavy initialization on background thread
        initHandler.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Log.d(TAG, "Starting database initialization on background thread");
                    // Load SQLCipher libraries (heavy operation)
                    try {
                        SQLiteDatabase.loadLibs(MyApplication.this);
                        Log.d(TAG, "SQLCipher libraries loaded");
                    } catch (UnsatisfiedLinkError e) {
                        Log.e(TAG, "Failed to load SQLCipher native libraries, using fallback", e);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to load SQLCipher libraries", e);
                    }
                    
                    // Initialize GreenDao database
                    initGreenDao();
                    Log.d(TAG, "GreenDao initialized successfully");
                    
                    // Mark initialization as complete
                    isInitialized = true;
                    initLatch.countDown();
                    Log.d(TAG, "Database initialization completed");
                } catch (Exception e) {
                    Log.e(TAG, "Failed to initialize database", e);
                    // Try fallback initialization without encryption
                    try {
                        initGreenDaoWithoutEncryption();
                        isInitialized = true;
                        Log.d(TAG, "Database initialized without encryption (fallback)");
                    } catch (Exception fallbackError) {
                        Log.e(TAG, "Fallback initialization also failed", fallbackError);
                    }
                    // Still count down to prevent deadlock
                    initLatch.countDown();
                }
            }
        });

//        JPushInterface.setDebugMode(true); 	// 设置开启日志,发布时请关闭日志
//        JPushInterface.init(this); // 初始化 JPush
//        JCoreInterface.testCountryCode("us");
    }
    
    /**
     * 初始化GreenDao,直接在Application中进行初始化操作
     * This method is now called on a background thread
     */
    private void initGreenDao() {
        DaoMaster.DevOpenHelper helper = new DaoMaster.DevOpenHelper(this, "torocus.db");
        Database database;
        try {
            database = helper.getEncryptedWritableDb(DB_ENCRYPTION_KEY);
        } catch (Exception encryptionError) {
            Log.e(TAG, "Failed to open encrypted database, falling back to plain DB", encryptionError);
            database = helper.getWritableDb();
        }
        DaoMaster daoMaster = new DaoMaster(database);
        daoSession = daoMaster.newSession();
    }
    
    /**
     * Fallback initialization without encryption
     * Used when SQLCipher fails to load
     */
    private void initGreenDaoWithoutEncryption() {
        DaoMaster.DevOpenHelper helper = new DaoMaster.DevOpenHelper(this, "torocus.db");
        Database database = helper.getWritableDb();
        DaoMaster daoMaster = new DaoMaster(database);
        daoSession = daoMaster.newSession();
    }

    /**
     * Get DaoSession, waiting for initialization if necessary
     * @return DaoSession instance, or null if initialization failed
     */
    public DaoSession getDaoSession() {
        if (!isInitialized) {
            // Wait for initialization to complete (with timeout)
            try {
                boolean completed = initLatch.await(INIT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                if (!completed) {
                    Log.e(TAG, "Database initialization timeout after " + INIT_TIMEOUT_MS + "ms");
                    return null;
                }
            } catch (InterruptedException e) {
                Log.e(TAG, "Interrupted while waiting for database initialization", e);
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return daoSession;
    }
    
    /**
     * Check if database is initialized
     * @return true if initialized, false otherwise
     */
    public boolean isDatabaseInitialized() {
        return isInitialized && daoSession != null;
    }
    
    @Override
    public void onTerminate() {
        super.onTerminate();
        if (initThread != null) {
            initThread.quitSafely();
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }


    private void initLogger() {
        FormatStrategy formatStrategy = PrettyFormatStrategy.newBuilder()
                .showThreadInfo(true)      //（可选）是否显示线程信息。 默认值为true
                .methodCount(2)               // （可选）要显示的方法行数。 默认2
                .methodOffset(0)               // （可选）设置调用堆栈的函数偏移值，0的话则从打印该Log的函数开始输出堆栈信息，默认是0
                .tag("Torocus")                  //（可选）每个日志的全局标记。 默认PRETTY_LOGGER（如上图）
                .build();


        Logger.addLogAdapter(new AndroidLogAdapter(formatStrategy) {
            @Override
            public boolean isLoggable(int priority, @Nullable String tag) {
                return isDebug();//false:不打印日志  true:打印日志
            }
        });
    }


    public static boolean isDebug() {
        return debug;
    }

}
