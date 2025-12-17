<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      :has-add="false"
      @filterChange="handleSearch"
    ></PHeader>
    <WTable
      ref="table"
      :get-table="getData"
      :columns="filters.type == 1 ? columns1 : columns"
    >
      <template slot="action" slot-scope="{ text, record }">
        <AButton type="link" class="m-btn" @click="handleClick(record)">
          {{ $t('agency.set_rate') }}
        </AButton>
      </template>
    </WTable>
    <UserRateEditor
      :visible.sync="addVisible"
      :data="modalData"
      @saved="handleSaved"
    ></UserRateEditor>
  </div>
</template>

<script lang="ts">
  import { agencyListRequire } from '@/api/types/Account';
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import { Table } from '@/utils/Table';
  import { userList } from '@/api/Agency';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';
  import UserRateEditor from '@/views/agency/components/UserRateEditor.vue';

  @Component({
    components: {
      PHeader,
      UserRateEditor,
    },
  })
  export default class User extends Vue {
    @Ref() readonly table!: any;

    filters: any = {
      type: null,
    };

    heardconfig = {
      nickName: {
        type: 'input',
        placeholder: 'agency.name', //账号/用户名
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
      // {
      //   title: "agency.agent_name", //所属代理
      //   dataIndex: "agentName",
      //   align: "center",
      //   // width: 315,
      // },
      {
        title: 'agency.level_1', //一级代理
        dataIndex: 'belongOneAgentId',
        align: 'center',
        // width: 315,
      },
      {
        title: 'agency.level_2', //二级代理
        dataIndex: 'belongTwoAgentId',
        align: 'center',
        // width: 315,
      },
      {
        title: 'home.company', //总公司
        dataIndex: 'belongHeadOfficeId',
        align: 'center',
        // width: 315,
      },
      {
        title: 'agency.date', //注册时间
        dataIndex: 'created',
        align: 'center',
        customRender: Table.customRenderTime,
        // width: 95,
      },
      {
        title: 'agency.rate', //分成比例
        dataIndex: 'rebateRate',
        align: 'center',
        customRender: Table.customRate,
        // width: 95,
      },
      {
        title: 'agency.total', //总局数
        dataIndex: 'totalGames',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.day_userG_games', //当天局数
        dataIndex: 'dayUserGames',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.total_consume', //总消耗
        dataIndex: 'totalConsume',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.day_consume', //当天消耗
        dataIndex: 'dayConsume',
        align: 'center',
        // width: 95,
      },
      {
        title: 'table.action', //操作
        key: 'action',
        align: 'center',
        fixed: 'right',
        // width: 80,
        scopedSlots: {
          customRender: 'action',
        },
      },
    ];

    columns1: Columns = [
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
        title: 'agency.level_1', //一级代理
        dataIndex: 'belongOneAgentId',
        align: 'center',
        // width: 315,
      },
      {
        title: 'agency.level_2', //二级代理
        dataIndex: 'belongTwoAgentId',
        align: 'center',
        // width: 315,
      },
      {
        title: 'home.company', //总公司
        dataIndex: 'belongHeadOfficeId',
        align: 'center',
        // width: 315,
      },
      {
        title: 'agency.date', //注册时间
        dataIndex: 'created',
        align: 'center',
        customRender: Table.customRenderTime,
        // width: 95,
      },
      {
        title: 'agency.rate', //分成比例
        dataIndex: 'rebateRate',
        align: 'center',
        customRender: Table.customRate,
        // width: 95,
      },
      {
        title: 'agency.total', //总局数
        dataIndex: 'totalGames',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.day_userG_games', //当天局数
        dataIndex: 'dayUserGames',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.total_consume', //总消耗
        dataIndex: 'totalConsume',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.day_consume', //当天消耗
        dataIndex: 'dayConsume',
        align: 'center',
        // width: 95,
      },
    ];

    /* 创建对话框*/
    addVisible: boolean = false;
    modalData: any = null;
    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: agencyListRequire) {
      // console.log(this.filters);
      // console.log(args);
      return await userList({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      // console.log(filters);
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }

    handleSaved() {
      this.table.updateTableData();
    }

    async handleClick(row: any) {
      this.modalData = row;
      this.addVisible = true;
    }

    created() {
      this.filters.type =
        Number(window.localStorage.getItem('torocusType')) == 1 ? 1 : 3;
    }
  }
</script>

<style lang="less"></style>
