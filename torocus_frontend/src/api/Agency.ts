/*
 * @Author: pengjie
 * @Date: 2020-10-26 11:14:58
 * @LastEditors: pengjie
 * @LastEditTime: 2020-11-03 10:10:50
 * @Description:
 */
import { agencyListRequire, rebateLogRequire } from '@/api/types/Account';
import { Response } from '@/api/types/Response';
import { TableParam } from '@/entity/BaseTable';
import Request from '@/utils/Request';

/**
 * 获取代理分页列表数据
 */
export async function agencyList(data: agencyListRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    type: data.type ? data.type : null,
    nickName: data.nickName ? data.nickName : null,
  };
  const res = await new Request().createAPI(
    '/admin/sysUser/page',
    'get',
    params
  );
  return res.data;
}
/**
 * 代理保存接口
 * type:类型 2 一级代理 3 二级代理 user用户
 */
export async function agencySave(data: {
  phone?: string;
  nickName?: string;
  id?: string;
  rebateRate?: number;
  type?: number;
}) {
  const res = await new Request().createAPI(
    '/admin/sysUser/addOrUpdate',
    'post',
    data
  );
  return res.data;
}
/**
 * 获取代理用户分页列表数据
 * 账号类型：1 管理员 3 二级代理
 */
export async function userList(data: agencyListRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    type: data.type ? data.type : null,
    nickName: data.nickName ? data.nickName : null,
  };
  const res = await new Request().createAPI(
    '/admin/sysUser/userPage',
    'get',
    params
  );
  return res.data;
}

/**
 * 获取游戏流水分页列表数据
 */
export async function rebateLog(data: rebateLogRequire) {
  // let params = {
  //     pageNo: data.pageNo,
  //     pageSize: data.pageSize,
  //     phone: data.phone ? data.phone : null,
  //     // nickName: data.nickName ?
  //     //     data.nickName : null,
  // };
  const res = await new Request().createAPI(
    '/sysUserRebateLog/page',
    'get',
    data
  );
  return res.data;
}

// 设置用户分成比例
export async function setUserRate(data: { id?: string; rebateRate?: number }) {
  const res = await new Request().createAPI(
    '/admin/sysUser/updateUser',
    'post',
    data
  );
  return res.data;
}
/**
 * 修改代理用户状态
 * status:状态：0 禁用 1 启用
 * module:1 修改一级代理状态 2 修改二级代理状态
 */
export async function updateStatus(data: {
  id?: number | string;
  module?: number | string;
  status?: number | string;
}) {
  const res = await new Request().createFormAPI(
    '/admin/sysUser/updateStatus',
    'post',
    data
  );
  return res.data;
}
// 重新提交二级代理审核
export async function resubmit(data: { id?: number | string }) {
  const res = await new Request().createFormAPI(
    '/admin/sysUser/resubmit',
    'post',
    data
  );
  return res.data;
}

/**
 * 获取代理审核分页列表数据
 */
export async function agencyReview(data: agencyListRequire) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    nickName: data.nickName ? data.nickName : null,
  };
  const res = await new Request().createAPI(
    '/admin/sysUser/agentPage',
    'get',
    params
  );
  return res.data;
}

// 根据一级代理获取二级代理列表数据
export async function agencyById(data: any) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    id: data.id,
  };
  const res = await new Request().createAPI(
    '/admin/sysUser/getTwoAgent',
    'get',
    params
  );
  return res.data;
}

// 根据二级代理获取用户列表数据
export async function getUserListById(data: any) {
  const params = {
    pageNo: data.pageNo,
    pageSize: data.pageSize,
    id: data.id,
  };
  const res = await new Request().createAPI(
    '/admin/sysUser/getUserList',
    'get',
    params
  );
  return res.data;
}
// 修改代理信息
export async function updateAgent(data: {
  id?: string;
  phone?: number | string;
  nickName?: number | string;
}) {
  const res = await new Request().createAPI(
    '/admin/sysUser/updateAgent',
    'post',
    data
  );
  return res.data;
}
