/*
 * @Author: pengjie
 * @Date: 2020-08-26 15:10:19
 * @LastEditors: pengjie
 * @LastEditTime: 2020-11-06 15:32:32
 * @Description:
 */
import { IMenu, IMenuState } from '@/store/menu/types';

const list: IMenu[] = [
  {
    title: 'menu.home',
    name: 'home',
    iconType: 'home',
    permission: false,
  },
  {
    title: 'menu.user',
    name: 'UserList',
    iconType: 'user',
    permission: false,
    hideChildren: true,
    children: [{ title: '订单详情', name: 'OrderDetails' }],
  },
  {
    title: 'menu.admin',
    name: 'admin',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.agency',
    name: 'agency',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.agency_review',
    name: 'agencyReview',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.agency_user',
    name: 'agencyUser',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.rebate_log',
    name: 'rebateLog',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.RedPackets',
    name: 'RedPackets',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.UserLogs',
    name: 'UserLogs',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.UserGameList',
    name: 'UserGameList',
    iconType: 'shopping',
    permission: false,
  },
  {
    title: 'menu.TransactionRecords',
    name: 'TransactionRecords',
    iconType: 'shopping',
    permission: false,
  },
  {
    title: 'notice.notice',
    name: 'notice',
    iconType: 'shopping',
    permission: false,
  },
  {
    title: 'zchzlogs.zchzlogs',
    name: 'zchzLogs',
    iconType: 'shopping',
    permission: false,
  },
  {
    title: 'menu.mentionAudit',
    name: 'MentionAudit',
    iconType: 'shopping',
    permission: false,
  },
  {
    title: 'menu.withdrawalRebateConfig',
    name: 'WithdrawalRebateConfig',
    iconType: 'dollar',
    permission: false,
  },
  {
    title: 'menu.chatModeration',
    name: 'ChatModeration',
    iconType: 'message',
    permission: false,
  },
  // {
  //   title: "menu.AdvertList",
  //   name: "AdvertList",
  //   iconType: "bulb",
  //   hideChildren: true,
  //   children: [{ title: "广告详情", name: "advertInfo", hide: true }],
  // },
];
const agentList: IMenu[] = [
  {
    title: 'menu.home',
    name: 'home',
    iconType: 'home',
    permission: false,
  },
  {
    title: 'menu.user',
    name: 'UserList',
    iconType: 'user',
    permission: false,
    hideChildren: true,
    hide: true,
    children: [{ title: '订单详情', name: 'OrderDetails' }],
  },
  {
    title: 'menu.admin',
    name: 'admin',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.agency',
    name: 'agency',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.agency_review',
    name: 'agencyReview',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.agency_user',
    name: 'agencyUser',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.rebate_log',
    name: 'rebateLog',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.RedPackets',
    name: 'RedPackets',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.UserLogs',
    name: 'UserLogs',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.UserGameList',
    name: 'UserGameList',
    iconType: 'shopping',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.TransactionRecords',
    name: 'TransactionRecords',
    iconType: 'shopping',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.chatModeration',
    name: 'ChatModeration',
    iconType: 'message',
    permission: false,
    hide: true,
  },
  // {
  //   title: "menu.AdvertList",
  //   name: "AdvertList",
  //   iconType: "bulb",
  //   hideChildren: true,
  //   hide: true,
  //   children: [{ title: "广告详情", name: "advertInfo", hide: true }],
  // },
];
const secAgentList: IMenu[] = [
  {
    title: 'menu.home',
    name: 'home',
    iconType: 'home',
    permission: false,
  },
  {
    title: 'menu.user',
    name: 'UserList',
    iconType: 'user',
    permission: false,
    hideChildren: true,
    hide: true,
    children: [{ title: '订单详情', name: 'OrderDetails' }],
  },
  {
    title: 'menu.admin',
    name: 'admin',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.agency',
    name: 'agency',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.agency_review',
    name: 'agencyReview',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.agency_user',
    name: 'agencyUser',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.rebate_log',
    name: 'rebateLog',
    iconType: 'user',
    permission: false,
  },
  {
    title: 'menu.RedPackets',
    name: 'RedPackets',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.UserLogs',
    name: 'UserLogs',
    iconType: 'user',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.UserGameList',
    name: 'UserGameList',
    iconType: 'shopping',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.TransactionRecords',
    name: 'TransactionRecords',
    iconType: 'shopping',
    permission: false,
    hide: true,
  },
  {
    title: 'menu.chatModeration',
    name: 'ChatModeration',
    iconType: 'message',
    permission: false,
    hide: true,
  },
];

list.forEach((item, index) => f(item, index));
agentList.forEach((item, index) => f(item, index));
secAgentList.forEach((item, index) => f(item, index));

function f(item: IMenu, index: number, parent?: IMenu) {
  const key: string = String(index + 1);
  const itemKey = parent ? `${parent.key}-${key}` : key;
  if (parent) {
    if (!item.parentKeys) {
      if (parent && parent.parentKeys) {
        item.parentKeys = [...parent.parentKeys];
      } else {
        item.parentKeys = [];
      }
    }
    if (parent.key) {
      item.parentKeys.push(parent.key);
    }
  }
  item.key = itemKey;
  if (item.children) {
    item.children.forEach((i, inx) => {
      f(i, inx, item);
    });
  }
}

export const menuState: IMenuState = {
  list: list,
  agentList: agentList,
  secAgentList: secAgentList,
  openKeys: [], // 展开菜单的 key 数组
  selectedKey: '', // 选中菜单的 key 数组
  defaultOpenKeys: [], // 默认展菜单的 key 数组
  defaultSelectedKey: '', // 默认选中菜单的 key 数组
};
