package com.torocus23.network;

import com.torocus23.model.BaseInfo;
import com.torocus23.model.K01_CoinToGameMoney;
import com.torocus23.model.K01_GameMoneyToCoin;
import com.torocus23.model.K01_Token;
import com.torocus23.model.K01_UserInfo;
import com.torocus23.model.K01_changeLog;
import com.torocus23.model.K01_gameLog;
import com.torocus23.model.K01_installURL;

import java.util.List;

import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface ApiService_k02
{
  //===========================================K01=======================================
  //授权登录
  @POST("user/auth/token")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo<K01_Token>> auth_token(
    @Field("accessKey") String accessKey,
    @Field("userID") String userID,
    @Field("userPhone") String userPhone,
    @Field("userWalletAddress") String userWalletAddress,
    @Field("sign") String sign);

  //重新获得登录token
  @POST("user/auth/refresh")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo<K01_Token>> refresh(
    @Field("token") String token);

  //退出登录
  @POST("user/auth/logout")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo> logout(
    @Field("token") String token);

  //用户信息
  @POST("user/info")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo<K01_UserInfo>> user_info(@Field("token") String token);


  //硬币转游戏币
  @POST("user/CoinToGameMoney")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo<K01_CoinToGameMoney>> CoinToGameMoney(
    @Field("token") String token,
    @Field("coin") String coin,
    @Field("gameMoney") String gameMoney);

  //游戏币转硬币
  @POST("user/GameMoneyToCoin")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo<K01_GameMoneyToCoin>> GameMoneyToCoin(
    @Field("token") String token,
    @Field("gameMoney") String gameMoney,
    @Field("coin") String coin);

  //更改日志
  @POST("user/changeLog")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo<K01_changeLog>> changeLog(
    @Field("token") String token,
    @Field("logNumber") String logNumber);

  //游戏日志
  @POST("user/gameLog")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo<List<K01_gameLog>>> gameLog(
    @Field("token") String token,
    @Field("count") String count);


  @POST("user/installURL")
  @FormUrlEncoded
  io.reactivex.Observable<BaseInfo<K01_installURL>> installURL(
          @Field("token") String token
  );

}
