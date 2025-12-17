<!--
 * @Author: pengjie
 * @Date: 2020-09-10 09:45:30
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-10 09:59:51
 * @Description: 云算力订单
 -->
<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      :has-add="false"
      @filterChange="handleSearch"
    ></PHeader>
    <ATabs :default-active-key="null" @change="handleTabChange">
      <ATabPane :key="null" tab="全部"></ATabPane>
      <ATabPane :key="0" tab="待支付"></ATabPane>
      <ATabPane :key="-1" tab="审核中"></ATabPane>
      <ATabPane :key="3" tab="已完成"></ATabPane>
      <ATabPane :key="99" tab="已取消"></ATabPane>
    </ATabs>
    <WTable ref="table" :get-table="getData" :columns="columns">
      <template slot="action" slot-scope="{ text, record }">
        <APopconfirm
          v-if="text.payType == -1 && text.orderStatus == -1"
          title="确认收款?"
          @confirm="handleFinishPay(text.id)"
        >
          <AButton type="link" class="m-btn">
            确认收款
          </AButton>
        </APopconfirm>

        <ADivider
          v-if="text.payType == -1 && text.orderStatus == -1"
          type="vertical"
        />
        <!-- {{ text.payType }} * {{ text.orderStatus }} -->
        <AButton
          type="link"
          class="m-btn"
          @click="handleDetails(text.id)">
          >
          详情
        </AButton
        </AButton>
      </template>
    </WTable>
    <ShipmentsEditor
      :visible.sync="visible"
      @saved="handleSaved"
    ></ShipmentsEditor>
  </div>
</template>

<script lang="ts">
  import { Columns } from "@/components/types/ATable";
  import { Component, Prop, Ref, Vue, Watch } from "vue-property-decorator";
  import { finishPay, yslOrderList } from "@/api/Order";
  import { OrderListRequire } from "@/api/types/Order";
  import { Table } from "@/utils/Table";
  import ConstantField from "@/utils/ConstantFiled";
  import PHeader from "@/components/PHeader.vue";
  import ShipmentsEditor from "@/views/order/components/ShipmentsEditor.vue";

  @Component({
    components: { PHeader, ShipmentsEditor },
  })
  export default class OderList extends Vue {
    @Ref() readonly table!: any;

    filters: OrderListRequire = {};

    heardconfig = {
      orderSnOrUserPhone: {
        type: 'input',
        placeholder: '订单编号/买家手机号',
        value: null,
      },
      date: {
        type: 'datepickerBetween',
        label: '订单期间',
        option: {
          startTime: {
            placeholder: '', //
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

    @Watch('visible', {
      deep: true,
    })
    onVisibleChange() {
      this.table.updateTableData();
    }

    columns: Columns = [
      {
        title: '序号',
        width: 75,
        dataIndex: 'index',
        align: 'center',
        customRender: (text: string, record: object, index: number) =>
          `${index + 1}`,
      },
      {
        title: '订单编号',
        dataIndex: 'orderSn',
        align: 'center',
        // width: 315,
      },
      {
        title: '买家手机号',
        dataIndex: 'userPhone',
        align: 'center',
      },
      // {
      //   title: "类别",
      //   dataIndex: "linkPhone",
      //   align: "center",
      //   // width: 115,
      // },
      {
        title: '商品名称',
        dataIndex: 'goodsName',
        align: 'center',
        // width: 160,
      },
      {
        title: '数量',
        dataIndex: 'goodsNum',
        align: 'center',
        // width: 95,
      },
      {
        title: '交易金额（USDT）',
        dataIndex: 'orderAmount',
        align: 'center',
        // width: 95,
      },
      {
        title: '交易类型',
        dataIndex: 'orderType',
        align: 'center',
        // width: 95,
        customRender: Table.customPayType,
      },
      {
        title: '算力（T）',
        dataIndex: 'sl',
        align: 'center',
        // width: 95,
      },
      {
        title: '时间',
        dataIndex: 'gmtCreate',
        align: 'center',
        // width: 95,
        customRender: Table.customRenderDate,
      },
      {
        title: '状态',
        dataIndex: 'orderStatus',
        align: 'center',
        // width: 95,
        customRender: Table.customOrderStatus,
      },
      {
        title: '操作',
        key: 'action',
        align: 'center',
        fixed: 'right',
        // width: 80,
        scopedSlots: { customRender: 'action' },
      },
    ];

    handleSaved() {
      this.table.updateTableData();
    }

    handleSearch(filters: OrderListRequire) {
      this.filters = { ...this.filters, ...filters };
    }
    /**
     * 创建对话框
     */
    visible: boolean = false;
    /* 订单确认收款 */
    async handleFinishPay(id: number | string) {
      const res = await finishPay(id);
      if (res.code != 200) {
        this.$message.error(res.msg);
      }
      this.$message.success(res.msg);
      this.table.updateTableData();
    }
    //订单详情
    handleDetails(id: number | string) {
      // console.log(id);
      this.$router.push({
        path: `/order/${id}/Details`,
      });
    }

    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: OrderListRequire) {
      return await yslOrderList({ ...args, ...this.filters });
    }
    //tab切换
    handleTabChange(val: number) {
      if (val != null) {
        this.filters = { ...this.filters, ...{ status: val } };
      } else {
        this.$delete(this.filters, 'status');
      }
    }
  }
</script>

<style lang="less"></style>
