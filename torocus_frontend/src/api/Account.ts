import {
  adminListRequire,
  LoginResponse,
  userGameListRequire,
  userWalletBittsLogRequire,
} from '@/api/types/Account';
import { Response } from '@/api/types/Response';
import { TableParam } from '@/entity/BaseTable';
import Request from '@/utils/Request';

/**
 * 管理员账号登录
 * @param data
 */

export async function login(data: {
  account: string; // 账号
  password: string; // 密码
  username?: string; // 账号
}) {
  return (await new Request().createFormAPI('admin/login', 'post', data)).data;
}

/**
 * 退出登录
 */
export async function logout(): Promise<Response> {
  return (await new Request().createAPI('admin/logout', 'get')).data;
}
//用户列表
export async function userpage(data: any) {
  return (await new Request().createAPI('admin/user/page', 'GET', data)).data;
}
export async function bitstatuschange(data: any) {
  return await new Request().createAPI(
    'admin/user/bitstatus/change',
    'GET',
    data
  );
}
// 提币设置
export async function setLimits(data: {
  userId: string;
  amountLimits: string | number;
}) {
  // return await new Request().createAPI(
  //   "admin/user/out/torocus/limits",
  //   "GET",
  //   data
  // );
  const res = await new Request().createAPI(
    'admin/user/out/torocus/limits',
    'GET',
    data
  );
  return res.data;
}

// 提币设置 1 允许提币 , 2 禁止提币
export async function setAllLimits(bitStatus: string | number) {
  const res = await new Request().createFormAPI(
    '/admin/user/operation',
    'POST',
    { bitStatus }
  );
  return res.data;
}

// status  0 全部禁用   1 全部启用
export async function allstatuschange(status: string | number) {
  const res = await new Request().createFormAPI(
    '/admin/user/allstatuschange ',
    'POST',
    { status }
  );
  return res.data;
}

/* 文件上传 */
export async function upload(data: {
  file: File;
  ruleCode: string;
}): Promise<Response<string>> {
  const form = new FormData();
  form.append('file', data.file);
  form.append('ruleCode', data.ruleCode);
  return (await new Request().createAPI('admin/file/upload', 'POST', form))
    .data;
}

/**
 * 获取管理员分页列表数据
 * @param data
 */
export async function adminList(data: adminListRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    accountAndNickName: data.accountAndNickname
      ? data.accountAndNickname
      : null,
  };
  const res = await new Request().createAPI(
    '/admin/sysUser/SysPage',
    'get',
    params
  );
  return res.data;
}
/**
 * 管理员删除
 */
export async function adminRemove(id: string) {
  const res = await new Request().createFormAPI(
    '/admin/sysUser/remove',
    'post',
    {
      id: id,
    }
  );
  return res.data;
}
/**
 * 管理员重置密码
 */
export async function adminResetPsd(id: string) {
  const res = await new Request().createFormAPI(
    '/admin/sysUser/resetPassword',
    'post',
    {
      id: id,
    }
  );
  return res.data;
}
/**
 * 管理员保存接口
 * @param data
 */
export async function adminSave(data: {
  account: string;
  nickName: string;
  id: string;
}) {
  const res = await new Request().createAPI(
    '/admin/sysUser/store',
    'post',
    data
  );
  return res.data;
}

// 管理员修改密码
export async function adminUpdatePwd(data: { oldPwd: string; newPwd: string }) {
  const res = await new Request().createFormAPI(
    '/admin/sysUser/modify/cypher',
    'post',
    data
  );
  return res.data;
}

/**
 * 获取用户游戏记录分页列表数据
 * @param data
 */
export async function userGameList(data: userGameListRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    phone: data.phone ? data.phone : null,
  };
  const res = await new Request().createAPI(
    '/admin/userGame/page',
    'get',
    data
  );
  return res.data;
}
/**
 * 获取会员登录日志分页列表数据
 * @param data
 */
export async function userLog(data: userGameListRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    phone: data.phone ? data.phone : null,
  };
  const res = await new Request().createAPI(
    '/admin/user/userLog',
    'get',
    params
  );
  return res.data;
}
/**
 * 获取个人红包流水分页列表数据
 * @param data
 */
export async function redPacketsGroup(data: userGameListRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    phoneNum: data.phone ? data.phone : null,
  };
  const res = await new Request().createAPI(
    '/redPacketsPrivate/privateRecord',
    'get',
    params
  );
  return res.data;
}
/**
 * 获取交易记录分页列表数据
 * @param data
 */
export async function userWalletBittsLog(data: userWalletBittsLogRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    phone: data.phone ? data.phone : null, //
    bitName: data.bitName ? data.bitName : null, //
    addr: data.addr ? data.addr : null, //
    startTime: data.startTime ? data.startTime : null, //
    endTime: data.endTime ? data.endTime : null, //
  };
  const res = await new Request().createAPI(
    '/admin/userWalletBittsLog/page',
    'get',
    params
  );
  return res.data;
}

//获取首页数据
export async function getInfo() {
  return (await new Request().createAPI('/admin/sysUser/getInfo', 'GET')).data;
}

//获取首页顶部数据
export async function getData() {
  return (await new Request().createAPI('/admin/sysUser/getData', 'GET')).data;
}

/**
 * 获取提现记录
 * @param data
 */
export async function withdrawCashList(data: userWalletBittsLogRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
  };
  const res = await new Request().createAPI(
    '/userWallet/withdrawCash/page',
    'get',
    params
  );
  return res.data;
}
// 提现
export async function withdrawCash(amount?: string) {
  const res = await new Request().createFormAPI(
    '/userWallet/withdrawCash',
    'post',
    { amount: amount }
  );
  return res.data;
}

/**
 * 资产划转记录
 * @param data
 */
export async function swapWalletLog(data: any) {
  const res = await new Request().createAPI(
    '/userWalletLog/swapWalletLog',
    'get',
    data
  );
  return res.data;
}
