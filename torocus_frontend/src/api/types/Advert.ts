/*
 * @Author: pengjie
 * @Date: 2020-09-28 09:37:20
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-29 11:49:15
 * @Description:
 */
import { TableParam } from '@/entity/BaseTable';

export interface AdvertListFilter {
  title?: string;
  type?: string;
  status?: number;
}

export interface AdvertListRequire extends TableParam {
  name?: string;
  status?: number | ''; // 状态
  type?: string; // 类型
}

export interface AdvertListItem {
  id: string;
  name: string;
  type: string;
  typeName: string;
  status: number;
  mediaSpecifications: string;
  gmtCreate: number;
  gmtModified: number;
}

export interface AdvertDetail {
  id: string;
  name: string;
  type: string;
  typeName: string;
  status: number;
  mediaSpecifications: string;
  gmtCreate: number;
  gmtModified: number;
  advertMediaList: Array<AdvertMedia>;
}

export interface AdvertMedia {
  id: string;
  advertId: string; // 关联广告位id
  title: string; // 标题
  seq: number; // 顺序 默认0
  dataUrl: string; // 文件访问地址
  linkUrl: string; // 跳转链接
  jumpType: string; // 链接类型
  jumpTypeName: string; // 链接类型名称
  jumpParams: string; // 链接参数
}

export interface AdvertJumpType {
  name: string;
  key: string;
}
export interface AdvertType {
  name: string;
  key: string;
}
