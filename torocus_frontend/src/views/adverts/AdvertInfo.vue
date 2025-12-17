<!--
 * @Author: pengjie
 * @Date: 2020-09-29 15:43:02
 * @LastEditors: pengjie
 * @LastEditTime: 2020-10-10 11:51:28
 * @Description: 广告详情
 -->
<template>
  <div>
    <ACard style="margin-top:15px;">
      <template slot="title">
        <RouterLink :to="{ name: 'AdvertList' }">
          <ATooltip placement="top">
            <template slot="title">
              <span>{{ $t('advert.back_adlist') }}</span>
            </template>
            <AButton type="link" icon="arrow-left"></AButton>
          </ATooltip>
        </RouterLink>
        {{ $t('advert.adlist') }}
        <!-- {{ info ? `${info.typeName} - ` : "" }} {{ info ? info.name : "" }} -->
      </template>
    </ACard>
    <!--<a-card>
      <a-button type="primary" @click="handleCreate">新增</a-button>
      <a-button type="danger" @click="handleDeleteMulti">删除</a-button>
    </a-card>-->
    <WTable ref="table" :get-table="getData" :columns="columns">
      <template slot="title">
        <AButton type="primary" @click="handleModalShow()">
          {{ $t('advert.add_adimg') }}
        </AButton>
        <!-- <a-button type="danger" @click="handleDeleteMulti">
          批量删除
        </a-button> -->
      </template>
      <template slot="dataUrl" slot-scope="{ text, record }">
        <WImage :key="record.id" :src="text ? imageApi + text : ''" />
      </template>
      <template slot="action" slot-scope="{ text, record }">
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
        <AFormItem :label="$t('advert.ad_title')">
          <AInput
            v-decorator="[
              'title',
              {
                rules: [
                  { required: true, message: $t('layout.inp_pld') },
                  { max: 40, message: $t('admin.input_msg') },
                ],
              },
            ]"
          />
        </AFormItem>
        <AFormItem
          :label="$t('advert.adimg')"
          :extra="info ? info.mediaSpecifications : ''"
        >
          <!-- <a-upload
            v-decorator="[
              'image',
              { rules: [{ required: true, message: '请选择上传广告图片' }] },
            ]"
            list-type="picture-card"
            :action="imageAction"
            :file-list="imageList"
            :before-upload="beforeUpload"
            :custom-request="
              (data) => handleUploadImage(data, imageList, false, 'advert')
            "
            :remove="(file) => handleDeleteImage(file, imageList)"
            @change="(data) => handleChangeImage(data, imageList)"
            @preview="handlePreviewImage"
          >
            <span v-if="imageList.length < 1">
              <a-icon type="plus" />
              <div class="ant-upload-text">
                点击上传
              </div>
            </span>
          </a-upload> -->
          <AUpload
            v-decorator="[
              'image',
              { rules: [{ required: true, message: $t('layout.select_pld') }] },
            ]"
            :show-upload-list="false"
            :before-upload="file => beforeImgUpload(file, imgUrl, 'url')"
            class="avatar-uploader"
          >
            <img v-if="imgUrl.url" :src="imageApi + imgUrl.url" alt="avatar" />
            <div v-else>
              <AIcon type="plus" />
              <div class="ant-upload-text">
                {{ $t('btn.uploadimg') }}
              </div>
            </div>
          </AUpload>
        </AFormItem>
        <AFormItem :label="$t('advert.seq')" :extra="$t('advert.seq_msg')">
          <AInputNumber v-decorator="['seq', { initialValue: 0 }]" :min="0" />
        </AFormItem>
        <AFormItem :label="$t('advert.linkUrl')">
          <ATextarea
            v-decorator="['linkUrl']"
            :auto-size="{ minRows: 1, maxRows: 3 }"
          />
        </AFormItem>
        <AFormItem :label="$t('advert.jumpType')">
          <ASelect v-decorator="['jumpType']">
            <ASelectOption
              v-for="item in jumpTypes"
              :key="item.key"
              :value="item.key"
            >
              {{ item.name }}
            </ASelectOption>
          </ASelect>
        </AFormItem>
        <AFormItem :label="$t('advert.jumpParams')">
          <ATextarea
            v-decorator="['jumpParams']"
            :auto-size="{ minRows: 2, maxRows: 8 }"
            :placeholder="$t('advert.jumpParams_pld')"
          />
        </AFormItem>
      </AForm>
    </AModal>
    <AModal
      :visible="previewVisible"
      :footer="null"
      @cancel="previewVisible = false"
    >
      <img
        :alt="$t('advert.preview_img')"
        style="width: 100%"
        :src="previewImage"
      />
    </AModal>
  </div>
