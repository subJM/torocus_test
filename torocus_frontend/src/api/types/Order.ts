import { ListRequire, ListResponse } from '@/api/types/Response';

/**
 * 订单筛选条件
 */
export interface OrderListRequire extends ListRequire {
  status?: number; // 搜索关键字
  startTime?: number | string; // 搜索关键字
  endTime?: number | string; // 搜索关键字
  orderSn?: string; // 搜索关键字
  userPhone?: number | string; // 搜索关键字
  orderSnOrUserPhone?: number | string;
}
