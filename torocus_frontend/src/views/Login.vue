<template>
  <div class="login-wrapper">
    <AForm
      class="login-box"
      :form="form"
      :layout="'horizontal'"
      @submit="handleSubmit"
    >
      <div class="login-box__header">
        <span class="login-box__title">Chronomancer</span>
      </div>
      <AFormItem>
        <AInput
          v-decorator="[
            'username',
            {
              rules: [{ required: true, message: $t('layout.inp_pld') }],
            },
          ]"
          :placeholder="$t('layout.account')"
        >
          <AIcon slot="prefix" type="user" style="color: rgba(0,0,0,.25)" />
        </AInput>
      </AFormItem>
      <AFormItem class="spa">
        <AInputPassword
          v-decorator="formDecorator.password"
          type="password"
          :placeholder="$t('layout.pwg')"
          autocomplete
        >
          <AIcon slot="prefix" type="lock" style="color: rgba(0,0,0,.25)" />
        </AInputPassword>
      </AFormItem>
      <AFormItem class="spa">
        <!-- <a-checkbox v-decorator="formDecorator.remember" class="border-radius">
          记住我
        </a-checkbox>-->
        <!-- <p style="margin:0px;text-align: right;">
          <a-button
            style="padding:0;visibility: hidden;"
            class="login-form-forgot"
            type="link"
            >忘记密码</a-button
          >
        </p> -->
        <AButton
          type="primary"
          block
          html-type="submit"
          class="login-box__submit"
        >
          {{ $t('layout.btn_login') }}
        </AButton>
        <!--<span class="font-hint">还没有账号</span>
        <a-button type="link" class="font-size-hint clear-padding">
          立即注册
        </a-button>-->
      </AFormItem>
      <AFormItem class="spa">
        <ARadioGroup v-model="value" @change="onChange">
          <ARadio :value="1">
            中文
          </ARadio>
          <ARadio :value="2">
            한국어
          </ARadio>
          <!-- <a-radio :value="3">English</a-radio> -->
        </ARadioGroup>
      </AFormItem>
    </AForm>
  </div>
</template>

<script lang="ts">
  import 'moment/locale/ko';
  import 'moment/locale/zh-cn';
  import moment from 'moment';
  // import zh_CN from "ant-design-vue/lib/locale-provider/zh_CN";
  // import ko_KR from "ant-design-vue/lib/locale-provider/ko_KR";
  // import en_US from "ant-design-vue/lib/locale-provider/en_US";
  moment.locale('zh-cn');
  moment.locale('ko');

  import { Component, Vue } from 'vue-property-decorator';
  import { login } from '@/api/Account'; //后台登录接口
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class Login extends Vue {
    value: number = 1;
    // zh_CN: any = zh_CN;
    // ko_KR: any = ko_KR; // require("ant-design-vue/lib/locale-provider/ko_KR")
    // en_US: any = en_US;
    KO: string = 'ko';
    ZH: string = 'zh-cn';
    EN: string = 'en_US';
    isK: boolean = false;

    form!: any;
    formDecorator: any = {
      username: [
        'username',
        {
          rules: [{ required: true, message: '请输入账号' }],
        },
      ],
      password: [
        'password',
        {
          valuePropName: 'checked',
          initialValue: true,
        },
      ],
      /* remember: [
      "remember",
      {
        valuePropName: "checked",
        initialValue: true
      }
    ] */
    };

    handleSubmit(e: Event) {
      e.preventDefault();
      this.form.validateFields(async (err: any, values: any) => {
        if (!err) {
          const res = await login({
            account: values.username,
            password: values.password,
          });
          // console.log(res);
          if (res.code !== ConstantField.RQ_SUCCESS) {
            //TODO
            return this.$message.error(res.msg);
          }
          // console.log(res.data);
          window.localStorage.setItem('sessionId', res.data.sessionId);
          window.localStorage.setItem('userName', res.data.nickName);
          window.localStorage.setItem('torocusType', res.data.type);
          // localStorage.setItem("userInfo", JSON.stringify(res.data.user));
          this.$router.push('/home');
        }
      });
    }

    beforeCreate() {
      this.form = this.$form.createForm(this, {});
    }
    onChange(e: any) {
      console.log(e.target.value);
      this.value = e.target.value;
      this.isK = !this.isK;
      this.$i18n.locale =
        this.value === 1 ? this.ZH : this.value === 2 ? this.KO : this.EN;
      window.localStorage.setItem('isK', this.isK ? 'true' : '');
      window.localStorage.setItem('t_language', this.$i18n.locale);
    }

    created() {
      this.isK = window.localStorage.getItem('isK') ? true : false;
      this.value =
        window.localStorage.getItem('t_language') == 'en_US'
          ? 3
          : window.localStorage.getItem('t_language') == 'ko'
          ? 2
          : 1;
      this.$i18n.locale =
        this.value === 3 ? this.EN : this.value === 2 ? this.KO : this.ZH;
      window.localStorage.setItem('isK', this.isK ? 'true' : '');
      window.localStorage.setItem('t_language', this.$i18n.locale);
    }
  }
</script>

<style scoped lang="less">
  @padding: 10px;
  @width-login: 340px;
  @height-login: 330px;
  @translate-x: -5%;
  @translate-y: -5%;

  .login-wrapper {
    width: 100vw;
    height: 100vh;
    background-image: linear-gradient(to bottom, #0061bd, #001529);
    min-width: @width-login + @padding * 2;
    min-height: @height-login + @padding * 2;
    background: url('../assets/images/login_bg.jpg') no-repeat center center;
    background-size: cover;
  }

  .login-box {
    margin: 0;
    position: absolute;
    width: @width-login;
    // height: @height-login;
    right: 20%;
    top: 25%;
    transform: translate(@translate-x, @translate-y);
    padding: 20px 30px;
    box-sizing: border-box;
    border-radius: @border-radius-base;
    box-shadow: @box-shadow;
    background: @white;

    &__header {
      display: flex;
      align-items: center;
      justify-content: center;
      color: @blue-6;
      font-size: 32px;
      font-weight: 500;
      margin-bottom: 24px;
    }

    &__title {
      display: inline-block;
      font-size: 32px;
      letter-spacing: 0.5px;
    }

    &__submit {
      margin-top: 25px;
    }
    .spa {
      margin-bottom: 0;
    }
  }
  @media screen and (max-width: 550px) {
    .login-box {
      left: @padding;
      transform: translate(0, @translate-y);
    }
  }
  @media screen and (max-height: 600px) {
    .login-box {
      top: @padding;
      transform: translate(@translate-x, 0);
    }
  }
  @media screen and (max-width: 550px) and (max-height: 600px) {
    .login-box {
      transform: none;
    }
  }
</style>
