<template>
  <div>
    <AModal
      :title="$t('home.user')"
      :visible="visible"
      :mask-closable="false"
      :footer="null"
      :width="1040"
      @cancel="handleCancel"
    >
      <WTable
        v-if="visible"
        ref="ltable"
        :get-table="getData"
        :columns="columns"
      ></WTable>
    </AModal>
  </div>
</template>

<script lang="ts">
  import { Columns } from '@/components/types/ATable';
  import {
    Component,
    Emit,
    Prop,
    Ref,
    Vue,
    Watch,
  } from 'vue-property-decorator';
  import { getUserListById } from '@/api/Agency';
  import { ListRequire } from '@/api/types/Response';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class UserList extends Vue {
    @Ref() readonly ltable!: any;
    @Prop({
      type: Boolean,
      default: false,
    })
    visible!: boolean;
    @Watch('visible', {
      immediate: true,
    })
    async onChangeVisible() {
      if (this.visible) {
        if (this.id) {
          // this.getData();
        }
      }
    }

    @Prop({
      type: [Number, String],
      default: null,
    })
    id!: any | null;

    columns: Columns = [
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

    created() {}

    async getData(args: ListRequire) {
      const params = {
        id: this.id,
      };
      return await await getUserListById({ ...args, ...params });
    }

    handleCancel() {
      this.$emit('update:visible', false);
    }
  }
</script>

<style lang="less" scoped></style>
