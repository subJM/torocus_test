import moment from 'moment';
import VueI18n from 'vue-i18n';
const i18n = new VueI18n({
  locale:
    window.localStorage.getItem('t_language') == 'en_US'
      ? 'en_US"'
      : window.localStorage.getItem('t_language') == 'ko'
        ? 'ko'
        : 'zh-cn',
  messages: {
    'ko': require('@/common/lang/ko'),
    'zh-cn': require('@/common/lang/zh-cn'),
    'en_US': require('@/common/lang/en'),
  },
});

export const Table = {
  // 自定义渲染显示浮点数，保留两位小数
  customRenderPrice: (value: number | string, row: object, index: number) => {
    if (Number.isNaN(Number(value))) {
      return '-';
    }
    return Number(value).toFixed(2);
  },

  customRenderTime: (
    value: string | number | null,
    row: object,
    index: number
  ) => {
    if (value) {
      return moment(value).format('YYYY-MM-DD HH:mm:ss');
    }
    return '-';
  },

  customRenderDate: (
    value: string | number | null,
    row: object,
    index: number
  ) => {
    if (value) {
      value = Number(value);
      return moment(value).format('YYYY-MM-DD');
    }
    return '-';
  },

  customRate: (value: number | null, row: object, index: number) => {
    if (value) {
      // let val = Math.floor(value * 100);
      const val = Math.round(value * 10000) / 100;
      return `${val}%`;
    } else if (value === 0) {
      return '0';
    }
    return '-';
  },
  /* 账号状态 */
  customStatus: (value: number | null, row: object, index: number) => {
    if (value === 1) {
      return '启用';
    }
    return '禁用';
  },
  /* 交易状态  */
  customInoutType: (
    value: number | string | null,
    row: object,
    index: number
  ) => {
    switch (value) {
      case '1':
        return i18n.t('table.record'); //"转入记录"
      case '2':
        return i18n.t('table.transfer_record'); //"转出记录"
      case '33':
        return i18n.t('table.transfer_game'); //"充值到游戏"
      default:
        return '-';
    }
  },
  /* 红包领取状态 0 未领取 1 领取 */
  customRPStatus: (
    value: number | string | null,
    row: object,
    index: number
  ) => {
    switch (Number(value)) {
      case 0:
        return i18n.t('table.unreceived'); //"未领取"
      case 1:
        return i18n.t('table.received'); //"领取"
      case 2:
        return i18n.t('table.expired'); //"已过期"
      default:
        return '-';
    }
  },
  /* 订单状态 0 待支付 1 待发货 2 已发货 3 已完成 99 取消 */
  customOrderStatus: (value: number | null, row: object, index: number) => {
    switch (value) {
      case 0:
        return '待支付';
      case 1:
        return '待发货';
      case 2:
        return '已发货';
      case 3:
        return '已完成';
      case 99:
        return '取消';
      default:
        return '-';
    }
  },
  /* 交易类型 */
  customPayType: (value: number | null, row: object, index: number) => {
    switch (Number(value)) {
      case -1:
        return '线下支付';
      default:
        return '线上支付';
    }
  },
  /* 游戏输赢 */
  customGameRes: (value: number | null, row: object, index: number) => {
    switch (value) {
      case 2:
        return i18n.t('table.lose'); //"输"
      case 1:
        return i18n.t('table.win'); //"赢"
      default:
        return '-'; //
    }
  },
  /* 一级代理状态 0禁用 1 正常 */
  customRenderStatusL1: (value: number | null, row: object, index: number) => {
    switch (value) {
      case 0:
        return i18n.t('table.ban'); //"停止"
      case 1:
        return i18n.t('table.normal'); //"正常"
      default:
        return '-';
    }
  },
  /* 二级代理状态 1 通过  2 待审核     3驳回 */
  customRenderStatusL2: (value: number | null, row: object, index: number) => {
    switch (value) {
      case 2:
        return i18n.t('table.wait'); //"待审核"
      case 1:
        return i18n.t('table.pass'); //"通过"
      case 3:
        return i18n.t('table.refuse'); //"拒绝"
      default:
        return '-';
    }
  },
  /* 是否禁用提币 0 下架 1 上架 */
  customBitstatus: (value: string | null, row: object, index: number) => {
    switch (value) {
      case '1':
        return i18n.t('user.no');
      case '2':
        return i18n.t('user.is');
      default:
        return '-';
    }
  },
  /* 划转方式  */
  customHzfs: (value: string | null, row: object, index: number) => {
    switch (value) {
      case 'torocus_to_game':
        return i18n.t('zchzlogs.torocus_to_game');
      case 'game_to_torocus':
        return i18n.t('zchzlogs.game_to_torocus');
      case 'torocus_to_rebate':
        return i18n.t('zchzlogs.torocus_to_rebate');
      case 'game_to_rebate':
        return i18n.t('zchzlogs.game_to_rebate');
      case 'rebate_to_torocus':
        return i18n.t('zchzlogs.rebate_to_torocus');
      case 'rebate_to_game':
        return i18n.t('zchzlogs.rebate_to_game');
      default:
        return '-';
    }
  },
  /* 提币审核状态  */
  customMentionAuditStatus: (
    value: string | null,
    row: object,
    index: number
  ) => {
    switch (value) {
      case 'waitsh':
        return i18n.t('real.audit'); //"待审核"
      case 'success':
        return i18n.t('real.pass'); //"同意"
      case 'reject':
        return i18n.t('real.reject'); //"拒绝"
      default:
        return '-';
    }
  },
};
