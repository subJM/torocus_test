import { GoodsrListRequire } from './types/Goods';
import Request from '@/utils/Request';

/**
 * 获取云算力商品列表数据
 * @param data
 */
export async function yslGoodsList(data: GoodsrListRequire) {
  const res = await new Request().createAPI('admin/goods/page', 'get', data);
  return res.data;
}
// 云算力商品详情
export async function goodsView(GoodsId: number | string) {
  const res = await new Request().createAPI('admin/goods/goodsInfo', 'get', {
    goodsId: GoodsId,
  });
  return res.data;
}

export async function goodsSave(data: {
  commodity?: any;
  commoditySpec?: any;
  imgUrls?: string;
}) {
  return (await new Request().createAPI('/admin/goods/publish', 'POST', data))
    .data;
}

export async function goodsDelete(goodsIds: any) {
  return (
    await new Request().createFormAPI('/admin/goods/dgoods', 'POST', {
      goodsIds: goodsIds,
    })
  ).data;
}
