<!--
 * @Author: pengjie
 * @Date: 2020-09-02 18:21:30
 * @LastEditors: pengjie
 * @LastEditTime: 2020-12-02 15:40:15
 * @Description: 
 -->
<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      :has-add="false"
      :btn-lable="$t('btn.export')"
      @filterChange="handleSearch"
      @btnClick="handleExport"
    ></PHeader>
    <div class="show_box">
      <APopconfirm
        class="btn"
        :title="$t('user.disable_all_confirm')"
        :ok-text="$t('btn.ok')"
        :cancel-text="$t('btn.cancel')"
        @confirm="allstatuschange(0)"
      >
        <AButton type="primary">
          {{ $t('user.disable_all') }}
        </AButton>
      </APopconfirm>
      <APopconfirm
        class="btn"
        :title="$t('user.enable_all_confirm')"
        :ok-text="$t('btn.ok')"
        :cancel-text="$t('btn.cancel')"
        @confirm="allstatuschange(1)"
      >
        <AButton type="primary">
          {{ $t('user.enable_all') }}
        </AButton>
      </APopconfirm>
      <APopconfirm
        class="btn"
        :title="$t('user.disable_all_money_confirm')"
        :ok-text="$t('btn.ok')"
        :cancel-text="$t('btn.cancel')"
        @confirm="setAllLimits(2)"
      >
        <AButton type="primary">
          {{ $t('user.disable_all_money') }}
        </AButton>
      </APopconfirm>
      <APopconfirm
        class="btn"
        :title="$t('user.enable_all_money_confirm')"
        :ok-text="$t('btn.ok')"
        :cancel-text="$t('btn.cancel')"
        @confirm="setAllLimits(1)"
      >
        <AButton type="primary">
          {{ $t('user.enable_all_money') }}
        </AButton>
      </APopconfirm>
      <div class="clear" />
    </div>
    <p class="show_box">
      <span>USDT (TRC20)：{{ amount ? amount.usdt : '-' }}</span>
      <span>TRX：{{ amount ? amount.trx : '-' }}</span>
      <span>BNB：{{ amount ? amount.bnb : '-' }}</span>
      <span>CNM：{{ amount ? amount.cnm : '-' }}</span>
    </p>
    <WTable ref="table" :get-table="getData" :columns="columns">
      <template slot="action" slot-scope="{ text, record }">
        <!-- <a-button type="link" class="m-btn" @click="handleEdit(text)">启用</a-button>
				<a-button type="link" class="m-btn" @click="handleEdit(text)">禁用</a-button> -->

        <!-- <a-divider type="vertical" /> -->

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
        <ADivider type="vertical" />
        <APopconfirm
          v-if="text.bitstatus == 2"
          :title="$t('user.enable_money_confirm')"
          @confirm="handleQY(text)"
        >
          <AButton type="link" class="m-btn">
            {{ $t('user.enable_money') }}
          </AButton>
        </APopconfirm>
        <APopconfirm
          v-else
          :title="$t('user.disable_money_confirm')"
          @confirm="handleBAN(text)"
        >
          <AButton type="link" class="m-btn">
            {{ $t('user.disable_money') }}
          </AButton>
        </APopconfirm>
        <ADivider type="vertical" />
        <AButton type="link" class="m-btn" @click="handleClick(record)">
          {{ $t('user.set_mention') }}
        </AButton>
      </template>
    </WTable>
    <UpdateEditor
      :visible.sync="visible"
      :data="modalData"
      @saved="handleSaved"
    ></UpdateEditor>
  </div>
</template>

