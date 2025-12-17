<template>
  <div class="p_page">
    <h1>当前总算力：9999T</h1>
    <p>
      昨日总收益：
      <AInputNumber style="width:210px;" :min="0" :precision="2" />
      <AButton style="margin-left:10px;" type="primary">
        确认
      </AButton>
    </p>
    <WTable ref="table" :get-table="list" :columns="columns"></WTable>
  </div>
</template>

<script lang="ts">
  import { Columns } from '@/components/types/ATable';
  import { Component, Ref, Vue } from 'vue-property-decorator';
  // import { EnpHonorList } from "@/api/EnpHonor";
  // import { EnpHonorListRequire } from "@/api/types/EnpHonor";
  import { ListRequire } from '@/api/types/Response';
  import { Table } from '@/utils/Table';

  @Component({
    components: {},
  })
  export default class EnpHonorListPage extends Vue {
    @Ref() readonly table!: any;
    list: any = [
      {
        id: 'id101',
        name: '中洲杯',
        dataList: [
          {
            name: '2011年证书',
            url:
              'https://timgsa.baidu.com/timg?image&quality=80&size=b9999_10000&sec=1596691472103&di=9651730b1631e187a90a79a314cce022&imgtype=0&src=http%3A%2F%2Fa3.att.hudong.com%2F35%2F34%2F19300001295750130986345801104.jpg',
          },
        ],
      },
    ];

    columns: Columns = [
      {
        title: '时间',
        dataIndex: 'creatTime',
        align: 'center',
        customRender: Table.customRenderDate,
        // width: 315
      },
      {
        title: '算力（T）',
        dataIndex: 'name',
        align: 'center',
        // width: 315
      },
      {
        title: '总收益（FIL）',
        dataIndex: 'count',
        align: 'center',
        // width: 315
      },
      {
        title: '人数',
        dataIndex: 'num',
        align: 'center',
        // width: 315
      },
      {
        title: '每T分成',
        dataIndex: 'divid',
        align: 'center',
        // width: 315
      },
    ];

    handleSaved() {
      this.table.updateTableData();
    }
    /**
     * 获取列表数据
     * @param args
     */
    async getData(args: ListRequire) {
      // return await EnpHonorList(args);
    }
  }
</script>

<style lang="less" scoped>
  .p_page {
    h1 {
      font-size: 30px;
      font-weight: bold;
    }
  }
</style>
