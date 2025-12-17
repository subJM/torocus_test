/*
 * @Author: pengjie
 * @Date: 2020-09-29 11:32:37
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-29 16:17:54
 * @Description:
 */
import {
  AdvertDetail,
  AdvertJumpType,
  AdvertListItem,
  AdvertListRequire,
  AdvertType,
} from './types/Advert';
import { Response } from '@/api/types/Response';
import Request from '@/utils/Request';

/**
 * 广告位列表
 * @param data
 */
export async function adverts(
  data: AdvertListRequire
): Promise<Response<AdvertListItem[]>> {
  return (
    await new Request().createAPI('/admin/advert/getAdvertList', 'GET', data)
  ).data;
}

/**
 * 获取广告详情信息
 * @param data
 */
export async function advertInfo(data: {
  advertId: string | number;
}): Promise<Response<AdvertDetail>> {
  return (await new Request().createAPI('/admin/advertMedia/page', 'GET', data))
    .data;
}

/**
 * 获取广告详情信息
 * @param data
 */
export async function advertVie(data: {
  advertId: string | number;
}): Promise<Response<AdvertDetail>> {
  return (await new Request().createAPI('/admin/advertMedia/page', 'GET', data))
    .data;
}

type advertJumpTypesResponse = Promise<Response<AdvertJumpType[]>>;
/**
 * 获取广告跳转链接的类型
 * @param data
 */
export async function advertJumpTypes() {
  return (
    await new Request().createAPI(
      'admin/advertMedia/getAdvertJumpType',
      'GET',
      null
    )
  ).data;
}
/**
 * 广告位保存
 * @param data
 */
export async function advertSave(data: {
  id?: string; // 修改有id，保存无id
  name: string;
  type: string;
  status: string;
  mediaSpecifications: string;
}): Promise<Response> {
  return (await new Request().createAPI('/admin/advert/store', 'POST', data))
    .data;
}

/**
 * 广告位删除
 * @param data: {
 *   id: string, // 多个逗号隔开
 * }
 */
export async function advertDel(data: { ids: string }): Promise<Response> {
  return (
    await new Request().createFormAPI('/admin/advert/remove', 'POST', data)
  ).data;
}

/**
 * 广告位图片新增 | 修改
 * @param data
 */
export async function advertMediaSave(data: {
  id?: string; // 修改有id，保存无id
  advertId: string; // 关联广告位id
  title: string; // 标题
  seq: number; // 顺序 默认0
  dataUrl: string; // 文件访问地址
  linkUrl: string; // 跳转地址
  jumpType: string; // 跳转类型
  jumpParams: string; // 跳转参数
}): Promise<Response> {
  return (
    await new Request().createAPI('/admin/advertMedia/store', 'POST', data)
  ).data;
}

/**
 * 广告位图片删除
 * @param data
 */
export async function advertMediaDel(data: {
  ids: string; // 多个， 逗号隔开
}): Promise<Response> {
  return (
    await new Request().createFormAPI('/admin/advertMedia/remove', 'POST', data)
  ).data;
}
// 广告分类
export async function advertTypes(): Promise<Response<any>> {
  return (
    await new Request().createAPI('admin/advert/getAdvertType', 'GET', null)
  ).data;
}
