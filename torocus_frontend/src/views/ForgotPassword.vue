<!--
 * @Description:
 * @Author ZhangYu
 * @Date 2019-12-16 10:15:54
 * @Params {}
 -->
<template>
  <div class="login-wrapper">
    <div class="login-wrapper__title">
      <div>Welcome</div>
      <span>加油管理平台</span>
    </div>
    <AForm
      class="login-box"
      :form="form"
      :layout="'horizontal'"
      @submit="handleSubmit"
    >
      <div style="font-size:16px" class="login-box__header">
        修改密码
      </div>
      <AFormItem style="margin-bottom: 8px;">
        <AInput v-decorator="formDecorator.account" placeholder="手机号">
          <AIcon slot="prefix" type="user" style="color: rgba(0,0,0,.25)" />
        </AInput>
      </AFormItem>
      <AFormItem id="spa2" style="margin-bottom: 20px;">
        <AInput
          v-decorator="formDecorator.checkcode"
          style="width:120px;margin-right:20px"
          type="checkcode"
          placeholder="验证码"
        >
          <AIcon slot="prefix" type="mail" style="color: rgba(0,0,0,.25)" />
        </AInput>
        <AButton style="padding:0 2px">
          获取验证码
        </AButton>
      </AFormItem>
      <AFormItem class="spa">
        <AButton
          type="primary"
          block
          html-type="submit"
          class="login-box__submit"
        >
          确认
        </AButton>
        <!--<span class="font-hint">还没有账号</span>
        <a-button type="link" class="font-size-hint clear-padding">
          立即注册
        </a-button>-->
      </AFormItem>
    </AForm>
  </div>
</template>

<script lang="ts">
  import { Component, Vue } from 'vue-property-decorator';
  import { login } from '@/api/Account';
  import ConstantField from '@/utils/ConstantFiled';

  @Component
  export default class ForgotPassword extends Vue {
    form!: any;
    formDecorator: any = {
      account: [
        'account',
        {
          rules: [{ required: true, message: '请输入账号' }],
        },
      ],
      checkcode: [
        'checkcode',
        {
          rules: [{ required: true, message: '请输入验证码' }],
        },
      ],
    };

    handleSubmit(e: Event) {
      e.preventDefault();
      this.form.validateFields(async (err: any, values: any) => {
        if (!err) {
          // const res = await login({
          //   username: values.account,
          //   password: values.password,
          // });
          // if (res.code !== ConstantField.RQ_SUCCESS) {
          //   //TODO
          //   return this.$message.error(res.msg);
          // } else if (!res.data) {
          //   return this.$router.push({ name: "500" });
          // }
          // // window.localStorage.setItem('sessionId', res.data.sessionId);
          // // window.localStorage.setItem('userName', res.data.user.userName);
          // this.$router.push("/home");
        }
      });
    }

    beforeCreate() {
      this.form = this.$form.createForm(this, {});
    }
  }
</script>

<style scoped lang="less">
  @padding: 10px;
  @width-login: 300px;
  @height-login: 310px;
  @translate-x: -5%;
  @translate-y: -5%;

  #spa2 /deep/ .ant-form-item-children {
    display: flex;
    justify-content: space-between;
  }

  .login-wrapper {
    width: 100vw;
    height: 100vh;
    background-image: linear-gradient(to bottom, #0061bd, #001529);
    min-width: @width-login + @padding * 2;
    min-height: @height-login + @padding * 2;
    /*background: url("../../assets/images/login_bg.jpg") no-repeat center center;*/
    /*background-size: cover;*/

    &__title {
      left: 16.82vw;
      top: 35vh;
      color: white;
      position: absolute;
      div {
        font-size: 54px;
        font-weight: 400;
      }
      span {
        font-size: 34px;
      }
    }
  }

  .login-box {
    margin: 0;
    position: absolute;
    width: @width-login;
    height: @height-login;
    right: 20%;
    top: 25%;
    transform: translate(@translate-x, @translate-y);
    padding: 30px;
    box-sizing: border-box;
    border-radius: @border-radius-base;
    box-shadow: @box-shadow;
    background: @white;

    &__header {
      color: @blue-6;
      font-size: 36px;
      font-weight: 400;
      margin-bottom: 20px;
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
