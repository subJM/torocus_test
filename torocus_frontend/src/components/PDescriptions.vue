<!--
 * @Author: pengjie
 * @Date: 2020-08-31 12:05:32
 * @LastEditors: pengjie
 * @LastEditTime: 2020-09-01 10:06:41
 * @Description: 
 -->
<template>
  <ACard :title="title" :bordered="bordered">
    <template slot="extra">
      <slot name="extra" />
    </template>
    <slot name="main" />
    <ADescriptions :column="{ xxl: 3, xl: 3, lg: 2, md: 1, sm: 1, xs: 1 }">
      <template v-for="(item, key) in config">
        <ADescriptionsItem v-if="item.isImg" :key="key" :label="item.label">
          {{ data[key] | parseImageUrl }}
        </ADescriptionsItem>
        <ADescriptionsItem
          v-else-if="item.isDate"
          :key="key"
          :label="item.label"
        >
          {{ data[key] | dateFilter }}
        </ADescriptionsItem>
        <ADescriptionsItem v-else :key="key" :label="item.label">
          {{ data[key] ? data[key] : '-' }}
        </ADescriptionsItem>
      </template>
    </ADescriptions>
  </ACard>
</template>

<script lang="ts">
  import { Component, Emit, Prop, Vue } from 'vue-property-decorator';
  import { dateFilter, parseImageUrl } from '@/utils/Filter';
  import { DescConfig, ReadConfig } from '@/components/types/PDescriptions';

  @Component({
    filters: { dateFilter, parseImageUrl },
  })
  export default class PDescriptions extends Vue {
    //标题
    @Prop({
      type: String,
    })
    title!: string;

    // 配置信息
    @Prop({
      type: Object as () => DescConfig,
    })
    config!: DescConfig;

    // 传入数据
    @Prop({
      type: Object,
    })
    data!: any;

    @Prop({
      type: Boolean,
      default: true,
    })
    bordered!: boolean;
  }
</script>

<style scoped></style>
