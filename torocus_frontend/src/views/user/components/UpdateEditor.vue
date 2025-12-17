<template>
  <div>
    <AModal
      :title="`${$t('user.set_mention')}`"
      :visible="visible"
      :confirm-loading="confirmLoading"
      :mask-closable="false"
      @ok="handleSave"
      @cancel="handleCancel"
    >
      <AForm
        :form="adminform"
        :label-col="{ span: 8 }"
        :wrapper-col="{ span: 14 }"
      >
        <AFormItem :label="$t('user.mention_msg')" required>
          <AInputNumber
            v-decorator="[
              'amountLimits',
              {
                rules: [{ required: true, message: $t('layout.inp_pld') }],
              },
            ]"
            :min="0"
            :precision="0"
          />
        </AFormItem>
        <AFormItem :label="$t('user.mentioned_msg')" required>
          {{ data ? data.totalOutAmount : 0 }}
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
  import { setLimits } from '@/api/Account';
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class UpdateEditor extends Vue {
    adminform: any = null; // form 表单
    confirmLoading: boolean = false; // 是否显示确认按钮 loading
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
          this.adminform.setFieldsValue({
            amountLimits: this.data.torocusOutLimits
              ? this.data.torocusOutLimits
              : null,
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
    }

    @Emit('saved') send() {}
    async handleSave() {
      const that = this;
      this.adminform.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          this.confirmLoading = true;
          const params: any = {
            userId: that.data.id,
            amountLimits: value.amountLimits,
          };
          const res = await setLimits(params);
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
