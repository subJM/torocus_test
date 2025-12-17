import { OrderListRequire } from './types/Order';
import Request from '@/utils/Request';

/**
 * 获取云算力订单列表数据
 * @param data
 */
export async function yslOrderList(data: OrderListRequire) {
  const res = await new Request().createAPI('admin/order/page', 'get', data);
  return res.data;
}
// 订单详情
export async function orderView(orderId: number | string) {
  const res = await new Request().createAPI('admin/order/view', 'get', {
    orderId: orderId,
  });
  return res.data;
}
// 订单确认收款
export async function finishPay(orderId: number | string) {
  const res = await new Request().createFormAPI(
    'admin/order/finishPay',
    'post',
    {
      orderId: orderId,
    }
  );
  return res.data;
}
