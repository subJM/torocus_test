package com.torocus23.util;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import androidx.core.content.FileProvider;

import com.torocus23.R;
import com.torocus23.event.CancelUpdateEvent;
import com.torocus23.event.LogoutEvent;
import com.torocus23.view.UpdateDialog;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 检查版本更新
 */
public class UpdateAppManager {

    // 下载应用存放全路径
    private String FILE_NAME = "";
    // 准备安装新版本应用标记
    private static final int INSTALL_TOKEN = 1;
    //Log日志打印标签
    private static final String TAG = "Update";

    private Context context;
    //获取新版APK的默认地址
    private String apk_path = "";
    // 下载应用的进度条
    private ProgressDialog progressDialog;

    //新版本号和描述语言
    private int update_versionCode;
    private String update_describe;

    public UpdateAppManager(Context context) {
        this.context = context;
    }


    /**
     * 从服务器获得更新信息
     * @param isForcedUpdating  是否强制更新
     * @param downUrl 下载地址
     */
    public void getUpdateMsg(boolean isForcedUpdating, String message, String downUrl) {
        // URL 정리 (앞뒤 공백 제거)
        if (!TextUtils.isEmpty(downUrl)) {
            apk_path = downUrl.trim();
        } else {
            apk_path = "";
        }
        
        Log.d(TAG, "Update Info - Forced: " + isForcedUpdating + ", URL: " + apk_path);
        
        if (TextUtils.isEmpty(message)) {
            update_describe = "";
        } else {
            update_describe = message;
        }

        // Android 10+에서는 외부 저장소 접근 방식이 변경됨
        // getExternalFilesDir()를 사용하면 권한 없이도 사용 가능
        // sdCardExist 체크는 제거 (getExternalFilesDir은 항상 사용 가능)

        if(!TextUtils.isEmpty(message)){
            message = message.replace("\\n","\n");
        }

        showNoticeDialog(isForcedUpdating, message);
    }


    /**
     * 显示提示更新对话框
     */
    private void showNoticeDialog(boolean isForcedUpdating, String message) {
        if (isForcedUpdating) {
            UpdateDialog.Builder builder = new UpdateDialog.Builder(context);
            builder.add(context.getResources().getString(R.string.new_version), message, context.getResources().getString(R.string.update_now), context.getResources().getString(R.string.cancel)).create().show();
            builder.setOnItemClickListener(new UpdateDialog.Builder.OnItemClickListener() {
                @Override
                public void onClick() {
                    startDownloadOrMarket();
                }
                @Override
                public void onCancel() {
                    EventBus.getDefault().post(new LogoutEvent());
                }
            });
        } else {
            UpdateDialog.Builder builder = new UpdateDialog.Builder(context);
            builder.add(context.getResources().getString(R.string.new_version), message, context.getResources().getString(R.string.update_now), context.getResources().getString(R.string.update_cancel)).create().show();
            builder.setOnItemClickListener(new UpdateDialog.Builder.OnItemClickListener() {
                @Override
                public void onClick() {
                    startDownloadOrMarket();
                }

                @Override
                public void onCancel() {
                    EventBus.getDefault().post(new CancelUpdateEvent());
                }
            });
        }
    }
    
