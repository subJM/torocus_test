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
  import { agencyListRequire } from '@/api/types/Account';
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import { rebateLog } from '@/api/Agency';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';

  @Component({
    components: {
      PHeader,
    },
  })
  export default class RebateLog extends Vue {
    @Ref() readonly table!: any;

    filters: any = {
      gameType: 1,
    };

    heardconfig = {
      phone: {
        type: 'input',
        placeholder: 'table.phone', // 手机号
        value: null,
      },
      gameType: {
        type: 'select',
        placeholder: 'advert.type',
        value: 1,
        options: [
          { tname: 'table.in_game', value: 1 },
          { tname: 'table.out_game', value: 2 },
        ],
        noClear: true,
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
        title: 'agency.name', //姓名
        dataIndex: 'nickName',
        align: 'center',
        // width: 315,
      },
      {
        title: 'table.phone', //手机号
        dataIndex: 'phone',
        align: 'center',
        // width: 315,
      },
      {
        title: 'agency.game', //游戏
        dataIndex: 'gameName',
        align: 'center',
        // width: 315,
      },
      {
        title: 'agency.agent_name', //所属代理
        dataIndex: 'agentName',
        align: 'center',
        // width: 315,
      },
      {
        title: 'agency.win_or_lose', //输赢
        dataIndex: 'mStatus',
        align: 'center',
        // width: 95,
        customRender: Table.customGameRes,
      },
      {
        title: 'agency.deposit', //押金
        dataIndex: 'depositAmount',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.get_amount', //获得金额
        dataIndex: 'winAmount',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.superior_commission', //上级获得提成
        dataIndex: 'rcAmount',
        align: 'center',
        // width: 95,
      },
      {
        title: 'table.time', //时间
        dataIndex: 'gmtCreate',
        align: 'center',
        customRender: Table.customRenderTime,
        // width: 95,
      },
    ];

    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: agencyListRequire) {
      // console.log(this.filters);
      // console.log(args);
      return await rebateLog({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      // console.log(filters);
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }

    created() {
      this.filters.type =
        Number(window.localStorage.getItem('torocusType')) == 1 ? 1 : 3;
    }
  }
</script>

<style lang="less"></style>
