<template>
  <div class="page">
    <ACard title="출금 수수료 리베이트 설정" bordered>
      <AForm :label-col="{ span: 6 }" :wrapper-col="{ span: 14 }">
        <AFormItem label="활성화">
          <ASwitch v-model="enabled" />
        </AFormItem>
        <AFormItem label="매장(%)">
          <AInputNumber v-model="store" :min="0" :max="100" />
        </AFormItem>
        <AFormItem label="총판(%)">
          <AInputNumber v-model="distributor" :min="0" :max="100" />
        </AFormItem>
        <AFormItem label="본사(%)">
          <AInputNumber v-model="hq" :min="0" :max="100" />
        </AFormItem>
        <AFormItem label="합계">
          <span>{{ total }}%</span>
        </AFormItem>
        <AFormItem label="최소 차익(USDT)">
          <AInputNumber v-model="minMargin" :min="0" :precision="2" />
        </AFormItem>
        <AFormItem>
          <AButton type="primary" :disabled="total !== 100" @click="save">
            저장
          </AButton>
        </AFormItem>
      </AForm>
    </ACard>
  </div>
</template>

<script lang="ts">
  import { Component, Vue } from 'vue-property-decorator';
  import {
    getWithdrawalRebateConfig,
    saveWithdrawalRebateConfig,
  } from '@/api/Rebate';

  @Component
  export default class WithdrawalRebateConfig extends Vue {
    enabled: boolean = true;
    store: number = 50;
    distributor: number = 30;
    hq: number = 20;
    minMargin: number = 0;

    get total() {
      return this.store + this.distributor + this.hq;
    }

    async mounted() {
      const res = await getWithdrawalRebateConfig();
      const cfg = res || {};
      if (cfg.enabled != null) {
        this.enabled = String(cfg.enabled) === 'true';
      }
      if (cfg.rates) {
        try {
          const r = JSON.parse(cfg.rates);
          if (r.store != null) {
            this.store = Number(r.store);
          }
          if (r.distributor != null) {
            this.distributor = Number(r.distributor);
          }
          if (r.hq != null) {
            this.hq = Number(r.hq);
          }
        } catch {}
      }
      if (cfg.minMargin != null) {
        this.minMargin = Number(cfg.minMargin);
      }
    }

    async save() {
      const payload = {
        enabled: this.enabled ? 'true' : 'false',
        rates: JSON.stringify({
          store: this.store,
          distributor: this.distributor,
          hq: this.hq,
        }),
        minMargin: String(this.minMargin != null ? this.minMargin : 0),
      };
      await saveWithdrawalRebateConfig(payload);
      (this as any).$message.success('저장되었습니다');
    }
  }
</script>

<style scoped>
  .page {
    padding: 16px;
  }
</style>
