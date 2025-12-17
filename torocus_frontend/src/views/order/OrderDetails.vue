<!--
 * @Author: pengjie
 * @Date: 2020-08-31 11:45:41
 * @LastEditors: pengjie
 * @LastEditTime: 2020-08-31 11:45:41
 * @Description: 
 -->
<template>
  <div class="page">
    <PPageHeader :title="title" path="YslOrder"></PPageHeader>
    <PDescriptions :title="orderProcess.title">
      <template #main>
        <!--  :current="orderProcess.data.length - 1" -->
        <ASteps :current="orderStatus == 4 ? 1 : orderStatus" progress-dot>
          <AStep title="待支付" />
          <template v-if="orderStatus < 4">
            <AStep title="待发货" />
            <AStep title="待收货" />
            <AStep title="已完成" />
          </template>
          <AStep v-else title="已取消" />
          <!--:description="data.successTime"-->
          <!-- <a-step
            v-for="item in orderProcess.data"
            :key="item.id"
            :title="item.title"
          /> -->
        </ASteps>
      </template>
    </PDescriptions>
    <PDescriptions
      :title="orderInfo.title"
      :config="orderInfo.config"
      :data="orderInfo.data"
    ></PDescriptions>
    <PDescriptions
      :title="deliverInfo.title"
      :config="deliverInfo.config"
      :data="deliverInfo.data"
    ></PDescriptions>
    <PDescriptions :title="orderGoods.title">
      <template #main>
        <ShowTable
          :columns="orderGoods.columns"
          :get-table="orderGoods.tableData"
        ></ShowTable>
      </template>
    </PDescriptions>
  </div>
</template>

<script lang="ts">
  import { Component, Prop, Vue } from 'vue-property-decorator';
  import { OrderInfoType } from '@/components/types/PDescriptions';
  import { orderView } from '@/api/Order';
  import PDescriptions from '@/components/PDescriptions.vue';
  import PPageHeader from '@/components/PPageHeader.vue';
  import ShowTable from '@/components/ShowTable.vue';

  @Component({
    components: { PPageHeader, PDescriptions, ShowTable },
  })
  export default class extends Vue {
    @Prop({
      type: String,
      required: false,
    })
    id!: number | string; // 用户id
    orderData: any = null;
    orderStatus: number = 1;
    title: string = '';
    orderInfo: OrderInfoType = {
      title: '订单信息',
      config: {
        orderSn: {
          label: '订单编号',
        },
        totalPrice: {
          label: '交易金额',
        },
        rebateAmount: {
          label: '已返金额',
        },
        orderStatus: {
          label: '订单状态',
        },
        gmtCreate: {
          label: '创建时间',
          isDate: true,
        },
        orderPayTime: {
          label: '支付时间',
          isDate: true,
        },
        score: {
          label: '积分',
        },
        shippingFee: {
          label: '邮费（元）',
        },
      },
      data: {
        no: 'no121515',
      },
    };
    orderProcess: OrderInfoType = {
      title: '订单进度',
      data: [
        { id: 'process1', title: '待支付' },
        { id: 'process2', title: '已取消' },
      ],
    };
    deliverInfo: OrderInfoType = {
      title: '收货信息',
      config: {
        receiver: {
          label: '收货人',
        },
        phone: {
          label: '联系方式',
        },
        address: {
          label: '收货地址',
        },
      },
      data: {
        receiver: 'sd',
        phone: 'asdsd',
        address: 'dsda',
      },
    };
    orderGoods: OrderInfoType = {
      title: '商品信息',
      columns: [
        {
          title: '商品名',
          dataIndex: 'name',
          align: 'center',
        },
        {
          title: '算力',
          dataIndex: 'sl',
          align: 'center',
        },
        {
          title: '商品单价',
          dataIndex: 'salePrice',
          align: 'center',
        },
        {
          title: '商品数量',
          dataIndex: 'goodsNum',
          align: 'center',
        },
        {
          title: '总价',
          dataIndex: 'totalSalePrice',
          align: 'center',
        },
      ],
      tableData: [],
    };

    created() {
      this.getData();
    }

    async getData() {
      // console.log(this.id);
      const res = await orderView(this.id);
      if (res.code != 200) {
        this.$message.error(res.msg);
      }
      this.title = `订单编号${res.data.orderSn}`;
      this.orderData = res.data;
      this.deliverInfo.data = res.data.receivingAddressDto;
      this.deliverInfo.data.address = res.data.receivingAddressDto.areaFullDesc
        ? `${res.data.receivingAddressDto.areaFullDesc} ${
            res.data.receivingAddressDto.address
              ? res.data.receivingAddressDto.address
              : ''
          }`
        : null;
      this.orderInfo.data = res.data;
      this.orderStatus = res.data.orderStatus;
      let status = '';
      switch (res.data.orderStatus) {
        case 0:
          status = '待支付';
          break;
        case 1:
          status = '待发货';
          break;
        case 2:
          status = '待收货';
          break;
        case 3:
          status = '已完成';
          break;
        case 99:
          status = '已取消';
          break;
      }
      this.orderInfo.data.orderStatus = status;
      this.orderGoods.tableData = res.data.commodityDetailDtos;
    }
  }
</script>

<style lang="less" scoped>
  .page {
    margin-top: 20px;
  }
</style>
