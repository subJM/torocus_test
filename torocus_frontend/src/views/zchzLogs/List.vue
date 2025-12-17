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
  import { Component, Ref, Vue, Watch } from 'vue-property-decorator';
  import { ListRequire } from '@/api/types/Response';
  import { swapWalletLog } from '@/api/Account';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';

  @Component({
    components: {
      PHeader,
    },
  })
  export default class UserGameList extends Vue {
    @Ref() readonly table!: any;

    filters: any = {};

    heardconfig = {
      phone: {
        type: 'input',
        placeholder: 'table.phone',
        value: null,
      },
      type: {
        type: 'select',
        placeholder: 'zchzlogs.type',
        options: [
          { tname: 'zchzlogs.torocus_to_game', value: 'torocus_to_game' },
          { tname: 'zchzlogs.game_to_torocus', value: 'game_to_torocus' },
          { tname: 'zchzlogs.torocus_to_rebate', value: 'torocus_to_rebate' },
          { tname: 'zchzlogs.game_to_rebate', value: 'game_to_rebate' },
          { tname: 'zchzlogs.rebate_to_torocus', value: 'rebate_to_torocus' },
          { tname: 'zchzlogs.rebate_to_game', value: 'rebate_to_game' },
        ],
        noClear: true,
      },
    };

    @Watch('filters', {
      deep: true,
    })
    onFiltersChange() {
      // this.table.updateTableData();
    }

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
        title: 'table.phone',
        dataIndex: 'phone',
        align: 'center',
        // width: 315,
      },
      {
        title: 'zchzlogs.type',
        dataIndex: 'type',
        align: 'center',
        //   customRender: Table.customHzfs,
        // width: 315,
      },
      {
        title: 'transactionRecords.bitAmount',
        dataIndex: 'amount',
        align: 'center',
        // width: 315,
      },
      // {
      //   title: "zchzlogs.is_sucess",
      //   dataIndex: "winMan",
      //   align: "center",
      //   // width: 95,
      // },
      {
        title: 'table.time', //时间
        dataIndex: 'created',
        align: 'center',
        customRender: Table.customRenderTime,
        // width: 95,
      },
    ];

    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: ListRequire) {
      return await swapWalletLog({ ...args, ...this.filters });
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
