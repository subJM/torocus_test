/*
 * @Author: pengjie
 * @Date: 2020-08-24 10:05:59
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-03 12:13:26
 * @Description:
 */
export interface User {
  expire: string;
  sessionId: string;
  userName: string;
}

export interface IParam {
  username: string;
  password: string;
}
