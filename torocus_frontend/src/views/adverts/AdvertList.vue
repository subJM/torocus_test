<!--
 * @Author: pengjie
 * @Date: 2020-09-29 11:35:36
 * @LastEditors: pengjie
 * @LastEditTime: 2020-10-10 11:32:32
 * @Description: 
 -->
<template>
  <div class="p_page">
    <PHeader
      :params="heardconfig"
      @filterChange="handleSearch"
      @add="handleModalShow"
    ></PHeader>
    <PRadioFilter
      :params="radioConfig"
      @filterChange="handleSearch"
    ></PRadioFilter>
    <WTable ref="table" :get-table="getData" :columns="columns">
      <template slot="status" slot-scope="{ text, record }">
        <ABadge
          v-if="record.status === 0"
          status="default"
          :text="$t('advert.disabled')"
        />
        <ABadge
          v-else-if="record.status === 1"
          status="processing"
          :text="$t('advert.enabled')"
        />
      </template>
      <template slot="action" slot-scope="{ text, record }">
        <a style="margin-right: 8px" @click="handleInfo(record)">
          {{ $t('advert.set_img') }}
        </a>
        <a style="margin-right: 8px" @click="handleModalShow(record)">
          {{ $t('btn.edit') }}
        </a>
        <APopconfirm
          :title="$t('advert.delete_confirm')"
          @confirm="handleDelete(record)"
        >
          <a>{{ $t('btn.delete') }}</a>
        </APopconfirm>
      </template>
    </WTable>
    <AModal
      :title="modal.title"
      :visible="modal.visible"
      :confirm-loading="modal.confirmLoading"
      :mask-closable="false"
      :ok-text="$t('btn.save')"
      @ok="handleSave"
      @cancel="handleCancel"
    >
      <AForm :form="form" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <AFormItem :label="$t('advert.name')">
          <AInput
            v-decorator="[
              'name',
              {
                rules: [
                  { required: true, message: $t('layout.inp_pld') },
                  { max: 40, message: $t('admin.input_msg') },
                ],
              },
            ]"
          />
        </AFormItem>
        <AFormItem :label="$t('advert.type')">
          <ASelect
            v-decorator="[
              'type',
              {
                rules: [{ required: true, message: $t('advert.type_msg') }],
              },
            ]"
          >
            <ASelectOption
              v-for="item in types"
              :key="item.key"
              :value="item.key"
            >
              {{ item.name }}
            </ASelectOption>
          </ASelect>
        </AFormItem>
        <AFormItem :label="$t('advert.mediaSpecifications')">
          <ATextarea
            v-decorator="[
              'mediaSpecifications',
              {
                rules: [
                  { required: true, message: $t('layout.inp_pld') },
                  { max: 40, message: $t('admin.input_msg') },
                ],
              },
            ]"
            :auto-size="{ minRows: 2, maxRows: 8 }"
          />
        </AFormItem>
        <AFormItem :label="$t('advert.status')">
          <ARadioGroup v-decorator="['status']">
            <ARadio :value="1">
              {{ $t('advert.enable') }}
            </ARadio>
            <ARadio :value="0">
              {{ $t('advert.disable') }}
            </ARadio>
          </ARadioGroup>
        </AFormItem>
      </AForm>
    </AModal>
  </div>
</template>

