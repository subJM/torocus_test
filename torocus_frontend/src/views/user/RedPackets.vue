<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      :has-add="false"
      @filterChange="handleSearch"
    ></PHeader>
    <WTable ref="table" :get-table="getData" :columns="columns"></WTable>
  </div>
</template>

<script lang="ts">
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import { ListRequire } from '@/api/types/Response';
  import { redPacketsGroup } from '@/api/Account';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';

  @Component({
    components: {
      PHeader,
    },
  })
  export default class RedPackets extends Vue {
    @Ref() readonly table!: any;

    filters: any = {};

    heardconfig = {
      phone: {
        type: 'input',
        placeholder: 'table.phone',
        value: null,
      },
    };

    // @Watch("filters", {
    //   deep: true,
    // })
    // onFiltersChange() {
    //   this.table.updateTableData();
    // }

    columns: Columns = [
      {
        title: 'table.index',
        width: 75,
        dataIndex: 'index',
        align: 'center',
        customRender: (text: string, record: object, index: number) =>
          `${index + 1}`,
      },
      {
        title: 'redPackets.uPhone', //发红包用户
        dataIndex: 'uPhone',
        align: 'center',
        // width: 315,
      },
      {
        title: 'redPackets.ruPhone', //领红包用户
        dataIndex: 'ruPhone',
        align: 'center',
        // width: 315,
      },
      {
        title: 'redPackets.status', //是否领取
        dataIndex: 'status',
        align: 'center',
        // width: 315,
        customRender: Table.customRPStatus,
      },
      {
        title: 'redPackets.amount', //金额
        dataIndex: 'amount',
        align: 'center',
        // width: 315,
      },
      {
        title: 'redPackets.createdTime', //发放时间
        dataIndex: 'createdTime',
        align: 'center',
        customRender: Table.customRenderTime,
        // width: 95,
      },
      {
        title: 'redPackets.modifyedTime', //领取时间
        dataIndex: 'modifyedTime',
        align: 'center',
        customRender: Table.customRenderTime,
        // width: 315,
      },
    ];

    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: ListRequire) {
      // console.log(this.filters);
      // console.log(args);
      return await redPacketsGroup({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      // console.log(filters);
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }
  }
</script>

<style lang="less"></style>
