export interface BaseTableData<T> {
  list: Array<T>;
  total: number;
  current?: number;
  pageSize?: number;
}

export interface TableParam {
  pageNo?: number; // 当前页数，1表示第一页
  pageSize?: number;
}
