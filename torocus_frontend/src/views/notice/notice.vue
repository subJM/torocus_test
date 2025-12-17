<!--
 * @Author: pengjie
 * @Date: 2020-08-26 15:10:19
 * @LastEditors: pengjie
 * @LastEditTime: 2021-01-11 14:38:33
 * @Description: 
 -->
<template>
  <div class="p_page">
    <ACard :title="$t('notice.notice')" style="width: 100%">
      <!-- <a href="#">more</a> -->
      <AButton slot="extra" type="primary" @click="handleShow">
        {{ $t('btn.edit') }}
      </AButton>
      <p>{{ content }}</p>
    </ACard>
    <AModal
      :title="$t('notice.notice')"
      :visible="visible"
      :confirm-loading="confirmLoading"
      :mask-closable="false"
      @ok="handleSave"
      @cancel="handleCancel"
    >
      <AForm :form="form" :label-col="{ span: 5 }" :wrapper-col="{ span: 18 }">
        <AFormItem :label="$t('notice.notice')" required>
          <ATextarea
            v-decorator="[
              'notice',
              {
                rules: [{ required: true, message: $t('layout.inp_pld') }],
              },
            ]"
            :auto-size="{ minRows: 3, maxRows: 5 }"
          />
        </AFormItem>
      </AForm>
    </AModal>
  </div>
</template>

<script lang="ts">
  import { Component, Ref, Vue } from 'vue-property-decorator';
  import { nextTick } from 'node_modules/vue/types/umd';
  import { sysNotice, updateNotice } from '@/api/Notice';
  import ConstantField from '@/utils/ConstantFiled';

  @Component({
    components: {},
    filters: {},
  })
  export default class Home extends Vue {
    content: string = '';

    visible: boolean = false;
    form: any = null; // form 表单
    confirmLoading: boolean = false; // 是否显示确认按钮 loading

    async handleShow() {
      this.visible = true;
      await this.$nextTick();
      this.form.setFieldsValue({
        notice: this.content,
      });
    }

    async handleSave() {
      const that = this;
      this.form.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          this.confirmLoading = true;
          const res = await updateNotice(value.notice);
          if (!res || res.code !== ConstantField.RQ_SUCCESS) {
            that.confirmLoading = false;
            return that.$message.error(res.msg);
          }
          that.$message.success(res.msg);
          that.form.resetFields();
          that.visible = false;
          that.confirmLoading = false;
          that.getData();
        }
      });
    }

    handleCancel() {
      this.form.resetFields();
      this.visible = false;
    }

    async getData() {
      const res = await sysNotice();
      if (res.code != ConstantField.RQ_SUCCESS) {
        return this.$message.error(res.msg);
      }
      this.content = res.data.content;
    }

    created() {
      this.getData();
      this.form = this.$form.createForm(this, {});
    }
    mounted() {}
  }
</script>
<style lang="less" scoped></style>
