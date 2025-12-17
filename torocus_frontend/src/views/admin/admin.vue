<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      @filterChange="handleSearch"
      @add="handleAdd"
    ></PHeader>
    <WTable ref="table" :get-table="getData" :columns="columns">
      <template slot="action" slot-scope="{ text, record }">
        <!-- <a-button type="link" class="m-btn" @click="handleEdit(text)">启用</a-button>
				<a-button type="link" class="m-btn" @click="handleEdit(text)">禁用</a-button> -->

        <!-- <a-divider type="vertical" /> -->
        <AButton type="link" class="m-btn" @click="handleClick(record, 2)">
          {{ $t('btn.edit') }}
        </AButton>
        <ADivider type="vertical" />
        <APopconfirm
          :title="$t('admin.delete_confirm')"
          :ok-text="$t('btn.ok')"
          :cancel-text="$t('btn.cancel')"
          @confirm="handleClick(record.id, 0)"
        >
          <AButton type="link" class="m-btn">
            {{ $t('btn.delete') }}
          </AButton>
        </APopconfirm>
        <ADivider type="vertical" />
        <APopconfirm
          :title="$t('admin.reset_confirm')"
          :ok-text="$t('btn.ok')"
          :cancel-text="$t('btn.cancel')"
          @confirm="handleClick(record.id, 1)"
        >
          <AButton type="link" class="m-btn">
            {{ $t('admin.reset_pwd') }}
          </AButton>
        </APopconfirm>
      </template>
    </WTable>
    <AdminEditor
      :visible.sync="addVisible"
      :data="modalData"
      @saved="handleSaved"
    ></AdminEditor>
  </div>
</template>

<script lang="ts">
  import { adminList, adminRemove, adminResetPsd } from '@/api/Account';
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import { ListRequire } from '@/api/types/Response';
  import { Table } from '@/utils/Table';
  import AdminEditor from '@/views/admin/components/AdminEditor.vue';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';

  @Component({
    components: {
      PHeader,
      AdminEditor,
    },
  })
  export default class Admin extends Vue {
    @Ref() readonly table!: any;

    filters: any = {};

    heardconfig = {
      accountAndNickname: {
        type: 'input',
        placeholder: 'admin.accountAndNickname', //账号/用户名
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
        title: 'admin.account', //账号
        dataIndex: 'account',
        align: 'center',
        // width: 315,
      },
      {
        title: 'admin.nickName', //用户名
        dataIndex: 'nickName',
        align: 'center',
        // width: 315,
      },
      {
        title: 'admin.typeName', //职位
        dataIndex: 'typeName',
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

    /* 创建对话框*/
    addVisible: boolean = false;
    modalData: any = null;
    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: ListRequire) {
      // console.log(this.filters);
      // console.log(args);
      return await adminList({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      // console.log(filters);
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }
    /*  */
    handleAdd(add: boolean) {
      if (add) {
        this.modalData = null;
        this.addVisible = true;
      }
    }

    handleSaved() {
      this.table.updateTableData();
    }

    async handleClick(id: any, operate: number) {
      let res;
      if (operate === 2) {
        this.modalData = id;
        this.addVisible = true;
        return false;
      }
      if (operate === 0) {
        res = await adminRemove(id);
      }
      if (operate === 1) {
        res = await adminResetPsd(id);
      }
      if (res.code == 200) {
        this.$message.success(res.msg);
        this.table.updateTableData();
      } else {
        this.$message.error(res.msg);
      }
    }
  }
</script>

<style lang="less"></style>