<script lang="ts">
  import {
    allstatuschange,
    bitstatuschange,
    setAllLimits,
    userpage,
  } from '@/api/Account';
  import { Columns } from '@/components/types/ATable';
  import { Component, Ref, Vue } from 'vue-property-decorator';
  import { ListRequire } from '@/api/types/Response';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';
  import UpdateEditor from './components/UpdateEditor.vue';

  @Component({
    components: {
      PHeader,
      UpdateEditor,
    },
  })
  export default class OderList extends Vue {
    @Ref() readonly table!: any;

    filters: any = {};
    amount: any = null;

    heardconfig = {
      idAndPhoneAndNickName: {
        type: 'input',
        placeholder: 'table.phone', //手机号
        value: null,
      },
      virtualAddress: {
        type: 'input',
        placeholder: 'user.blockchain_address', //区块链地址
        value: null,
      },
      bitstatus: {
        type: 'select',
        placeholder: 'user.is_disable_money', //是否禁用提币
        value: null,
        options: [
          { value: 2, tname: 'user.is' },
          { value: 1, tname: 'user.no' },
        ],
      },
    };

    /* 创建对话框*/
    visible: boolean = false;
    modalData: any = null;
    handleClick(row: any) {
      this.modalData = row;
      this.visible = true;
    }
    handleSaved() {
      this.table.updateTableData();
    }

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
        title: 'user.nickName', //昵称
        dataIndex: 'nickName',
        align: 'center',
        // width: 315,
      },
      {
        title: 'table.phone', //手机号
        dataIndex: 'phoneStr',
        align: 'center',
        // width: 315,
      },
      {
        title: 'user.email', //电子邮箱
        dataIndex: 'email',
        align: 'center',
        // width: 315,
      },
      {
        title: 'user.bitUsdtTrc20', //USDT (TRC20)
        dataIndex: 'bitUsdtTrc20',
        align: 'center',
        // width: 95,
      },
      {
        title: 'user.bitUsdtTrc20Addr', //USDT (TRC20)地址
        dataIndex: 'bitUsdtTrc20Addr',
        align: 'center',
        // width: 95,
      },
      {
        title: 'user.bitTrx', //TRX
        dataIndex: 'bitTrx',
        align: 'center',
        // width: 95,
      },
      {
        title: 'user.bitTrxAddr', //TRX地址
        dataIndex: 'bitTrxAddr',
        align: 'center',
        // width: 95,
      },
      {
        title: 'user.bitBnb', //BNB
        dataIndex: 'bitBnb',
        align: 'center',
        // width: 95,
      },
      {
        title: 'user.bitBnbAddr', //BNB地址
        dataIndex: 'bitBnbAddr',
        align: 'center',
        // width: 95,
      },
      {
        title: 'user.bitCnm', //CNM
        dataIndex: 'bitCnm',
        align: 'center',
        // width: 95,
      },
      {
        title: 'user.bitCnmAddr', //CNM地址
        dataIndex: 'bitCnmAddr',
        align: 'center',
        // width: 95,
      },
      {
        title: 'user.mentioned', //已提币
        dataIndex: 'totalOutAmount',
        align: 'center',
        // width: 95,
      },
      {
        title: 'table.created', //创建时间
        dataIndex: 'created',
        align: 'center',
        customRender: Table.customRenderTime,
        // width: 95,
      },
      {
        title: 'table.status', //状态
        dataIndex: 'status',
        align: 'center',
        customRender: Table.customStatus,
        width: 75,
      },
      {
        title: 'user.is_disable_money',
        dataIndex: 'bitstatus',
        align: 'center',
        customRender: Table.customBitstatus,
        // width: 95,
      },
      {
        title: 'table.action', //操作
        key: 'action',
        align: 'center',
        fixed: 'right',
        width: 180,
        scopedSlots: {
          customRender: 'action',
        },
      },
    ];

    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: ListRequire) {
      // console.log(this.filters);
      // console.log(args);
      const res = await userpage({ ...args, ...this.filters });
      if (res.code == 200) {
        this.amount = res.data.amount ? res.data.amount : null;
      }
      return await userpage({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      // console.log(filters);
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }

    // 0 禁用 1 启用
    handleUpdate(id: number | string, userStatus: number) {
      const obj = {
        userId: id,
        userStatus,
      };
      bitstatuschange(obj).then(({ data }) => {
        // console.log(data);
        if (data.code == 200) {
          this.$message.success(data.msg);
          const table: any = this.$refs['table'];
          table.updateTableData();
        } else {
          this.$message.error(data.msg);
        }
      });
    }
    // 提币设置 1 允许提币 , 2 禁止提币
    async setAllLimits(bitStatus: string) {
      const res = await setAllLimits(bitStatus);
      if (res.code != 200) {
        return this.$message.error(res.msg);
      }
      const table: any = this.$refs['table'];
      table.updateTableData();
      this.$message.success(res.msg);
    }
    // 0 全部禁用   1 全部启用
    async allstatuschange(bitStatus: string) {
      const res = await allstatuschange(bitStatus);
      if (res.code != 200) {
        return this.$message.error(res.msg);
      }
      const table: any = this.$refs['table'];
      table.updateTableData();
      this.$message.success(res.msg);
    }
    /*  */
    handleQY(text: any) {
      // console.log(text);
      const obj = {
        userId: text.id,
        bitStatus: 1,
      };
      bitstatuschange(obj).then(({ data }) => {
        // console.log(data);
        if (data.code == 200) {
          this.$message.success(data.msg);
          const table: any = this.$refs['table'];
          table.updateTableData();
        } else {
          this.$message.error(data.msg);
        }
      });
    }
    handleBAN(text: any) {
      // console.log(text);
      const obj = {
        userId: text.id,
        bitStatus: 2,
      };
      bitstatuschange(obj).then(({ data }) => {
        // console.log(data);
        if (data.code == 200) {
          this.$message.success(data.msg);
          const table: any = this.$refs['table'];
          table.updateTableData();
        } else {
          this.$message.error(data.msg);
        }
      });
    }

    //导出
    async handleExport() {
      const require: any = {};
      const filters = this.filters;
      if (filters.idAndPhoneAndNickName) {
        require.idAndPhoneAndNickName = filters.idAndPhoneAndNickName;
      }
      if (filters.virtualAddress) {
        require.virtualAddress = filters.virtualAddress;
      }
      const filter = JSON.parse(JSON.stringify(require));
      let params = '';
      for (const key in filter) {
        params += `${key}=${filter[key]}&`;
      }

      // this.$message.success("Excel生成中，请稍后！！");
      const fileUrl = `${process.env.VUE_APP_URL}/admin/user/export${
        params != '' ? `?${params}` : ''
      }`;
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

<style lang="less" scoped>
  .show_box {
    margin: 15px;
    font-size: 18px;
    span {
      margin-right: 30px;
    }
    .btn {
      float: right;
      margin-left: 30px;
    }
  }
</style>
