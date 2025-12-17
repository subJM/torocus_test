const path = require('path');
const isProduction = process.env.NODE_ENV === 'production';
const port = process.env.npm_config_port || 8060; // dev port

/** mock-server开关,该环境变量定义在文件`.env.development`中*/
const enableMockServer = process.env.VUE_APP_MOCK === 'Mock_Server';
const mockServerContext = process.env.VUE_APP_MOCK_SERVER_CONTEXT;
const mockProxy = {
  /**
   * dev-api/login => mock/login
   * 本对象是express的代理插件http-proxy-middlewaredre
   * (https://github.com/chimurai/http-proxy-middleware)
   * 当方法是POST时，数据无法从原始请求传到代理请求，见下帖
   * https://github.com/chimurai/http-proxy-middleware/issues/40
   * 解决办法是在它的onProxyReq事件中，手动把请求的body数据搬运到代理请求中
   *
   * target是指匹配该路径的主机。见https://webpack.js.org/configuration/dev-server/#devserverproxy
   */
  [process.env.VUE_APP_URL]: {
    target: `http://localhost:${port}`,
    changeOrigin: true,
    pathRewrite: {
      [`^${process.env.VUE_APP_URL}`]: mockServerContext,
    },
    /** 在POST方法下，直接把body数据以JSON形式搬运到代理请求对象proxyRequest中去 */
    onProxyReq: (proxyRequest, request, response, options) => {
      if (request.method === 'POST' && request.body) {
        const bodyData = JSON.stringify(request.body);
        proxyRequest.setHeader('Content-Type', 'application/json');
        proxyRequest.setHeader('Content-Length', Buffer.byteLength(bodyData));
        proxyRequest.write(bodyData);
      }
    },
  },
};

const devProxy = {
  '/api': {
    // 目标 API 地址
    // target: "http://192.168.31.202:8001", //李
    target: 'http://13.212.31.141:8001/', //严磊
    // target: "http://8.213.128.126:8001/",
    // target: "http://47.241.93.178:8001", //线上
    // 如果要代理 websockets
    ws: false,
    logLevel: 'debug',
    // 将主机标头的原点更改为目标URL
    changeOrigin: true,
    pathRewrite: {
      '^/api': '',
    },
    secure: false,
  },
};

module.exports = {
  lintOnSave: false, //!isProduction,
  publicPath: './',
  productionSourceMap: false, // 生产环境下的 source map

  //代理
  devServer: {
    // 设置主机地址
    host: '0.0.0.0',
    // 设置默认端口
    port: port,
    https: false,
    proxy: enableMockServer ? mockProxy : devProxy,
    before: enableMockServer
      ? require('./src/api/mock/mock-server.js')
      : undefined,
  },
  css: {
    // 是否使用css分离插件 ExtractTextPlugin
    extract: true,
    // 开启 CSS source maps?
    sourceMap: false,
    // 启用 CSS modules for all css / pre-processor files.
    requireModuleExtension: true,
    // css预设器配置项
    loaderOptions: {
      less: {
        javascriptEnabled: true,
      },
    },
  },
  pluginOptions: {
    'style-resources-loader': {
      preProcessor: 'less',
      patterns: [
        path.resolve(__dirname, 'src/assets/less/global.less'),
        path.resolve(__dirname, 'src/assets/less/ant-vars.less'),
      ],
    },
  },
  configureWebpack: config => {
    const CompressionWebpackPlugin = require('compression-webpack-plugin');
    const productionGzipExtensions = ['js', 'css'];
    const TerserPlugin = require('terser-webpack-plugin');

    return {
      plugins: [
        // ============ gzip压缩 start============
        new CompressionWebpackPlugin({
          filename: '[path].gz[query]',
          algorithm: 'gzip',
          test: new RegExp(`\\.(${productionGzipExtensions.join('|')})$`),
          threshold: 10240,
          minRatio: 0.8,
        }),
        // ============ gzip压缩 end============
      ],
      optimization: {
        minimizer: [
          // ============代码压缩 start============
          new TerserPlugin({
            cache: true,
            parallel: true,
            sourceMap: false, // Must be set to true if using source-maps in production
            extractComments: false, // 删除注释
            terserOptions: {
              // https://github.com/webpack-contrib/terser-webpack-plugin#terseroptions
              output: {
                comments: false, // 删除注释
              },
              compress: {
                // warnings: false, // 若打包错误，则注释这行
                drop_debugger: true,
                drop_console: true,
                pure_funcs: ['console.log'],
              },
            },
          }),
          // ============代码压缩 end============
        ],
        splitChunks: {
          chunks: 'async', //默认`async`只作用于异步模块，为`all`时对所有模块生效,`initial`对同步模块有效
          minChunks: 1, // 模块至少被引用的次数
          minSize: 30000, // 合并前模块文件的体积，约30Kb
          maxSize: 0, // 用于http2和长期缓存
          maxAsyncRequests: 6, // 异步并行加载的最大代码块数量，默认5
          maxInitialRequests: 6, // 页面初始化加载的最大代码块数量，默认3
          automaticNameDelimiter: '~', //自动命名连接符
          cacheGroups: {
            antDesign: {
              test: /[\\/]node_modules[\\/]@ant-design[\\/]/,
              chunks: 'all',
              name: 'vendor-@ant-design',
              priority: 100,
            },
            antDesignVue: {
              test: /[\\/]node_modules[\\/]ant-design-vue[\\/]/,
              chunks: 'all',
              name: 'vendor-ant-design-vue',
              priority: 100,
            },
            // commons:{
            //   test: /[\\/]node_modules[\\/]/,
            //   chunks:"all",
            //   name:"vendor-commons",
            //   priority: -50,
            // },
            // styles: {
            //   name: 'styles',
            //   test: /\.(sa|sc|c|le)ss$/,
            //   chunks: 'all',
            //   enforce: true,
            // },
            runtimeChunk: {
              name: 'runtime',
            },
          },
        },
      },
    };
  },
  chainWebpack: config => {
    if (isProduction) {
      // 移除 prefetch 插件
      config.plugins.delete('prefetch');
      // 移除 preload 插件
      config.plugins.delete('preload');

      // ============添加分析工具 start============
      // config.plugin('webpack-bundle-analyzer')
      //   .use(require('webpack-bundle-analyzer').BundleAnalyzerPlugin)
      //   .end();
      // ============添加分析工具 end============
    }
  },
};
