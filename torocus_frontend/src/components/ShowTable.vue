<template>
  <ATable
    :loading="loading"
    :data-source="dataSource"
    :columns="columns"
    :custom-row="customRow"
    :row-selection="
      hasrowSelection
        ? { columnWidth: 20, onChange: onselectChange }
        : rowSelection
          ? rowSelection
          : null
    "
    :row-key="rowKey"
    :size="size"
    :children-column-name="childrenColumnName"
    :pagination="false"
    :bordered="bordered"
  >
    <template v-if="$slots.title" slot="title">
      <slot name="title" />
    </template>
    <template v-if="$slots.footer" slot="footer">
      <slot name="footer" />
    </template>
    <template
      v-for="(item, i) in config"
      :slot="item.scopedSlots.customRender"
      slot-scope="text, record, index"
    >
      <slot
        v-if="$scopedSlots[item.scopedSlots.customRender]"
        :name="item.scopedSlots.customRender"
        :text="text"
        :record="record"
        :index="index"
      >
        <!--columns 这个显示的列 已经从父组件传过来的， 这一段要改成从父组件里面传进来？ 如何传-->
      </slot>
    </template>
  </ATable>
</template>

<script lang="ts">
  import {
    Columns,
    RowSelection,
    Scroll,
    TablePagination,
  } from '@/components/types/ATable';
  import { Component, Emit, Prop, Vue, Watch } from 'vue-property-decorator';
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class WTable extends Vue {
    @Prop({
      type: Array as () => Columns,
      default: () => {
        return [{}];
      },
    })
    columns!: Columns;

    @Prop({
      type: String,
      default: 'children',
    })
    childrenColumnName?: string;

    @Prop({
      type: [String, Function],
      default: 'id',
    })
    rowKey!: string | Function;

    @Prop({
      type: [Array, Function],
      required: true,
    })
    getTable!: Array<Object> | Function;

    @Prop({
      type: Object as () => Scroll,
    })
    scroll!: Scroll;

    @Prop({
      type: Object as () => RowSelection,
    })
    rowSelection!: RowSelection;
    @Emit('onselectChange') send(rowdata: any) {}
    onselectChange(selectedRowKeys: any, selectedRows: any) {
      this.selprojectList = selectedRows;
      this.send(this.selprojectList);
    }
    @Prop({
      type: Boolean,
      default: false,
    })
    hasrowSelection?: boolean;

    @Prop({
      type: String,
      default: 'middle',
    })
    size?: string;

    @Prop({
      type: Boolean,
      default: true,
    })
    bordered?: boolean;

    @Prop({
      type: Boolean,
      default: false,
    })
    noPagination?: boolean;

    @Prop({
      type: Function,
      default: () => {},
    })
    customRow?: Function;

    scrollData: Scroll | null = null;
    dataSource: Array<any> = [];
    loading: boolean = false;
    selprojectList: any = [];

    @Watch('scroll', { immediate: true, deep: true })
    onScrollChange() {
      this.scrollData = this.scroll;
    }

    @Watch('getTable', { immediate: true, deep: true })
    onTableDataChange() {
      if (Array.isArray(this.getTable)) {
        this.dataSource = this.getTable;
      }
    }

    @Watch('columns', { immediate: true, deep: true })
    onColumnsChange() {
      if (!this.scroll) {
        const minWidth = 80;
        let total = 0;
        this.columns.forEach(item => {
          if (item.width && !Number.isNaN(Number(item.width))) {
            total += Number(item.width);
          } else {
            total += minWidth;
          }
        });
        if (this.rowSelection) {
          if (
            this.rowSelection.columnWidth &&
            !Number.isNaN(Number(this.rowSelection.columnWidth))
          ) {
            total += Number(this.rowSelection.columnWidth);
          } else {
            total += minWidth;
          }
        }
        total *= 1.1;
        this.scrollData = {
          x: total,
        };
      }
    }

    async fetchTableData() {
      if (typeof this.getTable === 'function') {
        this.loading = true;
        const res = await this.getTable();
        this.loading = false;
        // console.log(res);
        if (res.code !== ConstantField.RQ_SUCCESS) {
          //TODO
          return this.$message.error(res.msg);
        }
        this.dataSource = res.data.list;
      } else {
        this.dataSource = this.getTable;
      }
    }

    /**
     * 更新
     */
    updateTableData() {
      this.fetchTableData();
    }

    created() {
      this.fetchTableData();
    }

    get config() {
      return this.columns!.filter((item: any) => item.scopedSlots);
    }
  }
</script>

<style scoped lang="less"></style>
