package com.brsx.torocus.common.util.usdt;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class NodeClient {
  private String base;
  private OkHttpClient client;
  private Gson gson;
  private MediaType mimeJson;
  private Logger logger;

  public static NodeClient mainNet(String apikey){
    return new NodeClient("https://api.trongrid.io", new Interceptor(){
      @Override public Response intercept(Chain chain) throws IOException{
        Request request = chain.request();
        request = request.newBuilder().addHeader("TRON-PRO-API-KEY", apikey).build();
        return chain.proceed(request);
      }
    });
  }

  public static NodeClient testNet(){
    return new NodeClient("https://api.shasta.trongrid.io");
  }

  public NodeClient(String uri){
    this(uri, null);
  }

  public NodeClient(String uri, Interceptor interceptor){
    base = uri;
    if(interceptor == null){
      client = new OkHttpClient();
    }else{
      client = new OkHttpClient.Builder().addInterceptor(interceptor).build();
    }
    gson = new Gson();
    mimeJson = MediaType.get("application/json; charset=utf-8");

    logger = LoggerFactory.getLogger(NodeClient.class);
  }


  public <T> T get(Class<T> clazz,String api) throws Exception{
    return get(clazz,api,new HashMap<String,String>());
  }

  public <T> T get(Class<T> clazz,String api,Map<String,String> params) throws Exception{
    HttpUrl.Builder urlBuilder = HttpUrl.parse(base).newBuilder().addPathSegments(api);
    params.forEach((k,v) -> urlBuilder.addQueryParameter(k,v));
    String url = urlBuilder.build().toString();
//    logger.info("get url: {}",new Object[]{url});
    Request req = new Request.Builder().url(url).build();
    Response rsp = client.newCall(req).execute();
    if(rsp.code() != 200) {
      logger.error("{} {}",new Object[]{rsp.code(),rsp.message()});
      throw new Exception("get error. check logs to find out details of the failure.");
    }
    String content = rsp.body().string();
//    logger.info("response: {}",new Object[]{content});
    return gson.fromJson(content,clazz);
  }


  public <T> T post(Class<T> clazz,String api) throws Exception{
    Map params = new HashMap<String,String>();
    return post(clazz,api,params);
  }

  public <T> T post(Class<T> clazz,String api,Object params) throws Exception{
    String url = HttpUrl.parse(base).newBuilder().addPathSegments(api).build().toString();
    String payload = gson.toJson(params);
//    logger.info("request: {}",new Object[]{payload});
    RequestBody body = RequestBody.create(mimeJson, payload);
    Request req = new Request.Builder().url(url).post(body).build();
    Response rsp = client.newCall(req).execute();
    if(rsp.code() != 200) {
      logger.error("err: {} {}",new Object[]{rsp.code(),rsp.message()});
      throw new Exception("post error. check logs to find out details of the failure.");
    }
    String content = rsp.body().string();
//    logger.info("response: {}",new Object[]{content});
    return gson.fromJson(content,clazz);
  }

  public JSONObject post(String api, Object params) throws Exception{
    String url = HttpUrl.parse(base).newBuilder().addPathSegments(api).build().toString();
    String payload = gson.toJson(params);
//    logger.info("request: {}",new Object[]{payload});
    RequestBody body = RequestBody.create(mimeJson, payload);
    Request req = new Request.Builder().url(url).post(body).build();
    Response rsp = client.newCall(req).execute();
    if(rsp.code() != 200) {
      logger.error("{} {}",new Object[]{rsp.code(),rsp.message()});
      throw new Exception("post error. check logs to find out details of the failure.");
    }
    String content = rsp.body().string();
    JSONObject orderObject = JSONObject.parseObject(content);
//    logger.info("response: {}",orderObject);
    return orderObject;
  }
}