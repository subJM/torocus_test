<template>
  <div>
    <AModal
      title="发货"
      :visible="visible"
      :confirm-loading="confirmLoading"
      :mask-closable="false"
      ok-text="确定"
      @ok="handleSave"
      @cancel="handleCancel"
    >
      <AForm
        :form="supplierform"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
      >
        <AFormItem label="物流公司" required>
          <AInput
            v-decorator="[
              'name',
              {
                rules: [
                  { required: true, message: '请输入物流公司' },
                  { max: 20, message: '最多20个字' },
                ],
              },
            ]"
          />
        </AFormItem>
        <AFormItem label="物流单号" required>
          <AInput
            v-decorator="[
              'linkMan',
              {
                rules: [
                  { required: true, message: '请输入物流单号' },
                  { max: 20, message: '最多20个字' },
                ],
              },
            ]"
          />
        </AFormItem>
      </AForm>
    </AModal>
  </div>
</template>

<script lang="ts">
  import { Component, Emit, Prop, Vue, Watch } from 'vue-property-decorator';
  // import { supplierSave } from "@/api/Supplier";
  // import { supplierListItem } from "@/api/types/Supplier";
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class ShipmentsEditor extends Vue {
    supplierform: any = null; // form 表单
    confirmLoading: boolean = false; // 是否显示确认按钮 loading
    @Prop({
      type: Boolean,
      default: false,
    })
    visible!: boolean;

    created() {
      this.supplierform = this.$form.createForm(this, {});
    }

    @Emit('saved') send() {}
    async handleSave() {
      const that = this;
      this.supplierform.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          this.confirmLoading = true;
          // const params: supplierListItem = {
          //   name: value.name,
          //   linkMan: value.linkMan,
          //   linkPhone: value.linkPhone,
          //   address: value.address,
          // };
          // let res = await supplierSave(params);
          // if (!res || res.code !== ConstantField.RQ_SUCCESS) {
          //   that.confirmLoading = false;
          //   return that.$message.error(res.msg);
          // }
          // that.$message.success(res.msg);
          that.send();
          this.supplierform.resetFields();
          this.$emit('update:visible', false);
          this.confirmLoading = false;
        }
      });
    }

    handleCancel() {
      this.supplierform.resetFields();
      this.$emit('update:visible', false);
    }
  }
</script>

<style lang="less" scoped></style>
