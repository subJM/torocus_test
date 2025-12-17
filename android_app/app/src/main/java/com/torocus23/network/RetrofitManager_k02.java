package com.torocus23.network;


import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit封装
 */
public class RetrofitManager_k02
{
  private static final String TAG = "RetrofitManager_k02";
  private static ApiService_k02 mApiService, payApiService;

  /**
   * 单例模式
   */
  public static ApiService_k02 getApiService()
  {
    if (mApiService == null)
    {
      synchronized (RetrofitManager_k02.class)
      {
        if (mApiService == null)
        {
          mApiService = new RetrofitManager_k02().getRetrofit();
        }
      }
    }
    return mApiService;
  }

  public static void clear()
  {
    mApiService = null;
  }


  public ApiService_k02 getRetrofit()
  {
    // 初始化Retrofit
    ApiService_k02 ApiService = initRetrofit(initOkHttp()).create(ApiService_k02.class);
    return ApiService;
  }


  /**
   * 初始化Retrofit
   */
  private Retrofit initRetrofit(OkHttpClient client)
  {
    return new Retrofit.Builder()
      .client(client)
      .baseUrl(BaseUrl.url_k02)
      .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
      .addConverterFactory(GsonConverterFactory.create())
      .build();
  }

  /**
   * 初始化okhttp
   */
  private OkHttpClient initOkHttp()
  {
    return new OkHttpClient().newBuilder()
      .readTimeout(20, TimeUnit.SECONDS)//设置读取超时时间
      .connectTimeout(20, TimeUnit.SECONDS)//设置请求超时时间
      .writeTimeout(20, TimeUnit.SECONDS)//设置写入超时时间
      .addInterceptor(new Interceptor()
      {
        @Override
        public Response intercept(Chain chain) throws IOException
        {
          Request request = chain.request()
            .newBuilder()
            //.addHeader("accept", "application/json")
            //.addHeader("globle-language", ShareUtils.getString(MyApplication.getMyApplication(), "language", "ko_KR"))
            .build();
          return chain.proceed(request);
        }
      })
      .addInterceptor(new LogInterceptor())//添加打印拦截器
      .retryOnConnectionFailure(true)//设置出现错误进行重新连接。
      .build();
  }


}