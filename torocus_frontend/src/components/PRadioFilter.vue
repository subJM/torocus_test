<template>
  <div class="p_radio">
    <div v-for="(item, key, index) in params" :key="key" class="p_radio-item">
      {{ item.label }}：
      <ARadioGroup
        v-model.trim="item.value"
        @change="e => handleChange(key, e)"
      >
        <ARadioButton
          v-for="options in item.options"
          :key="options.key + index + options.name"
          :value="options.key"
        >
          {{ options.name }}
        </ARadioButton>
      </ARadioGroup>
    </div>
  </div>
</template>

<script lang="ts">
  import { Component, Emit, Prop, Vue } from 'vue-property-decorator';

  @Component
  export default class PRadioFilter extends Vue {
    filterData: { [key: string]: any } = {};

    @Prop({
      type: Object,
    })
    params!: any;

    //   @Emit()
    //   filterChange(filters: object) {}

    @Emit('filterChange') send(filters: object) {}

    search() {
      this.send(this.filterData);
    }

    eventChange(key: any, value: any) {
      // console.log(`key:${key},value:${value}`);
      this.filterData[key] = value;
      this.send(this.filterData);
    }
    handleChange(key: any, e: any) {
      this.eventChange(key, e.target.value);
    }
  }
</script>
<style lang="less" scoped>
  .p_radio {
    margin: 20px 0;
    font-size: 14px;
    &-item {
      margin-top: 10px;
      &:first-of-type {
        margin-top: 0;
      }
      .ant-radio-group {
        border: 0;
        .ant-radio-button-wrapper {
          border: 1px solid #d9d9d9;
          border-radius: @border-radius-base;
          margin-right: 15px;
          padding: 0 7px;
          height: 23px;
          line-height: 20px;
          &:not(:first-child)::before {
            width: 0;
            background-color: #fff;
          }
          &:not(:last-child)::before {
            width: 0;
            background-color: #fff;
          }
        }
        .ant-radio-button-wrapper-checked:not(.ant-radio-button-wrapper-disabled) {
          border: 1px solid #1890ff;
          border-radius: @border-radius-base;
          box-shadow: none;
        }
      }
    }
  }
</style>
