/*
 * @Author: pengjie
 * @Date: 2021-01-14 16:14:42
 * @LastEditors: pengjie
 * @LastEditTime: 2021-01-15 14:53:25
 * @Description:
 */

import { ListRequire, ListResponse } from '@/api/types/Response';
import Request from '@/utils/Request';

/**
 * 提币审核筛选条件
 */
export interface MentionAuditRequire extends ListRequire {
  addr?: string; // 搜索关键字
  startTime?: number | string; // 搜索关键字
  endTime?: number | string; // 搜索关键字
  phone?: number | string; // 搜索关键字
  bitCode?: number | string;
}

/**
 * 获取提币审核列表数据
 * @param data
 */
export async function mentionAuditList(data: MentionAuditRequire) {
  const res = await new Request().createAPI(
    '/admin/bit/trans/out/page',
    'get',
    data
  );
  return res.data;
}
// 审批  1同意2拒绝
export async function transAudit(data: {
  logId: number | string;
  code: number;
}) {
  const res = await new Request().createFormAPI(
    '/admin/bit/trans/handle',
    'post',
    data
  );
  return res.data;
}

/**
 * 获取数据
 * @param data
 */
export async function mentionAuditData() {
  const res = await new Request().createAPI('/admin/bit/trans/census', 'get');
  return res.data;
}