</template>

<script lang="ts">
  import {
    AdvertDetail,
    AdvertJumpType,
    AdvertMedia,
  } from '@/api/types/Advert';
  import {
    advertInfo,
    advertJumpTypes,
    advertMediaDel,
    advertMediaSave,
  } from '@/api/Advert';
  import { Columns, RowSelection } from '@/components/types/ATable';
  import { Component, Mixins, Prop, Ref, Vue } from 'vue-property-decorator';
  import { ListRequire } from '@/api/types/Response';
  import { Modal } from '@/components/types/Modal';
  import { Table } from '@/utils/Table';
  import ConstantField from '@/utils/ConstantFiled';
  import UploadImage from '@/components/mixins/FileAction';
  import WImage from '@/components/WImage.vue';

  @Component({
    components: { WImage },
  })
  export default class AdvertInfo extends Mixins(UploadImage) {
    @Prop({
      type: String,
      required: true,
    })
    id!: string;
    imgUrl: any = {
      url: '',
    };
    ruleCode: string = 'communityimg';

    @Ref() readonly table!: any;

    imageApi: string = `${process.env.VUE_APP_IMAGE_API}`;
    form: any = null;
    modal: Modal<AdvertMedia> = {
      visible: false,
      confirmLoading: false,
      title: '',
      data: undefined,
    };
    columns: Columns = [
      {
        title: 'advert.seq', //排序
        dataIndex: 'seq',
        width: 80,
      },
      {
        title: 'advert.adimg', //图片
        dataIndex: 'dataUrl',
        align: 'center',
        width: 120,
        scopedSlots: { customRender: 'dataUrl' },
      },
      {
        title: 'advert.ad_title', //标题
        width: 160,
        dataIndex: 'title',
      },
      {
        title: 'advert.linkUrl', //跳转链接
        dataIndex: 'linkUrl',
      },
      {
        title: 'advert.jumpType', //链接类型
        dataIndex: 'jumpTypeName',
      },
      {
        title: 'advert.jumpParams', //链接参数
        dataIndex: 'jumpParams',
      },
      {
        title: 'table.created', //创建时间
        dataIndex: 'gmtCreate',
        width: 165,
        customRender: Table.customRenderTime,
      },
      {
        title: 'table.action', //操作
        key: 'action',
        align: 'center',
        // fixed: "right",
        width: 120,
        scopedSlots: { customRender: 'action' },
      },
    ];

    rowSelection: RowSelection = {
      fixed: true,
      selectedRowKeys: [],
      onChange: (
        selectedRowKeys: Array<string>,
        selectedRows: Array<AdvertMedia>
      ) => {
        this.rowSelection.selectedRowKeys = selectedRowKeys;
      },
    };

    info: AdvertDetail | null = null;

    jumpTypes: AdvertJumpType[] | null = null;

    imageList: any = [];

    previewImage: string = '';
    previewVisible: boolean = false;

    // get getData() {
    //   return this.info ? this.info.advertMediaList : [];
    // }
    /** 获取列表数据 **/
    async getData(args: ListRequire) {
      return await await advertInfo({
        advertId: this.id,
      });
    }

    async getAdvertInfo() {
      const res = await advertInfo({
        advertId: this.id,
      });
      if (res.code !== ConstantField.RQ_SUCCESS) {
        return this.$message.error(res.msg);
      }
      this.info = res.data;
    }

    async getAdvertJumpTypes() {
      const res = await advertJumpTypes();
      if (res.code !== ConstantField.RQ_SUCCESS) {
        return this.$message.error(res.msg);
      }
      this.jumpTypes = res.data.typeList;
    }

    handlePreviewImage(file: any) {
      this.previewImage = file.thumbUrl || file.url;
      this.previewVisible = true;
    }

    async handleModalShow(record?: AdvertMedia) {
      this.modal.data = record;
      this.modal.confirmLoading = false;
      this.modal.title = record
        ? `${this.$t('advert.edit_img')}`
        : `${this.$t('advert.add_img')}`; //编辑广告图片 新增广告图片
      this.modal.visible = true;
      await this.$nextTick();
      this.form = this.$form.createForm(this, {});
      await this.$nextTick();
      this.imageList = [];
      if (record) {
        // this.imageList = [
        //   {
        //     uid: 1,
        //     name: record.dataUrl,
        //     status: "done",
        //     url: record.dataUrl,
        //     thumbUrl: `${process.env.VUE_APP_IMAGE_API}${record.dataUrl}`,
        //   },
        // ];
        this.imgUrl.url = record.dataUrl;
        this.form.setFieldsValue({
          title: record.title,
          seq: record.seq,
          image: record.dataUrl,
          linkUrl: record.linkUrl,
          jumpType: record.jumpType,
          jumpParams: record.jumpParams,
        });
      }
    }
    handleDelete(record: AdvertMedia) {
      this.delete([record.id]);
    }
    handleDeleteMulti() {
      const keys = this.rowSelection.selectedRowKeys;
      if (!keys || keys.length === 0) {
        return this.$error({
          title: `${this.$t('advert.delete_img_msg')}`, //请选择需要删除的广告图片
        });
      }
      this.$confirm({
        title: `${this.$t('advert.delete_img_confirm')}`, //确定要删除选中的广告图片？
        onOk: () => {
          this.delete(keys);
        },
      });
    }
    handleSave() {
      this.form.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          this.modal.confirmLoading = true;
          // const imageList: any[] = Array.isArray(value.image)
          //   ? value.image
          //   : value.image.fileList;
          // const dataUrl: string = imageList[imageList.length - 1].url;
          if (value.linkUrl) {
            if (value.jumpType !== '2' && value.jumpType !== '1') {
              this.modal.confirmLoading = false;
              return this.$message.error(`${this.$t('advert.jumpType_msg')}`); //请选择跳转链接类型
            } else if (value.jumpType === '1' && !value.jumpParams) {
              this.modal.confirmLoading = false;
              return this.$message.error(`${this.$t('advert.jumpParams_msg')}`); //请输入跳转链接参数
            }
          }
          let res: any;
          if (this.modal.data) {
            res = await advertMediaSave({
              id: this.modal.data.id,
              advertId: this.id,
              title: value.title ? value.title : '',
              seq: value.seq,
              dataUrl: this.imgUrl.url,
              linkUrl: value.linkUrl ? value.linkUrl : '',
              jumpType: value.jumpType ? value.jumpType : '',
              jumpParams: value.jumpParams ? value.jumpParams : '',
            });
          } else {
            res = await advertMediaSave({
              advertId: this.id,
              title: value.title ? value.title : '',
              seq: value.seq,
              dataUrl: this.imgUrl.url,
              linkUrl: value.linkUrl ? value.linkUrl : '',
              jumpType: value.jumpType ? value.jumpType : '',
              jumpParams: value.jumpParams ? value.jumpParams : '',
            });
          }
          if (!res || res.code !== ConstantField.RQ_SUCCESS) {
            this.modal.confirmLoading = false;
            this.imgUrl.url = '';
            return this.$message.error(res.msg);
          }
          this.$message.success(res.msg);
          this.imgUrl.url = '';
          this.modal.visible = false;
          await this.getAdvertInfo();
          this.table.updateTableData();
        }
      });
    }
    handleCancel() {
      this.modal.visible = false;
      this.imgUrl.url = '';
    }

    async delete(ids: Array<string>) {
      if (!ids) {
        return this.$error({
          title: this.$t('advert.delete_img_msg'), //请选择需要删除的广告图片
        });
      }
      const res = await advertMediaDel({ ids: ids.join(',') });
      if (res.code !== ConstantField.RQ_SUCCESS) {
        return this.$message.error(res.msg);
      }
      this.$message.success(res.msg);
      await this.getAdvertInfo();
      this.table.updateTableData();
      this.rowSelection.selectedRowKeys = [];
    }

    created() {
      // this.getAdvertInfo();
      this.getAdvertJumpTypes();
    }
  }
</script>

<style lang="less" scoped></style>
