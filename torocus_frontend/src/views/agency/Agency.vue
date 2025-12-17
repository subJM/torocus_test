<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      @filterChange="handleSearch"
      @add="handleAdd"
    ></PHeader>
    <WTable
      ref="table"
      :get-table="getData"
      :columns="filters.type == 1 ? columns : columns1"
    >
      <template slot="action" slot-scope="{ text, record }">
        <template v-if="filters.type == 1">
          <AButton type="link" class="m-btn" @click="handleClick(record)">
            {{ $t('agency.set_rate') }}
          </AButton>
          <ADivider type="vertical" />
          <AButton type="link" class="m-btn" @click="handleEdit(record)">
            {{ $t('btn.edit') }}
          </AButton>
          <ADivider type="vertical" />
          <APopconfirm
            v-if="record.status == 1"
            :title="$t('agency.ban_msg')"
            :ok-text="$t('btn.ok')"
            :cancel-text="$t('btn.cancel')"
            @confirm="handleUpdate(record.id, 0)"
          >
            <AButton type="link" class="m-btn">
              {{ $t('agency.ban') }}
            </AButton>
          </APopconfirm>
          <APopconfirm
            v-else
            :title="$t('agency.lift_ban_msg')"
            :ok-text="$t('btn.ok')"
            :cancel-text="$t('btn.cancel')"
            @confirm="handleUpdate(record.id, 1)"
          >
            <AButton type="link" class="m-btn">
              {{ $t('agency.lift_ban') }}
            </AButton>
          </APopconfirm>
        </template>
        <template v-else>
          <template v-if="record.status == 1">
            <AButton type="link" class="m-btn" @click="handleClick(record)">
              {{ $t('agency.set_rate') }}
            </AButton>
            <ADivider type="vertical" />
            <AButton type="link" class="m-btn" @click="handleEdit(record)">
              {{ $t('btn.edit') }}
            </AButton>
          </template>

          <template v-else-if="record.status == 3">
            <AButton type="link" class="m-btn" @click="handleClick(record)">
              {{ $t('agency.edit') }}
            </AButton>
            <ADivider type="vertical" />
            <APopconfirm
              :title="$t('agency.resubimit_msg')"
              :ok-text="$t('btn.ok')"
              :cancel-text="$t('btn.cancel')"
              @confirm="handleResubmit(record.id)"
            >
              <AButton type="link" class="m-btn">
                {{ $t('agency.resubimit') }}
              </AButton>
            </APopconfirm>
          </template>
          <span v-else>
            -
          </span>
        </template>
      </template>
      <template slot="twoAgentNumber" slot-scope="{ text, record }">
        <AButton type="link" class="m-btn" @click="handleShow(record)">
          {{ text }}
        </AButton>
      </template>
      <template slot="user" slot-scope="{ text, record }">
        <AButton type="link" class="m-btn" @click="handleShowUser(record)">
          {{ text }}
        </AButton>
      </template>
    </WTable>
    <AgencyEditor
      :visible.sync="addVisible"
      :data="modalData"
      @saved="handleSaved"
    ></AgencyEditor>
    <LowerAgent
      :id="checkId"
      :visible.sync="visible"
      @show="handleShowUser"
    ></LowerAgent>
    <UserList :id="checkUId" :visible.sync="uVisible"></UserList>
    <UpdateEditor
      :visible.sync="editVisible"
      :data="modalData"
      @saved="handleSaved"
    ></UpdateEditor>
  </div>
</template>