<script lang="ts">
  import { advertDel, adverts, advertSave, advertTypes } from '@/api/Advert';
  import {
    AdvertListFilter,
    AdvertListItem,
    AdvertType,
  } from '@/api/types/Advert';
  import { Columns } from '@/components/types/ATable';
  import { Component, Prop, Ref, Vue, Watch } from 'vue-property-decorator';
  import { ListRequire } from '@/api/types/Response';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import PHeader from '@/components/PHeader.vue';
  import PRadioFilter from '@/components/PRadioFilter.vue';

  @Component({
    components: {
      PHeader,
      PRadioFilter,
    },
  })
  export default class AdvertsList extends Vue {
    @Ref() readonly table!: any;

    filters: any = {};
    types: AdvertType[] | null = null;

    heardconfig = {
      title: {
        type: 'input',
        placeholder: 'advert.ad_name', //广告名称
        value: null,
      },
    };
    radioConfig = {
      type: {
        value: null,
        label: 'advert.type', //类型
        options: [
          {
            key: null,
            name: 'advert.no_limit', //不限
          },
        ],
      },
      status: {
        value: null,
        label: 'advert.status', //状态
        options: [
          {
            key: null,
            name: 'advert.no_limit', //不限
          },
          {
            key: 1,
            name: 'advert.enable', //启用
          },
          {
            key: 0,
            name: 'advert.disable', //禁用
          },
        ],
      },
    };

    @Watch('filters', {
      deep: true,
    })
    onFiltersChange() {
      this.table.updateTableData();
    }

    columns: Columns = [
      {
        title: 'advert.name', //名称
        width: 165,
        dataIndex: 'name',
      },
      {
        title: 'advert.type', //类型
        width: 165,
        dataIndex: 'typeName',
      },
      {
        title: 'advert.status', //状态
        dataIndex: 'status',
        width: 100,
        scopedSlots: { customRender: 'status' },
      },
      {
        title: 'advert.mediaSpecifications', //规格约束
        dataIndex: 'mediaSpecifications',
      },
      {
        title: 'table.created', //创建时间
        dataIndex: 'gmtCreate',
        width: 165,
        customRender: Table.customRenderTime,
      },
      {
        title: 'advert.gmtModified', //更新时间
        dataIndex: 'gmtModified',
        width: 165,
        customRender: Table.customRenderTime,
      },
      {
        title: 'table.action', //操作
        key: 'action',
        align: 'center',
        fixed: 'right',
        width: 180,
        scopedSlots: { customRender: 'action' },
      },
    ];

    form: any = null;
    modal: any = {
      visible: false,
      confirmLoading: false,
      title: '',
      data: undefined,
    };
    /** 获取列表数据 **/
    async getData(args: ListRequire) {
      return await adverts({ ...args, ...this.filters });
    }
    handleSearch(filters: any) {
      // console.log(filters);
      this.filters = { ...this.filters, ...filters };
      const table: any = this.$refs['table'];
      table.updateTableData();
    }

    async getTypes() {
      const res = await advertTypes();
      if (res.code !== ConstantField.RQ_SUCCESS) {
        return this.$message.error(res.msg);
      }
      this.types = res.data.typeList;
      res.data.typeList.forEach((item: any) => {
        this.radioConfig.type.options.push(item);
      });
    }

    created() {
      this.getTypes();
    }

    async handleModalShow(record?: AdvertListItem) {
      this.modal.data = record;
      this.modal.confirmLoading = false;
      this.modal.title = record
        ? this.$t('advert.edit_ad')
        : this.$t('advert.add_ad'); //编辑广告 新增广告
      this.modal.visible = true;
      // await this.$nextTick();
      this.form = this.$form.createForm(this, {});
      await this.$nextTick();
      if (record) {
        this.form.setFieldsValue({
          name: record.name,
          status: record.status,
          type: record.type,
          mediaSpecifications: record.mediaSpecifications,
        });
      } else {
        this.form.setFieldsValue({
          status: 1,
        });
      }
    }

    handleSave() {
      this.form.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          this.modal.confirmLoading = true;
          let res: any;
          if (this.modal.data) {
            res = await advertSave({
              id: this.modal.data.id,
              name: value.name ? value.name : '',
              type: value.type ? value.type : '',
              status: value.status,
              mediaSpecifications: value.mediaSpecifications
                ? value.mediaSpecifications
                : '',
            });
          } else {
            res = await advertSave({
              name: value.name ? value.name : '',
              type: value.type ? value.type : '',
              status: value.status,
              mediaSpecifications: value.mediaSpecifications
                ? value.mediaSpecifications
                : '',
            });
          }
          if (!res || res.code !== ConstantField.RQ_SUCCESS) {
            this.modal.confirmLoading = false;
            return this.$message.error(res.msg);
          }
          this.$message.success(res.msg);
          this.modal.visible = false;
          this.table.updateTableData();
        }
      });
    }

    handleCancel() {
      this.modal.visible = false;
    }

    async handleDelete(record: AdvertListItem) {
      const ids = [record.id];
      const res = await advertDel({ ids: ids.join(',') });
      if (res.code != ConstantField.RQ_SUCCESS) {
        return this.$message.error(res.msg);
      }
      this.$message.success(res.msg);
      this.table.updateTableData();
    }

    handleInfo(record: AdvertListItem) {
      this.$router.push({
        path: `adverts/${record.id}`,
      });
    }
  }
</script>

<style lang="less"></style>
