<template>
  <div class="p-header">
    <template v-for="(item, key) in paramsData">
      <template v-if="item.type === 'input'">
        <span v-if="item.label" :key="key + 1">{{ $t(item.label) }}:</span>
        <AInput
          :key="key"
          v-model.trim="item.value"
          class="p-header_inp"
          :placeholder="item.placeholder ? $t(item.placeholder) : ''"
          :allow-clear="true"
          @change="e => handleChange(key, e)"
          @blur="eventChange(key, item.value)"
        />
        <!--  @pressEnter="eventChange(key, item.value)"-->
      </template>
      <template v-else-if="item.type === 'inputNum'">
        <span v-if="item.label" :key="key + 1">{{ $t(item.label) }}:</span>
        <AInputNumber
          :key="key"
          v-model.trim="item.value"
          class="p-header_inp"
          :placeholder="item.placeholder ? $t(item.placeholder) : ''"
          :allow-clear="true"
          style="width:100%"
          :min="0"
          :precision="2"
          @change="e => eventChange(key, e)"
        />
      </template>
      <template v-else-if="item.type === 'inpNumBetween'">
        <div :key="key" class="p-header_inpbox">
          {{ $t(item.label) }}:
          <template v-for="(i, k, index) in item.option">
            <AInputNumber
              :key="k"
              v-model.trim="i.value"
              class="p-header_inp"
              :placeholder="i.placeholder ? $t(item.placeholder) : ''"
              :allow-clear="true"
              :min="0"
              :precision="2"
              @change="e => handleNumChange(k, e)"
              @blur="eventChange(k, i.value)"
            />
            <!-- @pressEnter="eventChange(k, i.value)"-->
            <span v-if="index === 0" :key="k + index">
              ~
            </span>
          </template>
        </div>
      </template>
      <template v-else-if="item.type === 'select'">
        <span v-if="item.label" :key="key + 1">{{ $t(item.label) }}:</span>
        <ASelect
          :key="key"
          v-model.trim="item.value"
          :placeholder="item.placeholder ? $t(item.placeholder) : ''"
          class="p-header_inp"
          :allow-clear="item.noClear ? false : true"
          @change="e => handleSelectChange(key, e)"
        >
          <!-- v-model.trim="item.value" -->
          <ASelectOption
            v-for="option in item.options"
            :key="option.value"
            :value="option.value"
          >
            {{
              option.tname
                ? $t(option.tname)
                : option.desc
                  ? option.desc
                  : option.name
            }}
          </ASelectOption>
        </ASelect>
      </template>

      <template v-else-if="item.type === 'datepickerBetween'">
        <div :key="key" class="p-header_inpbox">
          {{ $t(item.label) }}:
          <template v-for="(i, k, index) in item.option">
            <ADatePicker
              :key="k"
              v-model.trim="i.value"
              class="p-header_inp"
              :placeholder="i.placeholder ? $t(item.placeholder) : ''"
              :allow-clear="item.noClear ? false : true"
              @change="e => handleTimeChange(k, e)"
            />
            <!-- @pressEnter="eventChange(k, i.value)"-->
            <span v-if="index === 0" :key="k + index">
              ~
            </span>
          </template>
        </div>
      </template>
      <template v-else-if="item.type === 'datepicker'">
        <span v-if="item.label" :key="key + 1">{{ $t(item.label) }}:</span>
        <ADatePicker
          :key="key"
          class="p-header_inp"
          :placeholder="item.placeholder ? $t(item.placeholder) : ''"
          :allow-clear="true"
          @change="e => handleTimeChange(key, e)"
        />
      </template>
    </template>
    <AIcon v-if="showicon" type="search"></AIcon>
    <!--  @click="search" -->
    <AButton
      v-if="btnLable"
      class="p-header_btn"
      type="primary"
      @click="handleBtnClick"
    >
      {{ btnLable }}
    </AButton>
    <AButton
      v-if="hasAdd"
      class="p-header_btn"
      type="primary"
      :icon="lable === '新增' ? 'plus' : ''"
      @click="handleAdd"
    >
      {{ $t('btn.add') }}
    </AButton>
    <div class="clear" />
  </div>
</template>

<script lang="ts">
  import { Component, Emit, Prop, Vue, Watch } from 'vue-property-decorator';
  import {
    FilterConfig,
    FilterConfigSelect,
    RadioOption,
    SelectOption,
    TimerConfig,
    TimerData,
  } from '@/components/types/WFilter';
  import { Moment } from 'moment';

  @Component
  export default class PHeader extends Vue {
    filterData: { [key: string]: any } = {};
    paramsData: any = null;

    @Prop({
      type: Object as () => FilterConfig,
    })
    params!: FilterConfig;
    @Watch('params', {
      immediate: true,
      deep: true,
    })
    onDataChange() {
      if (this.params) {
        this.paramsData = this.params;
      } else {
      }
    }

    @Prop({
      type: Boolean,
      default: true,
    })
    showicon?: boolean;

    @Prop({
      type: Boolean,
      default: true,
    })
    hasAdd?: boolean;

    @Prop({
      type: String,
      default: '新增',
    })
    lable?: string;

    @Prop({
      type: String,
    })
    btnLable?: string;

    //   @Emit()
    //   filterChange(filters: object) {}

    @Emit('filterChange') send(filters: object) {}

    @Emit('add') click(add: boolean) {}
    handleAdd() {
      this.click(true);
    }

    @Emit('btnClick') btnClick(add: boolean) {}
    handleBtnClick() {
      this.btnClick(true);
    }

    search() {
      this.send(this.filterData);
    }

    eventChange(key: any, value: any) {
      // console.log("eventChange");
      // console.log(`key:${key},value:${value}`);
      this.filterData[key] = value;
      this.send(this.filterData);
    }
    handleSelectChange(key: any, e: any) {
      this.eventChange(key, e);
    }
    handleChange(key: any, e: any) {
      // console.log("handleChange");
      // console.log(e.target.value);
      if (!e.target.value) {
        this.eventChange(key, null);
      }
    }
    handleNumChange(key: any, e: any) {
      // console.log("handleNumChange");
      // console.log(e);
      // if (!e.target.value) {
      //   this.eventChange(key, null);
      // }
    }
    handleTimeChange(key: any, e: any) {
      this.eventChange(key, e ? Number(e) : null);
    }
  }
</script>
<style lang="less" scoped>
  @margin: 15px;
  .p-header {
    border-bottom: 1px solid @line-color;
    padding-bottom: 20px;
    padding-top: 10px;
    &_inp {
      width: 210px !important;
      margin-right: @margin;
      margin-bottom: @margin;
    }
    &_inpbox {
      display: inline-block;
      .p-header_inp {
        width: 160px !important;
        margin-right: 0;
        margin-bottom: @margin;
        &:last-of-type {
          margin-right: @margin;
        }
      }
    }
    &_btn {
      float: right;
      margin-left: @margin;
    }
  }
</style>
