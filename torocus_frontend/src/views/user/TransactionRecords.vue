<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      :has-add="false"
      :btn-lable="$t('btn.export')"
      @filterChange="handleSearch"
      @btnClick="handleExport"
    ></PHeader>
    <WTable ref="table" :get-table="getData" :columns="columns"></WTable>
  </div>
</template>

<script lang="ts">
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import { ListRequire } from '@/api/types/Response';
  import { Table } from '@/utils/Table';
  import { userWalletBittsLog } from '@/api/Account';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';

  @Component({
    components: {
      PHeader,
    },
  })
  export default class TransactionRecords extends Vue {
    @Ref() readonly table!: any;

    filters: any = {};

    heardconfig = {
      phone: {
        type: 'input',
        placeholder: 'table.phone',
        value: null,
      },
      addr: {
        type: 'input',
        placeholder: 'transactionRecords.addr', //请输入地址
        value: null,
      },
      bitName: {
        type: 'select',
        placeholder: 'transactionRecords.bitName', //请选择币种
        value: null,
        options: [
          { value: 'ETH', desc: 'ETH' },
          { value: 'torocus', desc: 'torocus' },
          { value: 'USDT', desc: 'USDT' },
          { value: 'BTC', desc: 'BTC' },
        ],
      },
      date: {
        type: 'datepickerBetween',
        label: 'table.time', //时间
        option: {
          startTime: {
            placeholder: '', //开工时间
            value: '',
          },
          endTime: {
            placeholder: '', //竣工时间
            value: '',
          },
        },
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
        title: 'transactionRecords.phone', //用户
        dataIndex: 'phoneStr',
        align: 'center',
        // width: 315,
      },
      {
        title: 'transactionRecords.inoutType', //状态
        dataIndex: 'inoutType',
        align: 'center',
        // width: 95,
        customRender: Table.customInoutType,
      },
      {
        title: 'transactionRecords.addr', //地址
        dataIndex: 'addr',
        align: 'center',
        // width: 95,
      },
      {
        title: 'transactionRecords.bitName', //币种
        dataIndex: 'bitName',
        align: 'center',
        // width: 95,
      },
      {
        title: 'transactionRecords.bitAmount', //金额
        dataIndex: 'amount', //bitAmount
        align: 'center',
        // width: 95,
      },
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
      return await userWalletBittsLog({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      // console.log(filters);
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }

    //导出
    async handleExport() {
      const require: any = {};
      const filters = this.filters;
      if (filters.phone) {
        require.phone = filters.phone;
      }
      if (filters.addr) {
        require.addr = filters.addr;
      }
      if (filters.bitName) {
        require.bitName = filters.bitName;
      }
      if (filters.startTime) {
        require.startTime = filters.startTime;
      }
      if (filters.endTime) {
        require.endTime = filters.endTime;
      }
      const filter = JSON.parse(JSON.stringify(require));
      let params = '';
      for (const key in filter) {
        params += `${key}=${filter[key]}&`;
      }

      // this.$message.success("Excel生成中，请稍后！！");
      const fileUrl = `${
        process.env.VUE_APP_URL
      }/admin/userWalletBittsLog/export${params != '' ? `?${params}` : ''}`;
      const link = document.createElement('a');
      link.style.display = 'none';
      link.target = '_blank';
      link.href = `${fileUrl}`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link); // 下载完成移除元素
    }
  }
</script>

<style lang="less"></style>
