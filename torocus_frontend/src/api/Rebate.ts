import Request from '@/utils/Request';

export async function getWithdrawalRebateConfig() {
  return (
    await new Request().createAPI('/admin/rebate/withdrawal/config', 'GET')
  ).data;
}

export async function saveWithdrawalRebateConfig(payload: {
  enabled: string;
  rates: string; // JSON string: {"store":50,"distributor":30,"hq":20}
  minMargin?: string;
}) {
  return (
    await new Request().createAPI(
      '/admin/rebate/withdrawal/config',
      'POST',
      payload
    )
  ).data;
}