<script lang="ts">
  import { agencyList, resubmit, updateStatus } from '@/api/Agency';
  import { agencyListRequire } from '@/api/types/Account';
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import { Table } from '@/utils/Table';
  import AgencyEditor from '@/views/agency/components/AgencyEditor.vue';
  import ConstantField from '@/utils/ConstantFiled';
  import LowerAgent from '@/views/agency/components/LowerAgent.vue';
  import PHeader from '@/components/PHeader.vue';
  import UpdateEditor from '@/views/agency/components/UpdateEditor.vue';
  import UserList from '@/views/agency/components/UserList.vue';

  @Component({
    components: {
      PHeader,
      AgencyEditor,
      LowerAgent,
      UserList,
      UpdateEditor,
    },
  })
  export default class Admin extends Vue {
    @Ref() readonly table!: any;

    filters: any = {
      type: 1,
    };

    heardconfig = {
      nickName: {
        type: 'input',
        placeholder: 'agency.phone_name', //姓名/手机号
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
        width: 70,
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
        width: 90,
        customRender: Table.customRate,
      },
      {
        title: 'agency.level', //代理级别
        dataIndex: 'typeName',
        align: 'center',
        width: 95,
      },
      {
        title: 'agency.next_level_num', //二级代理数量
        dataIndex: 'twoAgentNumber',
        align: 'center',
        scopedSlots: {
          customRender: 'twoAgentNumber',
        },
        width: 75,
      },
      {
        title: 'agency.user_num', //用户数量
        dataIndex: 'userNumber',
        align: 'center',
        width: 75,
      },
      {
        title: 'agency.day_user_num', //当天新增用户数量
        dataIndex: 'dayUserNumber',
        align: 'center',
        width: 75,
      },
      {
        title: 'agency.total', //总局数
        dataIndex: 'totalGames',
        align: 'center',
        width: 75,
      },
      {
        title: 'agency.day_num', //用户每天局数
        dataIndex: 'dayUserGames',
        align: 'center',
        width: 75,
      },
      {
        title: 'agency.income', //总收入
        dataIndex: 'totalMoney',
        align: 'center',
        width: 75,
      },
      {
        title: 'agency.day_income', //当天收入
        dataIndex: 'dayIncome',
        align: 'center',
        width: 75,
      },
      {
        title: 'table.status', //状态
        dataIndex: 'status',
        align: 'center',
        customRender: Table.customRenderStatusL1,
        width: 75,
      },
      {
        title: 'table.action', //操作
        key: 'action',
        align: 'center',
        fixed: 'right',
        width: 140,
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
        title: 'agency.inv_code', //推荐码
        dataIndex: 'inviteCode',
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
        title: 'agency.level', //代理等级
        dataIndex: 'typeName',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.user_num', //用户数量
        dataIndex: 'userNumber',
        align: 'center',
        // width: 95,
        scopedSlots: {
          customRender: 'user',
        },
      },
      {
        title: 'agency.day_user_num', //当天新增用户数量
        dataIndex: 'dayUserNumber',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.total', //总局数
        dataIndex: 'totalGames',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.day_num', //用户每天局数
        dataIndex: 'dayUserGames',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.income', //总收入
        dataIndex: 'totalMoney',
        align: 'center',
        // width: 95,
      },
      {
        title: 'agency.day_income', //当天收入
        dataIndex: 'dayIncome',
        align: 'center',
        // width: 95,
      },
      {
        title: 'table.status', //状态
        dataIndex: 'status',
        align: 'center',
        customRender: Table.customRenderStatusL2,
        // width: 95,
      },
      {
        title: 'table.action', //操作
        key: 'action',
        align: 'center',
        fixed: 'right',
        width: 140,
        scopedSlots: {
          customRender: 'action',
        },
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
      return await agencyList({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      // console.log(filters);
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }
    /* 新增代理 */
    handleAdd() {
      this.modalData = null;
      this.addVisible = true;
    }
    handleClick(row: any) {
      this.modalData = row;
      this.addVisible = true;
    }
    handleSaved() {
      this.table.updateTableData();
    }

    //
    editVisible: boolean = false;
    handleEdit(row: any) {
      this.modalData = row;
      this.editVisible = true;
    }

    // 下级代理
    visible: boolean = false;
    checkId: number | string = '';
    handleShow(row: any) {
      this.checkId = row.id;
      this.visible = true;
    }
    // 下级用户
    uVisible: boolean = false;
    checkUId: number | string = '';
    handleShowUser(row: any) {
      this.checkUId = row.id;
      this.uVisible = true;
    }

    // 禁启用
    async handleUpdate(id: string | number, status: number) {
      const res = await updateStatus({ id: id, module: 1, status: status });
      if (res.code == 200) {
        this.$message.success(res.msg);
        this.table.updateTableData();
      } else {
        this.$message.error(res.msg);
      }
    }

    // 重新提交二级代理审核
    async handleResubmit(id: string | number) {
      const res = await resubmit({ id: id });
      if (res.code == 200) {
        this.$message.success(res.msg);
        this.table.updateTableData();
      } else {
        this.$message.error(res.msg);
      }
    }
    created() {
      this.filters.type = Number(window.localStorage.getItem('torocusType'));
    }
  }
</script>

<style lang="less"></style>
