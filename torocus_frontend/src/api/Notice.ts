import { GoodsrListRequire } from './types/Goods';
import Request from '@/utils/Request';

/**
 * 获取数据
 * @param data
 */
export async function sysNotice() {
  const res = await new Request().createAPI('admin/sysNotice/read', 'get');
  return res.data;
}

export async function updateNotice(notice: string) {
  return (
    await new Request().createFormAPI('/admin/sysNotice/update', 'POST', {
      notice,
    })
  ).data;
}
