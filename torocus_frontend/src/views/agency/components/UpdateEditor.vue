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
      </AForm>
    </AModal>
  </div>
</template>

<script lang="ts">
  import {
    Component,
    Emit,
    Mixins,
    Prop,
    Vue,
    Watch,
  } from 'vue-property-decorator';
  import { updateAgent } from '@/api/Agency';
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class UpdateEditor extends Vue {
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
          this.title = `${this.$t('btn.edit')}`;
          this.adminform.setFieldsValue({
            phone: this.data.phone ? this.data.phone : null,
            nickName: this.data.nickName ? this.data.nickName : null,
          });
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
          const params: any = {
            id: that.data.id,
            nickName: value.nickName,
            phone: value.phone,
            // type: that.type,
          };
          const res = await updateAgent(params);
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
