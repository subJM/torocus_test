<!--
 * @Author: pengjie
 * @Date: 2020-09-01 10:01:19
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-02 18:15:38
 * @Description: 
 -->
<template>
  <div>
    <AForm :form="form" :label-col="{ span: 5 }" :wrapper-col="{ span: 16 }">
      <ACard
        v-for="(item, index) in config"
        :key="item.title + index"
        :title="item.title"
        :bordered="bordered"
      >
        <ARow>
          <template v-for="(i, key) in item.config">
            <PCol
              v-if="
                i.type == 'uploadAavatar' ||
                  i.type == 'uploadFile' ||
                  i.type == 'uploadImg'
              "
              :key="key"
              :span="i.span ? i.span : 24"
            >
              <AFormItem
                v-if="i.type == 'uploadFile'"
                :label="i.label"
                :required="i.required"
                class="form-item_file"
                :label-col="{ span: i.labelCol ? i.labelCol : 3 }"
                :wrapper-col="{ span: i.wrapperCol ? i.wrapperCol : 21 }"
              >
                <AUpload
                  :show-upload-list="false"
                  :before-upload="(file) => beforeUpload(file, fileData[key])"
                  :v-decorator="i.rules"
                  :disabled="i.disabled"
                >
                  <AButton>上传文件</AButton>
                </AUpload>
                <div v-if="fileData[key].length > 0" class="file-content">
                  <p
                    v-for="(item, index) in fileData[key]"
                    :key="item.url"
                    class="file-content_item"
                  >
                    {{ item.name }}
                    <AButton
                      type="link"
                      @click="preView(item.url, false)"
                    >
                      [查看]
                    </AButton
                    </a-button>
                    <AButton
                      type="link"
                      size="small"
                      @click="deleteFile(index, fileData[key])"
                    >
                      [删除]
                    </AButton
                    </a-button>
                  </p>
                </div>
              </AFormItem>
              <AFormItem
                v-else-if="i.type == 'uploadAavatar'"
                :label="i.label"
                :required="i.required"
                :label-col="{ span: i.labelCol ? i.labelCol : 3 }"
                :wrapper-col="{ span: i.wrapperCol ? i.wrapperCol : 21 }"
              >
                <AUpload
                  :show-upload-list="false"
                  :before-upload="
                    (file) => beforeImgUpload(file, fileData, key)
                  "
                  :v-decorator="i.rules"
                  :disabled="i.disabled"
                  class="avatar-uploader"
                >
                  <img
                    v-if="fileData[key]"
                    :src="getUrl(fileData[key])"
                    alt="avatar"
                  />
                  <div v-else>
                    <AIcon type="plus" />
                    <div class="ant-upload-text">
                      上传
                    </div>
                  </div>
                </AUpload>
              </AFormItem>
            </PCol>
            <PCol v-else :key="key" :span="i.span ? i.span : 12">
              <AFormItem
                :label="i.label"
                :required="i.required"
                :extra="i.extra"
                :label-col="{ span: i.labelCol ? i.labelCol : 6 }"
                :wrapper-col="{ span: i.wrapperCol ? i.wrapperCol : 16 }"
              >
                <AInput
                  v-if="i.type == 'input'"
                  v-decorator="i.rules"
                  :placeholder="i.placeholder"
                  :disabled="i.disabled"
                />
                <AInputNumber
                  v-else-if="i.type == 'inputNum'"
                  v-decorator="i.rules"
                  :placeholder="i.placeholder"
                  :disabled="i.disabled"
                  :min="i.min"
                  :max="i.max"
                  :decimal-separator="i.decimalSeparator"
                  :formatter="i.formatter"
                  :parser="i.parser"
                  :precision="i.precision"
                />
                <ADatePicker
                  v-else-if="i.type == 'datePicker'"
                  v-decorator="i.rules"
                  type="date"
                  :placeholder="i.placeholder"
                  :disabled="i.disabled"
                  :disabled-date="i.disabledDate"
                  :mode="i.mode"
                  :value-format="i.valueFormat"
                  :format="i.format"
                />
                <ASelect
                  v-else-if="i.type == 'select'"
                  v-decorator="i.rules"
                  :mode="i.mode"
                  :placeholder="i.placeholder"
                  :disabled="i.disabled"
                >
                  <ASelectOption
                    v-for="option in i.options"
                    :key="option[i.labelValue] + option[i.labelName]"
                    :value="option[i.labelValue]"
                  >
                    {{ option[i.labelName] }}
                  </ASelectOption
                  >
                </ASelect>
                <ARadioGroup
                  v-else-if="i.type == 'radio'"
                  v-decorator="i.rules"
                  name="radioGroup"
                  :disabled="i.disabled"
                >
                  <ARadio
                    v-for="option in i.options"
                    :key="option[i.labelValue] + option[i.labelName]"
                    :value="option[i.labelValue]"
                  >
                    {{ option[i.labelName] }}
                  </ARadio>
                </ARadioGroup>
              </AFormItem>
            </PCol>
          </template>
        </ARow>

        <!-- <a-form-item label="证书">
          <a-upload
            :before-upload="(file) => beforeUpload(file, fileList, 3)"
            :showUploadList="false"
          >
            <a-button>上传文件</a-button>
          </a-upload>
          <div v-if="fileList.length > 0" class="info-content">
            <p
              v-for="(item, index) in fileList"
              :key="item.url + item.name"
              class="info-content_item"
            >
              {{ item.name }}
              <a-button type="link" @click="preView(item.url, false)"
                >[查看]</a-button
              >
              <a-button
                type="link"
                size="small"
                @click="deleteFile(index, fileList)"
                >[删除]</a-button
              >
            </p>
          </div>
        </a-form-item> -->
      </ACard>
    </AForm>
    <!-- <van-button @click="handleSubmit">提交</van-button> -->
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
  import { dateFilter, parseImageUrl } from '@/utils/Filter';
  import { formCardConfig } from '@/components/types/PDescriptions';
  import { parseFileUrl } from '@/utils/Filter';
  import FileAction from './mixins/FileAction';

  @Component({
    filters: { dateFilter, parseImageUrl },
  })
  export default class PAddForm extends Mixins(FileAction) {
    form: any = null; // form 表单
    fileList: any = [];
    @Prop({
      type: String,
    })
    ruleCode!: string;

    @Prop({
      type: Array,
    })
    config!: Array<formCardConfig>;

    @Prop({
      type: Object,
    })
    data!: any;

    @Prop({
      type: Object,
    })
    fileData!: any;

    @Prop({
      type: Boolean,
      default: true,
    })
    bordered!: boolean;

    created() {
      this.form = this.$form.createForm(this, {});
      const that = this;
      if (this.data) {
        const val = this.data;
        this.$nextTick(function() {
          that.form.resetFields();
          // that.form.setFieldsValue(val);
          for (const key in val) {
            that.form.setFieldsValue({
              [key]: val[key],
            });
          }
        });
      }
    }
    mounted() {}
    handleSubmit(values: any) {
      const that = this;
      this.form.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          console.log('Received values of form: ', values);
        }
      });
    }
    getUrl(url: string) {
      return parseFileUrl(url);
    }
  }
</script>

<style scoped></style>
