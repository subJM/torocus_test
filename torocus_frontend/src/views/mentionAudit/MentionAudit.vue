<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      :has-add="false"
      :btn-lable="$t('tranRecord.export')"
      @filterChange="handleSearch"
      @btnClick="handleExport"
    ></PHeader>
    <!-- <div class="statistical_box">
      <div class="statistical_box-item">
        {{ $t("tranRecord.USDT_total_recharge") }}：{{
          data ? data.usdtInAmountTotal : "-"
        }}
      </div>
      <div class="statistical_box-item">
        {{ $t("tranRecord.USDT_today_recharge") }}：{{
          data ? data.usdtInAmountToday : "-"
        }}
      </div>
      <div class="statistical_box-item">
        {{ $t("tranRecord.USDT_total_mention") }}：{{
          data ? data.usdtOutAmountTotal : "-"
        }}
      </div>
      <div class="statistical_box-item">
        {{ $t("tranRecord.USDT_today_mention") }}：{{
          data ? data.usdtOutAmountToday : "-"
        }}
      </div>
    </div> -->
    <!-- <div class="statistical_box">
      <div class="statistical_box-item">
        {{ $t("tranRecord.FIL_total_recharge") }}：{{
          data ? data.filInAmountTotal : "-"
        }}
      </div>
      <div class="statistical_box-item">
        {{ $t("tranRecord.FIL_today_recharge") }}：{{
          data ? data.filInAmountToday : "-"
        }}
      </div>
      <div class="statistical_box-item">
        {{ $t("tranRecord.FIL_total_mention") }}：{{
          data ? data.filOutAmountTotal : "-"
        }}
      </div>
      <div class="statistical_box-item">
        {{ $t("tranRecord.FIL_today_mention") }}：{{
          data ? data.filOutAmountToday : "-"
        }}
      </div>
    </div> -->
    <WTable ref="table" :get-table="getData" :columns="columns">
      <template slot="action" slot-scope="{ text, record }">
        <template v-if="text.status == 'waitsh'">
          <!-- <a-popconfirm
            :title="$t('real.auditpass') + '?'"
            @confirm="handletransAudit(text.id, 1)"
          >
            <a-button type="link" class="m-btn">{{ $t("real.pass") }}</a-button>
          </a-popconfirm>
          <a-divider type="vertical" />
          <a-popconfirm
            :title="$t('real.auditnopass') + '?'"
            @confirm="handletransAudit(text.id, 2)"
          >
            <a-button type="link" class="m-btn">{{
              $t("real.reject")
            }}</a-button>
          </a-popconfirm> -->
          <AButton
            :loading="loading"
            type="link"
            class="m-btn"
            @click="handletransAudit(text.id, 1, `${$t('real.auditpass')}?`)"
          >
            {{ $t('real.pass') }}
          </AButton>

          <ADivider type="vertical" />

          <AButton
            <a-button
            :loading="loading"
            type="link"
            class="m-btn"
            @click="handletransAudit(text.id, 2, `${$t('real.auditnopass')}?`)"
          >
            >
            {{ $t('real.reject') }}
          </AButton>
        </template>
        <span v-else>
          -
        </span>
      </template>
    </WTable>
  </div>
</template>

