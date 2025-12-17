<!--
 * @Author: pengjie
 * @Date: 2020-08-26 15:10:19
 * @LastEditors: pengjie
 * @LastEditTime: 2021-01-11 14:38:33
 * @Description: 
 -->
<template>
  <!-- <h1 style="text-align: center; margin-top: 30vh">
    {{ $t("layout.title") }}
  </h1> -->
  <div class="p_page">
    <p
      v-if="type == 1"
      style="border-bottom: 1px solid #d9d9d9;padding-bottom:20px;"
    >
      <ATag
        class="p_tag"
      >
        {{ $t("home.day_add") }}：{{ data["dayNum"] }}
      </ATag
      >
      <ATag
        class="p_tag"
      >
        {{ $t("home.week_add") }}：{{ data["weekNum"] }}
      </ATag
      </a-tag>
      <ATag
        class="p_tag"
      >
        {{ $t("home.month_add") }}：{{ data["monthNum"] }}
      </ATag
      </a-tag>
      <ATag
        class="p_tag"
      >
        {{ $t("home.three_month_add") }}：{{ data["threeMonthNum"] }}
      </ATag
      </a-tag>
      <ATag
        class="p_tag"
      >
        {{ $t("home.half_year_add") }}：{{ data["halfYearsNum"] }}
      </ATag
      >
      <ATag
        class="p_tag"
      >
        {{ $t("home.all_user") }}：{{ data["allNum"] }}
      </ATag
      >
    </p>
    <ADescriptions
      :title="`${$t('home.name')}:${data['nickname']}`"
      :column="{ xxl: 2, xl: 2, lg: 2, md: 2, sm: 2, xs: 1 }"
    >
      <!-- <a-descriptions-item class="des-name" :span="2" :label="$t('home.name')">
        {{ data["name"] }}
      </a-descriptions-item> -->
      <template v-for="item in type == 3 ? desItem : desItem1">
        <ADescriptionsItem
          v-if="item.type === 'img'"
          :key="item.name"
          :label="$t(item.name)"
        >
          <VueQr :text="href" :size="155" :margin="5"></VueQr>
          <div class="copy" @click="copyUrl">
            {{ $t("home.copy_code") }}
          </div>
        </ADescriptionsItem>
        <ADescriptionsItem
          v-else-if="item.type === 'date'"
          :key="item.name"
          :label="$t(item.name)"
        >
          {{ data[item.data] | dateToMFilter }}
        </ADescriptionsItem>
        <ADescriptionsItem
          v-else-if="item.type === 'rate'"
          :key="item.name"
          :label="$t(item.name)"
        >
          {{
            data[item.data]
              ? `${data[item.data]}%`
              : "-"
          }}
        </ADescriptionsItem>
        <ADescriptionsItem
          v-else-if="item.type === 'link'"
          :key="item.name"
          :label="$t(item.name)"
        >
          {{
            data[item.data] !== 0
              ? data[item.data]
                ? data[item.data]
                : "-"
              : 0
          }}

          <!-- <a-popconfirm :title="$t('home.withdrawal')+'?'" @confirm="confirm"
            :disabled="data[item.data] > 0 ? false : true"> -->
          <AButton
            type="link"
            :disabled="data[item.data] > 0 ? false : true"
            :loading="confirmLoading"
            @click="handleWithdrawal"
          >
            {{ $t("home.withdrawal") }}
          </AButton
          >
          <!-- </a-popconfirm> -->
          <AButton type="link" @click="visible = true">
            {{
              $t("home.withdrawal_record")
            }}
          </AButton>
        </ADescriptionsItem>
        <ADescriptionsItem v-else :key="item.name" :label="$t(item.name)">
          {{ data[item.data] ? data[item.data] : "-" }}
        </ADescriptionsItem>
      </template>
    </ADescriptions>

    <AModal
      :title="$t('home.withdrawal_record')"
      :visible="visible"
      :mask-closable="false"
      :footer="null"
      :width="800"
      @cancel="visible = false"
    >
      <WTable ref="table" :get-table="getRecordData" :columns="columns">
      </WTable>
    </AModal>

    <AModal
      :title="$t('home.withdrawal')"
      :visible="visible1"
      :confirm-loading="confirmLoading"
      :mask-closable="false"
      @ok="handleSave"
      @cancel="handleCancel"
    >
      <AForm :form="form" :label-col="{ span: 6 }" :wrapper-col="{ span: 18 }">
        <AFormItem :label="$t('home.withdrawal')" required>
          <AInputNumber
            v-decorator="[
              'amount',
              {
                rules: [{ required: true, message: $t('layout.inp_pld') }],
              },
            ]"
            :min="0"
            :precision="2"
          />
        </AFormItem>
      </AForm>
    </AModal>

    <AModal
      :visible="successVisible"
      :mask-closable="false"
      :footer="null"
      :width="300"
      @cancel="successVisible = false"
    >
      <AResult
        status="success"
        :title="$t('home.withdrawal_sucess')"
        :sub-title="$t('home.withdrawal_sucess_msg')"
      >
        <template #extra>
          <AButton
            key="console"
            type="primary"
            @click="successVisible = false"
          >
            {{ $t("btn.ok") }}
          </AButton>
        </template>
      </AResult>
    </AModal>
    <AModal
      :visible="errorVisible"
      :mask-closable="false"
      :footer="null"
      :width="300"
      @cancel="errorVisible = false"
    >
      <AResult
        status="error"
        :title="$t('home.withdrawal_fail')"
        :sub-title="msg ? msg : $t('home.withdrawal_fail_msg')"
      >
        <template #extra>
          <AButton key="console" type="primary" @click="errorVisible = false">
            {{ $t("btn.ok") }}
          </AButton>
        </template>
      </AResult>
    </AModal>
  </div>
