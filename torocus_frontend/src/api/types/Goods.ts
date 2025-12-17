import { ListRequire, ListResponse } from '@/api/types/Response';

/**
 * 商品筛选条件
 */
export interface GoodsrListRequire extends ListRequire {
  status?: number; // 1销售中2售罄3仓库中
  type?: number | string; // 1云算力商品
  goodsName?: string; // 商品名称
}
export interface ProductIn {
  id?: string;
  sn?: string; // 商品编码
  name?: string; // 商品名称
  typeId?: string; // 商品类型  1
  thumbImageUrl?: string; // 商品缩略图
  goodsImgUrls?: string; // 商品轮播图
  goodsDesc?: string; // 商品描述，富文本
  descId?: string; // 描述id
  salePrice?: number; // 销售价
  marketPrice?: number; // 划线价
  sales?: number; // 销量
  nowStockNum?: number; // 剩余库存
  status?: number; // 审核状态 0待审核  1通过  2上架  3 下架
  dummySales?: number; // 虚拟销量
  pageView?: number; // 访问量
  upperTime?: string | number; // 上架时间
  lowerTime?: string | number; // 下架时间
  gmtCreate?: string | number; // 创建时间
  gmtModified?: string | number; // 修改时间
  specId?: string; // 规格id
  specName?: string; // 规格名称
  specCostPrice?: number; // 成本价
  specStockNow?: number; // 剩余库存
  specStockTotal?: number; // 库存总数
  isShelves?: 0 | 1; // 是否上架
  saleType?: number;
}