<script lang="ts">
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import {
    mentionAuditData,
    mentionAuditList,
    MentionAuditRequire,
    transAudit,
  } from '@/api/MentionAudit';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';

  @Component({
    components: { PHeader },
  })
  export default class MentionAudit extends Vue {
    @Ref() readonly table!: any;

    filters: MentionAuditRequire = {};
    data: any = null;

    heardconfig = {
      phone: {
        type: 'input',
        placeholder: 'table.phone', //请输入手机号
        value: null,
      },
      addr: {
        type: 'input',
        placeholder: 'tranRecord.address', //地址
        value: null,
      },
      bitCode: {
        type: 'select',
        placeholder: 'tranRecord.bit_type', //币种 - 4개 코인만: USDT_TRC20, TRX, CNM, BNB
        value: null,
        options: [
          { desc: 'USDT_TRC20', value: 'USDT_TRC20' },
          { desc: 'CNM', value: 'CNM' },
          { desc: 'BNB', value: 'BNB' },
          { desc: 'TRX', value: 'TRX' },
        ],
      },
      date: {
        type: 'datepickerBetween',
        label: 'table.time', //期间
        option: {
          startTime: {
            // placeholder: this.$i18n.t("order.date"), //
            value: '',
          },
          endTime: {
            placeholder: '', //
            value: '',
          },
        },
      },
    };

    @Watch('filters', {
      deep: true,
    })
    onFiltersChange() {
      this.table.updateTableData();
    }

    columns: Columns = [
      {
        title: 'table.index', //序号
        width: 75,
        dataIndex: 'index',
        align: 'center',
        customRender: (text: string, record: object, index: number) =>
          `${index + 1}`,
      },
      {
        title: 'tranRecord.user', //用户
        dataIndex: 'phone',
        align: 'center',
        // width: 315,
      },
      {
        title: 'tranRecord.address', // 地址
        dataIndex: 'fromAddr',
        align: 'center',
        // width: 160,
      },
      {
        title: 'tranRecord.in_address', // 到账地址
        dataIndex: 'toAddr',
        align: 'center',
        // width: 160,
      },
      {
        title: 'tranRecord.bit_type', //币种
        dataIndex: 'bitName',
        align: 'center',
        // width: 95,
      },
      {
        title: 'tranRecord.money', //金额
        dataIndex: 'bitAmount',
        align: 'center',
        width: 110,
      },
      {
        title: 'table.status', //状态
        dataIndex: 'status',
        align: 'center',
        width: 95,
        customRender: Table.customMentionAuditStatus,
      },
      {
        title: 'tranRecord.time', //时间
        dataIndex: 'created',
        align: 'center',
        width: 159,
        customRender: Table.customRenderTime,
      },
      {
        title: 'btn.action', //操作
        key: 'action',
        align: 'center',
        // fixed: "right",
        // width: 80,
        scopedSlots: { customRender: 'action' },
      },
    ];

    handleSearch(filters: MentionAuditRequire) {
      this.filters = { ...this.filters, ...filters };
    }

    handleExport() {
      const filter = JSON.parse(JSON.stringify(this.filters));
      let params = '';
      for (const key in filter) {
        params += `${key}=${filter[key]}&`;
      }
      const link = document.createElement('a');
      link.style.display = 'none';
      link.target = '_blank';
      link.href = `${process.env.VUE_APP_URL}/admin/bit/trans/out/page/export${
        params != '' ? `?${params}` : ''
      }`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link); // 下载完成移除元素
    }

    created() {
      // this.getShowData();
    }

    /*   code 1同意2拒绝 */
    // async handletransAudit(id: number | string, status: number) {
    //   let res = await transAudit({ logId: id, code: status });
    //   if (res.code != 200) {
    //     return this.$message.error(res.msg);
    //   }
    //   this.$message.success(res.msg);
    //   this.table.updateTableData();
    // }
    loading: boolean = false;
    /*   code 1同意2拒绝 */
    handletransAudit(id: number | string, status: number, msg: string) {
      const that = this;
      this.$confirm({
        title: msg,
        async onOk() {
          that.loading = true;
          const res = await transAudit({ logId: id, code: status });
          that.loading = false;
          if (res.code != 200) {
            return that.$message.error(res.msg);
          }
          that.$message.success(res.msg);
          that.table.updateTableData();
        },
        onCancel() {
          console.log('Cancel');
        },
      });
    }

    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: MentionAuditRequire) {
      return await mentionAuditList({ ...args, ...this.filters });
    }
    //
    async getShowData() {
      const res = await mentionAuditData();
      if (res.code != 200) {
        return this.$message.error(res.msg);
      }
      this.data = res.data;
    }
  }
</script>

<style lang="less" scoped>
  .statistical_box {
    margin: 15px auto;
    width: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;

    &-item {
      padding: 10px 15px;
      width: 210px;
      text-align: center;
      border: 1px solid #ccc;
      border-radius: 5px;
    }
  }
</style>
