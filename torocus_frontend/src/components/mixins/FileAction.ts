/*
 * @Author: pengjie
 * @Date: 2020-08-26 15:10:19
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-02 18:08:26
 * @Description:
 */
import { Component, Mixins } from 'vue-property-decorator';
import { Response } from '@/api/types/Response';
import { upload } from '@/api/Account';
import ConstantField from '@/utils/ConstantFiled';
import PreView from '@/components/mixins/PreView';

@Component
export default class FileAction extends Mixins(PreView) {
  /* 文件删除 */
  deleteFile(index: number, fileList: any) {
    fileList.splice(index, 1);
  }
  /* 上传文件-多文件列表 */
  beforeUpload(file: File, fileList: any, type?: any) {
    this.handleUpload(file, fileList, type);
    return false;
  }
  async handleUpload(file: File, fileList: any, type?: any) {
    const res = await upload({ file: file, ruleCode: (this as any).ruleCode }); //"project"
    if (!res || res.code !== ConstantField.RQ_SUCCESS) {
      return this.$message.error(res.msg);
    }
    // this.$message.success(res.msg);
    const filedata: any = {
      name: file.name,
      url: res.data,
    };
    if (type) {
      filedata.type = type;
    }
    fileList.push(filedata);
  }
  /* 上传文件-单文件 */
  beforeImgUpload(file: File, fileName: any, key: string) {
    this.handleImgUpload(file, fileName, key);
    return false;
  }
  async handleImgUpload(file: File, fileName: any, key: string) {
    const res = await upload({ file: file, ruleCode: (this as any).ruleCode }); //"project"
    if (!res || res.code !== ConstantField.RQ_SUCCESS) {
      return this.$message.error(res.msg);
    }
    this.$set(fileName, key, res.data);
    // fileName[key] = res.data;
  }
}
