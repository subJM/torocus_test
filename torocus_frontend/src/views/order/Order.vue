<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      :has-add="false"
      @filterChange="handleSearch"
    ></PHeader>
    <ATabs default-active-key="1">
      <ATabPane key="1" tab="全部"></ATabPane>
      <ATabPane key="2" tab="待支付"></ATabPane>
      <ATabPane key="3" tab="待发货"></ATabPane>
      <ATabPane key="4" tab="待收货"></ATabPane>
      <ATabPane key="5" tab="已完成"></ATabPane>
      <ATabPane key="6" tab="已取消"></ATabPane>
      <ATabPane key="7" tab="众筹中"></ATabPane>
      <ATabPane key="8" tab="拼团中"></ATabPane>
    </ATabs>
    <WTable ref="table" :get-table="list" :columns="columns">
      <template slot="action" slot-scope="{ text, record }">
        <AButton
          type="link"
          class="m-btn"
          @click="handleDetails(text)">
          >
          详情
        </AButton
        </AButton>
        <ADivider type="vertical" />
        <AButton
          type="link"
          class="m-btn"
          @click="handleSend(text)">
          >
          发货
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
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  // import { supplierList } from "@/api/Supplier";
  import { ListRequire } from '@/api/types/Response';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';
  import ShipmentsEditor from '@/views/order/components/ShipmentsEditor.vue';

  @Component({
    components: { PHeader, ShipmentsEditor },
  })
  export default class OderList extends Vue {
    @Ref() readonly table!: any;

    filters: any = {};

    heardconfig = {
      keyword: {
        type: 'input',
        placeholder: '订单编号/买家手机号',
        value: null,
      },
      type: {
        type: 'select',
        placeholder: '类别',
        value: null,
        options: [
          { value: 1, name: '云算力' },
          { value: 2, name: '拼团' },
          { value: 3, name: '众筹' },
          { value: 4, name: '认养' },
          { value: 5, name: '商城' },
        ],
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
        dataIndex: 'name',
        align: 'center',
        // width: 315,
      },
      {
        title: '买家手机号',
        dataIndex: 'linkMan',
        align: 'center',
      },
      {
        title: '类别',
        dataIndex: 'linkPhone',
        align: 'center',
        // width: 115,
      },
      {
        title: '商品名称',
        dataIndex: 'address',
        align: 'center',
        // width: 160,
      },
      {
        title: '数量',
        dataIndex: 'cooperateNum',
        align: 'center',
        // width: 95,
      },
      {
        title: '交易金额（USDT）',
        dataIndex: 'cooperateNum4',
        align: 'center',
        // width: 95,
      },
      {
        title: '算力（T）',
        dataIndex: 'cooperateNum3',
        align: 'center',
        // width: 95,
      },
      {
        title: '时间',
        dataIndex: 'cooperateNum2',
        align: 'center',
        // width: 95,
        customRender: Table.customRenderDate,
      },
      {
        title: '状态',
        dataIndex: 'cooperateNum1',
        align: 'center',
        // width: 95,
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
    list: any = [{ id: 'sfds1', name: '1' }];

    handleSaved() {
      this.table.updateTableData();
    }

    handleSearch(filters: any) {
      this.filters = { ...this.filters, ...filters };
    }
    /**
     * 创建对话框
     */
    visible: boolean = false;
    /* 发货 */
    handleSend(text: any) {
      // console.log(text);
      // this.modalData = { id: text.id };
      this.visible = true;
    }
    //
    handleDetails() {
      this.$router.push({
        name: 'OrderDetails',
      });
    }

    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: ListRequire) {
      // return await supplierList({ ...args, ...this.filters });
    }
  }
</script>

<style lang="less"></style>
