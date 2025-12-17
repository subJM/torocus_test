package com.torocus23.network;


import com.torocus23.base.MyApplication;
import com.torocus23.util.ShareUtils;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Retrofit封装
 */
public class RetrofitManager {
    private static final String TAG = "RetrofitManager";
    private static ApiService mApiService,payApiService;
    /**
     * 单例模式
     */
    public static ApiService getApiService() {
        if (mApiService == null) {
            synchronized (RetrofitManager.class) {
                if (mApiService == null) {
                    mApiService = new RetrofitManager().getRetrofit();
                }
            }
        }
        return mApiService;
    }

    public static void clear(){
        mApiService = null;
    }


    public ApiService getRetrofit() {
        // 初始化Retrofit
        ApiService ApiService = initRetrofit(initOkHttp()).create(ApiService.class);
        return ApiService;
    }



    /**
     * 初始化Retrofit
     */
    private Retrofit initRetrofit(OkHttpClient client) {
        Gson gson = new GsonBuilder()
                .setLenient()
                .create();
        return new Retrofit.Builder()
                .client(client)
                .baseUrl(BaseUrl.url)
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                // 先尝试以字符串解析，兼容部分文本/空响应
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    /**
     * 初始化okhttp
     */
    private OkHttpClient initOkHttp() {
        return new OkHttpClient().newBuilder()
                .readTimeout(30, TimeUnit.SECONDS)//设置读取超时时间 (개발 환경: 30초, 프로덕션: 60초)
                .connectTimeout(15, TimeUnit.SECONDS)//设置请求超时时间 (개발 환경: 15초, 프로덕션: 30초)
                .writeTimeout(30, TimeUnit.SECONDS)//设置写入超时时间 (개발 환경: 30초, 프로덕션: 60초)
                .retryOnConnectionFailure(true)//连接失败时重试
                .followRedirects(true)//跟随重定向
                .followSslRedirects(true)//跟随SSL重定向
                .connectionPool(new okhttp3.ConnectionPool(10, 5, TimeUnit.MINUTES))//连接池设置
                .addInterceptor(new Interceptor() {
                    @Override
                    public Response intercept(Chain chain) throws IOException {
                        String language = ShareUtils.getString(MyApplication.getMyApplication(), "language", "ko_KR");
                        String sessionId = ShareUtils.getString(MyApplication.getMyApplication(), "sessionId", "");

                        Request.Builder builder = chain.request()
                                .newBuilder()
                                .addHeader("accept", "application/json")
                                .addHeader("globle-language", language);

                        // 如果调用方未显式传入 sessionId 头，则自动补充，避免 401 超时
                        if (chain.request().header("sessionId") == null && sessionId != null && sessionId.length() > 0) {
                            builder.addHeader("sessionId", sessionId);
                        }

                        Request request = builder.build();
                        Response response = chain.proceed(request);

                        // 将空/"null" JSON 响应体转换为安全的空包裹，避免 Gson 报错
                        if (response.body() != null) {
                            MediaType mediaType = response.body().contentType();
                            boolean isJson = mediaType != null && mediaType.subtype() != null && mediaType.subtype().toLowerCase().contains("json");
                            String peek = response.peekBody(1024 * 1024).string();
                            if (isJson && (peek == null || peek.trim().isEmpty() || "null".equalsIgnoreCase(peek.trim()))) {
                                String safe = "{\"code\":200,\"msg\":\"\",\"ok\":true,\"data\":null}";
                                ResponseBody newBody = ResponseBody.create(response.body().contentType(), safe);
                                return response.newBuilder().body(newBody).build();
                            }
                        }
                        return response;
                    }
                })
                .addInterceptor(new LogInterceptor())//添加打印拦截器
                .retryOnConnectionFailure(true)//设置出现错误进行重新连接。
                .build();
    }


}