<!--
 * @Author: pengjie
 * @Date: 2020-11-02 10:47:39
 * @LastEditors: pengjie
 * @LastEditTime: 2020-11-03 10:12:58
 * @Description: 
 -->
<template>
  <div>
    <AModal
      :title="$t('agency.level_2')"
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
      >
        <template slot="user" slot-scope="{ text, record }">
          <AButton type="link" class="m-btn" @click="handleShowUser(record)">
            {{ text }}
          </AButton>
        </template>
      </WTable>
    </AModal>
  </div>
</template>

<script lang="ts">
  import { agencyById } from '@/api/Agency';
  import { Columns } from '@/components/types/ATable';
  import {
    Component,
    Emit,
    Prop,
    Ref,
    Vue,
    Watch,
  } from 'vue-property-decorator';
  import { ListRequire } from '@/api/types/Response';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class LowerAgent extends Vue {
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
        // this.ltable.updateTableData();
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
        //   width: 85,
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
        width: 80,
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
        width: 70,
        customRender: Table.customRate,
      },
      {
        title: 'agency.level', //代理等级
        dataIndex: 'typeName',
        align: 'center',
        width: 90,
      },
      {
        title: 'agency.user_num', //用户数量
        dataIndex: 'userNumber',
        align: 'center',
        width: 70,
        scopedSlots: {
          customRender: 'user',
        },
      },
      {
        title: 'agency.day_user_num', //当天新增用户数量
        dataIndex: 'dayUserNumber',
        align: 'center',
        width: 70,
      },
      {
        title: 'agency.total', //总局数
        dataIndex: 'totalGames',
        align: 'center',
        width: 70,
      },
      {
        title: 'agency.day_num', //用户每天局数
        dataIndex: 'dayUserGames',
        align: 'center',
        width: 70,
      },
      {
        title: 'agency.income', //总收入
        dataIndex: 'totalMoney',
        align: 'center',
        width: 70,
      },
      {
        title: 'agency.day_income', //当天收入
        dataIndex: 'dayIncome',
        align: 'center',
        width: 70,
      },
    ];

    created() {}

    async getData(args: ListRequire) {
      const params = {
        id: this.id,
      };
      return await await agencyById({ ...args, ...params });
    }

    handleCancel() {
      this.$emit('update:visible', false);
    }
    @Emit('show') send(data: any) {}
    handleShowUser(record: any) {
      this.send(record);
    }
  }
</script>

<style lang="less" scoped></style>
