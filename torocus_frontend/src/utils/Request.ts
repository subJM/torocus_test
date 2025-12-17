import axios, {
  AxiosInstance,
  AxiosPromise,
  AxiosRequestConfig,
  AxiosResponse,
} from 'axios';
import ConstantField from '@/utils/ConstantFiled';
import router from '@/router';

/**
 * axios.defaults.witorocusredentials = true;
 */
axios.defaults.withCredentials = true;
declare type Methods =
  | 'get'
  | 'GET'
  | 'delete'
  | 'DELETE'
  | 'head'
  | 'HEAD'
  | 'options'
  | 'OPTIONS'
  | 'post'
  | 'POST'
  | 'put'
  | 'PUT'
  | 'patch'
  | 'PATCH';

/**
 * transformRequest 函数数组
 */
interface Config {
  data?: any;
  params?: any;
  url?: string;
  headers?: any;
  responseType?: string;
  transformRequest?: Array<any>;
}

// const language = window.localStorage.getItem("t_language");

export default class Request {
  private instance: AxiosInstance | null = null;

  constructor() {
    if (this.instance === null) {
      //如果是mock测试模式
      const mockMode = process.env.VUE_APP_MOCK || 'No_Mock';
      if (mockMode.indexOf('Mock') > -1) {
        this.instance = axios.create({
          baseURL: process.env.VUE_APP_URL || '/api',
          timeout: 5000, // request timeout
        });
      } else {
        this.instance = axios.create({
          baseURL: process.env.VUE_APP_URL || '/api',
          timeout: 50000, // request timeout
        });
      }
      this.initInterceptors();
    }
  }

  /**
   * 初始化请求响应的拦截器
   */
  private initInterceptors(): void {
    this.instance!.interceptors.request.use(
      (config: AxiosRequestConfig) => {
        const language = window.localStorage.getItem('t_language');
        // console.log(language);
        Object.assign(config.headers, {
          'globle-language':
            language == 'ko'
              ? 'ko_KR'
              : language == 'en_US'
                ? 'en_US'
                : 'zh_CN',
        });
        const sid = window.localStorage.getItem('sessionId');
        if (sid) {
          Object.assign(config.headers, {
            sessionId: sid,
          });
        } else {
          // 登录页不能再跳转至登录页，否则要报错
          // router.push('/login');
        }
        return config;
      },
      error => {
        Promise.reject(error);
      }
    );

    this.instance!.interceptors.response.use(
      (response: AxiosResponse) => {
        if (
          response.data &&
          response.data.code === ConstantField.RQ_NOT_LOGIN
        ) {
          window.localStorage.clear();
          // console.log(window.location.href);
          const href = window.location.href;
          // console.log(href.includes("login"));
          if (!href.includes('login')) {
            router.push({
              name: 'login',
            });
          }
        }
        // console.log(response);
        return response;
      },
      error => {
        return error;
      }
    );
  }
  /**
   * @param {string} url 请求连接
   * @param {string} method HTTP方式
   * @param {any} data 数据
   * @returns {Promise} 返回的异步
   */
  createAPI(url: string, method: Methods, data: any = {}): AxiosPromise {
    const config: Config = {};
    if (method === 'get' || method === 'GET') {
      config.params = data;
    } else {
      config.data = data;
    }
    return this.instance!(
      (Object as any).assign(config, {
        method,
        url,
      })
    );
  }

  createFormAPI(
    url: string,
    method: Methods,
    data: any = {},
    responseType?: string
  ) {
    if (!responseType) {
      responseType = 'json';
    }
    const config: Config = {
      data: data,
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      responseType,
      transformRequest: [],
    };
    config.transformRequest = [
      function(data: { [x: string]: string | number | boolean }) {
        let ret = '';
        for (const key in data) {
          ret += `${encodeURIComponent(key)}=${encodeURIComponent(data[key])}&`;
        }
        return ret;
      },
    ];
    return this.instance!(
      (Object as any).assign(config, {
        method,
        url,
      })
    );
  }
}