    /**
     * 다운로드 URL이 있으면 직접 다운로드, 없으면 Google Play로 이동
     */
    private void startDownloadOrMarket() {
        Log.d(TAG, "startDownloadOrMarket - apk_path: [" + apk_path + "]");
        
        // URL이 http 또는 https로 시작하는지 확인
        if (!TextUtils.isEmpty(apk_path) && 
            (apk_path.toLowerCase().startsWith("http://") || apk_path.toLowerCase().startsWith("https://"))) {
            Log.d(TAG, "Starting direct APK download from: " + apk_path);
            showDownloadDialog();
        } else {
            Log.d(TAG, "No valid download URL, redirecting to Google Play");
            showGooglePlayStore();
        }
    }
    /**
     * 跳转GooglePlay更新
     */
    public void showGooglePlayStore()
    {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse("market://details?id=" + "com.torocus23"));
        //intent.setPackage(GoogleMarket.GOOGLE_PLAY);//这里对应的是谷歌商店，跳转别的商店改成对应的即可
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        } else {//没有应用市场，通过浏览器跳转到Google Play
            Intent intent2 = new Intent(Intent.ACTION_VIEW);
            intent2.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + "com.torocus23"));
            if (intent2.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(intent2);
            }
        }

    }


    /**
     * 显示下载进度对话框
     */
    public void showDownloadDialog() {

        progressDialog = new ProgressDialog(context);
        progressDialog.setTitle(context.getResources().getString(R.string.downloading)+"...");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);

        new downloadAsyncTask().execute();
    }

    /**
     * 下载新版本应用
     */
    private class downloadAsyncTask extends AsyncTask<Void, Integer, Integer> {

        @Override
        protected void onPreExecute() {
            Log.e(TAG, "执行至--onPreExecute");
            progressDialog.show();
        }

        @Override
        protected Integer doInBackground(Void... params) {

            Log.e(TAG, "执行至--doInBackground");

            URL url;
            HttpURLConnection connection = null;
            InputStream in = null;
            FileOutputStream out = null;
            try {
                url = new URL(apk_path);
                connection = (HttpURLConnection) url.openConnection();

                in = connection.getInputStream();
                long fileLength = connection.getContentLength();

                // Android 10+ 호환: getExternalFilesDir 사용 (권한 불필요)
                File downloadDir = context.getApplicationContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (downloadDir == null) {
                    // 대체 경로 사용
                    downloadDir = context.getApplicationContext().getFilesDir();
                }
                
                if (downloadDir == null) {
                    Log.e(TAG, "Cannot access download directory!");
                    return null;
                }
                
                // 디렉토리 생성
                if (!downloadDir.exists()) {
                    downloadDir.mkdirs();
                }
                
                FILE_NAME = new File(downloadDir, "chronomancer_update.apk").getAbsolutePath();
                File file = new File(FILE_NAME);
                if (file.exists()) {
                    file.delete();
                }

                out = new FileOutputStream(file);//为指定的文件路径创建文件输出流
                byte[] buffer = new byte[1024 * 1024];
                int len = 0;
                long readLength = 0;

                Log.e(TAG, "执行至--readLength = 0");

                while ((len = in.read(buffer)) != -1) {

                    out.write(buffer, 0, len);//从buffer的第0位开始读取len长度的字节到输出流
                    readLength += len;

                    int curProgress = (int) (((float) readLength / fileLength) * 100);

                    Log.e(TAG, "当前下载进度：" + curProgress);

                    publishProgress(curProgress);

                    if (readLength >= fileLength) {

                        Log.e(TAG, "执行至--readLength >= fileLength");
                        break;
                    }
                }

                out.flush();
                return INSTALL_TOKEN;

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (out != null) {
                    try {
                        out.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }

                if (connection != null) {
                    connection.disconnect();
                }
            }
            return null;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {

            Log.e(TAG, "异步更新进度接收到的值：" + values[0]);
            progressDialog.setProgress(values[0]);
        }

        @Override
        protected void onPostExecute(Integer integer) {

            progressDialog.dismiss();//关闭进度条
            //安装应用
            installApp();
        }
    }

    /**
     * 安装新版本应用
     */
    private void installApp() {
        File appFile = new File(FILE_NAME);
        if (!appFile.exists()) {
            Log.e(TAG, "APK file not found: " + FILE_NAME);
            ToastUtils.showShortToast(context, "APK 파일을 찾을 수 없습니다.");
            return;
        }
        
        try {
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.addCategory(Intent.CATEGORY_DEFAULT);
            install.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                // Android 7.0+ FileProvider 사용
                Uri apkUri = FileProvider.getUriForFile(
                    context, 
                    "com.torocus23.provider", 
                    appFile
                );
                install.setDataAndType(apkUri, "application/vnd.android.package-archive");
            } else {
                // Android 7.0 미만
                install.setDataAndType(Uri.fromFile(appFile), "application/vnd.android.package-archive");
            }
            
            // Android 8.0+ 설치 권한 확인
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                boolean canInstall = context.getPackageManager().canRequestPackageInstalls();
                if (!canInstall) {
                    // 설치 권한 요청
                    Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                    intent.setData(Uri.parse("package:" + context.getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try {
                        context.startActivity(intent);
                        ToastUtils.showShortToast(context, "설치 권한을 허용해주세요.");
                    } catch (ActivityNotFoundException e) {
                        Log.e(TAG, "Cannot open install permission settings", e);
                        ToastUtils.showShortToast(context, "설정에서 설치 권한을 허용해주세요.");
                    }
                    return;
                }
            }
            
            context.startActivity(install);
            Log.d(TAG, "Install intent started successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error installing APK", e);
            ToastUtils.showShortToast(context, "설치 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

}
