<!--
 * @Author: pengjie
 * @Date: 2020-11-02 15:37:02
 * @LastEditors: pengjie
 * @LastEditTime: 2020-11-04 15:14:46
 * @Description: 代理审核
 -->
<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      :has-add="false"
      @filterChange="handleSearch"
    ></PHeader>
    <WTable ref="table" :get-table="getData" :columns="columns">
      <template slot="action" slot-scope="{ text, record }">
        <template v-if="record.status == 2">
          <APopconfirm
            :title="$t('agency.pass_msg')"
            :ok-text="$t('btn.ok')"
            :cancel-text="$t('btn.cancel')"
            @confirm="handleUpdate(record.id, 1)"
          >
            <AButton type="link" class="m-btn">
              {{ $t('agency.pass') }}
            </AButton>
          </APopconfirm>
          <ADivider type="vertical" />
          <APopconfirm
            :title="$t('agency.refuse_msg')"
            :ok-text="$t('btn.ok')"
            :cancel-text="$t('btn.cancel')"
            @confirm="handleUpdate(record.id, 3)"
          >
            <AButton type="link" class="m-btn">
              {{ $t('agency.refuse') }}
            </AButton>
          </APopconfirm>
        </template>
        <span v-else>
          -
        </span>
      </template>
      <template slot="typeName">
        <span>{{ $t('agency.level_2') }}</span>
      </template>
    </WTable>
  </div>
</template>

<script lang="ts">
  import { agencyListRequire } from '@/api/types/Account';
  import { agencyReview, updateStatus } from '@/api/Agency';
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';

  @Component({
    components: {
      PHeader,
    },
  })
  export default class AgentReview extends Vue {
    @Ref() readonly table!: any;

    filters: any = {
      type: null,
    };

    heardconfig = {
      nickName: {
        type: 'input',
        placeholder: 'agency.phone_name', // 姓名/手机号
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
        dataIndex: 'applyNickname',
        align: 'center',
        // width: 315,
      },
      {
        title: 'table.phone', //手机号
        dataIndex: 'applyPhone',
        align: 'center',
        // width: 315,
      },
      {
        title: 'agency.date', //注册时间
        dataIndex: 'gmtCreate',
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
        title: 'agency.level', //代理级别
        dataIndex: 'typeName',
        align: 'center',
        // width: 95,
        scopedSlots: {
          customRender: 'typeName',
        },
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
        // width: 80,
        scopedSlots: {
          customRender: 'action',
        },
      },
    ];

    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: agencyListRequire) {
      return await agencyReview({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }

    // 禁启用
    async handleUpdate(id: string | number, status: number) {
      const res = await updateStatus({ id: id, module: 2, status: status });
      if (res.code == 200) {
        this.$message.success(res.msg);
        this.table.updateTableData();
      } else {
        this.$message.error(res.msg);
      }
    }

    created() {
      this.filters.type = window.localStorage.getItem('torocusType');
    }
  }
</script>

<style lang="less"></style>
