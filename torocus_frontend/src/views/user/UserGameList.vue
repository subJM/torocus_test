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
  import { Table } from '@/utils/Table';
  import { userGameList } from '@/api/Account';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';

  @Component({
    components: {
      PHeader,
    },
  })
  export default class UserGameList extends Vue {
    @Ref() readonly table!: any;

    filters: any = {
      gameType: 1,
    };

    heardconfig = {
      phone: {
        type: 'input',
        placeholder: 'table.phone',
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
        title: 'userGame.gameName', //游戏
        dataIndex: 'gameName',
        align: 'center',
        // width: 315,
      },
      {
        title: 'userGame.startMan', //发起人
        dataIndex: 'startMan',
        align: 'center',
        // width: 315,
      },
      {
        title: 'userGame.joinMan', //参与人
        dataIndex: 'joinMan',
        align: 'center',
        // width: 315,
      },
      {
        title: 'userGame.winMan', //赢家
        dataIndex: 'winMan',
        align: 'center',
        // width: 95,
      },
      {
        title: 'table.time', //时间
        dataIndex: 'startTime',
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
      return await userGameList({ ...args, ...this.filters });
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
