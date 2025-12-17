/*
 * @Author: pengjie
 * @Date: 2020-08-31 12:10:46
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-02 12:17:02
 * @Description:
 */
import { Columns } from '@/components/types/ATable';
export interface ReadConfig {
  label?: string | boolean;
  isImg?: boolean;
  isDate?: boolean;
  filtersName?: string;
}
export interface DescConfig {
  [key: string]: ReadConfig;
}

export interface OrderInfoType {
  title?: string;
  config?: DescConfig;
  data?: any;
  tableData?: any;
  columns?: Columns;
}

/* 新增商品-form表单配置 */
export interface formInputItem {
  label?: string | boolean;
  type?: string;
  required?: boolean;
  disabled?: boolean;
  rules?: Array<any>;
  value?: string | number | boolean;
  placeholder?: string;
  span?: number;
  extra?: string;
  labelCol?: number;
  wrapperCol?: number;
}
export interface formInputNumItem extends formInputItem {
  formatter?: Function;
  parser?: Function;
  max?: number;
  min?: number;
  precision?: number;
  decimalSeparator?: string;
}
export interface formSelectItem extends formInputItem {
  options?: Array<object>;
  labelName?: string;
  labelValue?: string;
}
export interface formDateItem extends formInputItem {
  disabledDate?: Function;
  mode?: string;
  valueFormat?: string;
  format?: string | string[];
}
export interface formConfig {
  [key: string]:
    | formInputItem
    | formSelectItem
    | formInputNumItem
    | formDateItem;
}
export interface formCardConfig {
  title?: string;
  config?: formConfig;
}