</template>

<script lang="ts">
  import { Component, Ref, Vue } from "vue-property-decorator";
  // import QRCode from "qrcodejs2";
  import { Columns } from "@/components/types/ATable";
  import { dateToMFilter } from "@/utils/Filter";
  import { getInfo, withdrawCash, withdrawCashList } from "@/api/Account";
  import { ListRequire } from "@/api/types/Response";
  import { Table } from "@/utils/Table";
  import ConstantField from "@/utils/ConstantFiled";
  import vueQr from "vue-qr";

  @Component({
    components: {
      vueQr,
    },
    filters: {
      dateToMFilter,
    },
  })
  export default class Home extends Vue {
    @Ref() readonly table!: any;
    type: number | string = '';
    href: string = '';

    visible: boolean = false;
    visible1: boolean = false;
    successVisible: boolean = false;
    errorVisible: boolean = false;
    msg: string = '';
    form: any = null; // form 表单
    confirmLoading: boolean = false; // 是否显示确认按钮 loading

    desItem: any = [
      // {
      //   name: "home.name",
      //   data: "name",
      // },
      {
        name: 'layout.account',
        data: 'account',
      },
      {
        name: 'home.level',
        data: 'typeName',
      },
      {
        name: 'home.rate',
        data: 'rebateRate',
        type: 'rate',
      },
      {
        name: 'home.date',
        data: 'created',
        type: 'date',
      },
      {
        name: 'home.int_code',
        data: 'inviteCode',
      },
      {
        name: 'home.dev_person',
        data: 'agentName',
      },
      {
        name: 'home.amount',
        data: 'totalAmount',
        type: 'link',
      },
      {
        name: 'home.inv_next',
        data: 'inv_next',
        type: 'img',
      },
    ];

    desItem1: any = [
      // {
      //   name: "home.name",
      //   data: "name",
      // },
      {
        name: 'layout.account',
        data: 'account',
      },
      {
        name: 'home.level',
        data: 'typeName',
      },
      {
        name: 'home.rate',
        data: 'rebateRate',
        type: 'rate',
      },
      {
        name: 'home.date',
        data: 'created',
        type: 'date',
      },
      {
        name: 'home.amount',
        data: 'totalAmount',
        type: 'link',
      },
    ];

    data: any = {};

    columns: Columns = [
      {
        title: 'home.money', //金额
        dataIndex: 'amount',
        align: 'center',
        //   width: 85,
      },
      {
        title: 'home.date_time', //日期
        dataIndex: 'created',
        align: 'center',
        customRender: Table.customRenderTime,
        // width: 95,
      },
    ];

    // 提现
    async handleWithdrawal() {
      const that = this;
      this.confirmLoading = true;
      const res = await withdrawCash();
      if (!res || res.code !== ConstantField.RQ_SUCCESS) {
        this.confirmLoading = false;
        that.msg = res.msg;
        that.errorVisible = true;
      } else {
        this.confirmLoading = false;
        that.successVisible = true;
        this.getData();
      }
    }

    async handleSave() {
      const that = this;
      this.form.validateFields(async (errors: Error[], value: any) => {
        if (!errors) {
          this.confirmLoading = true;
          const res = await withdrawCash(value.amount);
          if (!res || res.code !== ConstantField.RQ_SUCCESS) {
            that.confirmLoading = false;
            return that.$message.error(res.msg);
          }
          that.$message.success(res.msg);
          this.form.resetFields();
          this.visible1 = false;
          this.confirmLoading = false;
        }
      });
    }

    handleCancel() {
      this.form.resetFields();
      this.visible1 = false;
    }

    //
    async getRecordData(args: ListRequire) {
      return await withdrawCashList({ ...args });
    }

    // 复制链接
    copyUrl() {
      const domInput = document.createElement('input');
      domInput.value = this.href;
      document.body.appendChild(domInput); // 添加input节点
      domInput.select(); // 选择对象;
      document.execCommand('Copy'); // 执行浏览器复制命令
      this.$message.success(`${this.$t('home.copy_code_msg')}`);
      domInput.remove();
    }

    async getData() {
      const res = await getInfo();
      if (res.code != 200) {
        return this.$message.error(res.msg);
      }
      this.data = res.data;
      if (this.type == 3) {
        this.href = `${process.env.VUE_APP_SHARE_URL}?inviteCode=${
          res.data.inviteCode
        }&language=${window.localStorage.getItem('t_language')}`;
      }
    }

    created() {
      this.form = this.$form.createForm(this, {});
      this.type = Number(window.localStorage.getItem('torocusType'));
      this.getData();
    }
  }
</script>
<style lang="less" scoped>
  .copy {
    margin-left: 5px;
    color: #3583f8;
    cursor: pointer;
  }

  .p_tag {
    font-size: 14px;
    padding: 10px;
  }
</style>
