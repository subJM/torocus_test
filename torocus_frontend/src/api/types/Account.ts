/*
 * @Author: pengjie
 * @Date: 2020-09-11 18:26:52
 * @LastEditors: pengjie
 * @LastEditTime: 2020-11-02 11:05:41
 * @Description:
 */
import { ListRequire, ListResponse } from '@/api/types/Response';

/**
 * 登录请求所需参数
 */
export interface LoginRequire {
  account: string; // 账号
  username?: string; // 账号
  password: string; // 密码
}

/**
 * 登录后返回的 data 数据
 */
export interface LoginResponse {
  expire: string;
  sessionId: string;
  userName?: string;
  user?: {
    email: string;
    fullname: string;
  };
}

/**
 * 管理员请求所需参数
 */
export interface adminListRequire extends ListRequire {
  account?: string; // 账号
  accountAndNickname?: string; // 账号
}

//用户游戏记录;
export interface userGameListRequire extends ListRequire {
  phone?: string; //
  gameType: number;
}

//交易记录;
export interface userWalletBittsLogRequire extends ListRequire {
  phone?: string; //
  bitName?: string; //
  addr?: string; //
  startTime?: number; //
  endTime?: number; //
}

// 代理
export interface agencyListRequire extends ListRequire {
  type?: string | number; // 账号类型：1 管理员 2 一级代理 3 二级代理
  nickName?: string; // 用户名
}

// 游戏流水
export interface rebateLogRequire extends ListRequire {
  phone?: string; //
  gameType: number;
}
