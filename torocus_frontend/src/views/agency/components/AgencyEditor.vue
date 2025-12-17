<template>
  <div>
    <AModal
      :title="title"
      :visible="visible"
      :confirm-loading="confirmLoading"
      :mask-closable="false"
      @ok="handleSave"
      @cancel="handleCancel"
    >
      <AForm
        :form="adminform"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <AFormItem :label="$t('agency.level')">
          {{ type == 2 ? $t('agency.level_1') : $t('agency.level_2') }}
        </AFormItem>
        <AFormItem :label="$t('agency.name')" required>
          <AInput
            v-decorator="[
              'nickName',
              {
                rules: [
                  { required: true, message: $t('layout.inp_pld') },
                  { max: 40, message: $t('admin.input_msg') },
                ],
              },
            ]"
            :disabled="!isEdit"
          />
        </AFormItem>
        <AFormItem :label="$t('table.phone')" required>
          <AInput
            v-decorator="[
              'phone',
              {
                rules: [
                  { required: true, message: $t('layout.inp_pld') },
                  { max: 40, message: $t('admin.input_msg') },
                ],
              },
            ]"
            :disabled="!isEdit"
          />
        </AFormItem>
        <AFormItem :label="$t('agency.rate')" required>
          <AInputNumber
            v-decorator="[
              'rebateRate',
              {
                rules: [{ required: true, message: $t('layout.inp_pld') }],
              },
            ]"
            :min="0"
            :max="100"
            :precision="1"
            :formatter="value => `${value}%`"
            :parser="value => value.replace('%', '')"
          />
        </AFormItem>
        <AFormItem
          v-if="title === `${$t('agency.add_agency')}`"
          :label="$t('layout.pwg')"
        >
          123456
        </AFormItem>
      </AForm>
    </AModal>
  </div>
</template>

<script lang="ts">
  import { agencySave } from '@/api/Agency';
  import {
    Component,
    Emit,
    Mixins,
    Prop,
    Vue,
    Watch,
  } from 'vue-property-decorator';
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class AgencyEditor extends Vue {
    adminform: any = null; // form 表单
    confirmLoading: boolean = false; // 是否显示确认按钮 loading
    title: string = '';
    isEdit: boolean = true;
    type: number | string = '';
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
        this.adminform = this.$form.createForm(this, {});
        await this.$nextTick();
        if (this.data) {
          this.isEdit = false;
          this.title = `${this.$t('agency.set_rate')}`;
          if (this.type == 3 && this.data.status == 3) {
            this.isEdit = true;
            this.title = `${this.$t('agency.edit')}`;
          }
          this.adminform.setFieldsValue({
            phone: this.data.phone ? this.data.phone : null,
            nickName: this.data.nickName ? this.data.nickName : null,
            rebateRate: this.data.rebateRate
              ? this.data.rebateRate * 100
              : null,
          });
        } else {
          this.isEdit = true;
          this.title = `${this.$t('agency.add_agency')}`;
        }
      }
    }

    @Prop({
      type: Object,
      default: null,
    })
    data!: any | null;

    created() {
      this.adminform = this.$form.createForm(this, {});
      this.type = Number(window.localStorage.getItem('torocusType')) + 1;
    }

    @Emit('saved') send() {}
    async handleSave() {
      const that = this;
      this.adminform.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          this.confirmLoading = true;
          let params: any = {
            // account: value.account,
            nickName: value.nickName,
            phone: value.phone,
            rebateRate: value.rebateRate / 100,
            type: that.type,
          };
          if (that.data) {
            if (that.type == 3 && that.data.status == 3) {
              params = {
                id: that.data.id,
                // account: value.account,
                nickName: value.nickName,
                phone: value.phone,
                rebateRate: value.rebateRate / 100,
                type: that.type,
              };
            } else {
              params = {
                id: that.data.id,
                rebateRate: value.rebateRate / 100,
                type: that.type,
              };
            }
          }
          const res = await agencySave(params);
          if (!res || res.code !== ConstantField.RQ_SUCCESS) {
            that.confirmLoading = false;
            return that.$message.error(res.msg);
          }
          that.$message.success(res.msg);
          that.send();
          this.adminform.resetFields();
          this.$emit('update:visible', false);
          this.confirmLoading = false;
        }
      });
    }

    handleCancel() {
      this.adminform.resetFields();
      this.$emit('update:visible', false);
    }
  }
</script>

<style lang="less" scoped>
  .info-content {
    line-height: 20px;
    &_item {
      padding-left: 10px;
      margin-top: 5px;
      background-color: rgba(230, 247, 255, 0.5);
      border: 1px solid rgb(93, 202, 252);
      border-radius: 5px;
      color: #38426e;
      font-size: 14px;
      margin-bottom: 0;
      .ant-btn {
        padding: 0;
        margin: 0;
        height: 20px;
      }
    }
  }
</style>
