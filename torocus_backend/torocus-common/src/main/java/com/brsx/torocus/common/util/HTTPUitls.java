package com.brsx.torocus.common.util;

import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;

import javax.net.ssl.SSLContext;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * 描述:简单http工具类(备用)
 *
 * @author colonel_zhou
 * 2019 年 下午4:44:45
 * @name:HTTPUitls
 */
public class HTTPUitls {

    public static void main(String[] args) throws Exception {

        /**
         String key = "jingdiantong1.0";
         String sk = "68d99cf34e44f0bfe9f7a544ef594708";
         String url = "https://test-mcs.czb365.com/services/v3/begin/platformLoginSimpleAppV4";

         Map<String, String> headerMap = new HashMap<>();
         headerMap.put("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");

         //url = url + "?platformType=92658165" + "&app_key=jingdiantong1.0"+"&timestamp=" + System.currentTimeMillis() ;


         Map<String, Object> param = new TreeMap<String,Object>();
         param.put("platformType", 92658165);
         param.put("platformCode", "13678112601");
         param.put("app_key", "jingdiantong1.0");
         String timestamp = System.currentTimeMillis() + "";
         param.put("timestamp", timestamp);

         //param.put("", value);
         //param.put("", value);

         StringBuffer sb = new StringBuffer();
         for (Entry<String, Object> ob : param.entrySet()) {
         sb.append(ob.getKey()).append(ob.getValue().toString());
         }


         //		Set<String> keySet = param.keySet();
         //        String[] keyArray = keySet.toArray(new String[keySet.size()]);
         //        Arrays.sort(keyArray);
         //        StringBuffer sb = new StringBuffer();
         //
         //        for (String k : keyArray) {
         //        	// 参数值为空，则不参与签名
         //            if (param.get(k) != null && !"".equals(param.get(k))){
         //
         //                if (sb.length() == 0) {
         //                	sb.append(k).append(param.get(k).toString());
         //				}
         //
         //            }
         //        }



         System.out.println(sb.toString());

         String str = sk + sb.toString() + sk;
         System.out.println("==" + str);
         String sign = DigestUtils.md5Hex(str);
         param.put("sign", sign);




         SSLContext sslcontext = SSLContexts.custom()
         .loadTrustMaterial(
         new TrustSelfSignedStrategy())
         .build();

         SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(
         sslcontext,
         new String[] { "TLSv1" },
         null,
         SSLConnectionSocketFactory.getDefaultHostnameVerifier());

         CloseableHttpClient httpclient = HttpClients.custom()
         .setSSLSocketFactory(sslsf)
         .build();


         HttpPost post = new HttpPost(url);

         List<NameValuePair> nvps = new ArrayList<>();
         nvps.add(new BasicNameValuePair("platformType", 92658165+""));
         nvps.add(new BasicNameValuePair("platformCode", "13678112601"));
         nvps.add(new BasicNameValuePair("app_key", "jingdiantong1.0"));
         nvps.add(new BasicNameValuePair("timestamp", timestamp));
         nvps.add(new BasicNameValuePair("sign", sign));
         post.setEntity(new UrlEncodedFormEntity(nvps));

         CloseableHttpResponse response = httpclient.execute(post);
         HttpEntity entity = response.getEntity();




         System.out.println(EntityUtils.toString(entity,"utf-8"));

         */

        //==========================分销接口  下单
        String createUrl = "http://b.sanmaoyou.com/api/order.jsp";
        String custId = "3815739";
        String apikey = "FBEEF8054E3952540702178AB02B1B60";

        //createUrl += "?custId=" + custId;
        //createUrl += "&apikey=" + apikey;

        String param = null;


        Document document = DocumentHelper.createDocument();
        Element rootElement = DocumentHelper.createElement("order");
        document.setRootElement(rootElement);

        //游玩日期
        rootElement.addElement("travel_date").addText(DateUtils.getCurrentDate());
        //info_id 产品号
        rootElement.addElement("info_id").addText("27131975");
        //cust_id 分销商帐号
        rootElement.addElement("cust_id").addText(custId);

        //num预定数量
        rootElement.addElement("num").addText("1");
        //link_man 联系人姓名
        rootElement.addElement("link_man").addText("周");
        //link_phone 联系人手机号
        rootElement.addElement("link_phone").addText("13678112601");
        //link_man
        //rootElement.addElement("cust_id").addText(custId);
        //rootElement.addElement("cust_id").addText(custId);
        //rootElement.addElement("cust_id").addText(custId);

        param = document.asXML();
        System.out.println(param);


        //createUrl += "&param=" + param;
        //String result = sendHttpGet(createUrl, null);
        CloseableHttpClient httpclient = HttpClients.createDefault();

        HttpPost post = new HttpPost(createUrl);

        List<NameValuePair> nvps = new ArrayList<>();
        nvps.add(new BasicNameValuePair("custId", custId));
        nvps.add(new BasicNameValuePair("apikey", apikey));
        nvps.add(new BasicNameValuePair("param", param));

        //post.setEntity(new UrlEncodedFormEntity(nvps));

        //CloseableHttpResponse response = httpclient.execute(post);
        //HttpEntity entity = response.getEntity();

        //System.out.println(EntityUtils.toString(entity,"utf-8"));


        //===========================支付
        createUrl = "http://b.sanmaoyou.com/api/pay.jsp";
        post = new HttpPost(createUrl);

        Map<String, String> map = new HashMap<String, String>();
        map.put("custId", custId);
        map.put("apikey", apikey);
        map.put("orderId", "159516672");

        String result = sendHttpPostFormUrlEncoded(createUrl, null, map);

        System.out.println(result);

        Document resultDoc = DocumentHelper.parseText(result);
        Element rsRoot = resultDoc.getRootElement();
        if ("1".equals(rsRoot.element("status").getText())) {
            System.out.println("成功");
        }
    }

    /**
     * 发送 https get请求
     *
     * @param url
     * @param headerMap 消息头map集合,key-vulue形式,不需要则传入null
     * @return
     * @throws Exception
     */
    public static String sendHttpsGet(String url, Map<String, String> headerMap) throws Exception {

        SSLContext sslcontext = SSLContexts.custom()
                .loadTrustMaterial(
                        new TrustSelfSignedStrategy())
                .build();

        SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(
                sslcontext,
                new String[]{"TLSv1"},
                null,
                SSLConnectionSocketFactory.getDefaultHostnameVerifier());

        CloseableHttpClient httpclient = HttpClients.custom()
                .setSSLSocketFactory(sslsf)
                .build();

        HttpGet get = new HttpGet(url);

        if (headerMap != null) {
            for (Map.Entry<String, String> header : headerMap.entrySet()) {
                if (header.getValue() != null && !"".equals(header.getValue())) {
                    get.addHeader(header.getKey(), header.getValue());
                }
            }
        }

        CloseableHttpResponse response = httpclient.execute(get);
        HttpEntity entity = response.getEntity();

        return EntityUtils.toString(entity, "utf-8");
    }

    /**
     * 发送https  post 请求
     *
     * @param url
     * @param data
     * @param headerMap 消息头map集合,key-vulue形式,不需要则传入null
     * @return
     * @throws Exception
     */
    public static String sendHttpsPost(String url, String data, Map<String, String> headerMap) throws Exception {

        SSLContext sslcontext = SSLContexts.custom()
                .loadTrustMaterial(
                        new TrustSelfSignedStrategy())
                .build();

        SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(
                sslcontext,
                new String[]{"TLSv1"},
                null,
                SSLConnectionSocketFactory.getDefaultHostnameVerifier());

        CloseableHttpClient httpclient = HttpClients.custom()
                .setSSLSocketFactory(sslsf)
                .build();

        HttpPost post = new HttpPost(url);

        if (headerMap != null) {
            for (Map.Entry<String, String> header : headerMap.entrySet()) {
                if (header.getValue() != null && !"".equals(header.getValue())) {
                    post.addHeader(header.getKey(), header.getValue());
                }
            }
        }

        HttpEntity reqEntity = new StringEntity(data, "utf-8");
        post.setEntity(reqEntity);

        CloseableHttpResponse response = httpclient.execute(post);
        HttpEntity entity = response.getEntity();

        return EntityUtils.toString(entity, "utf-8");
    }


    /**
     * 发送 带证书的  https get 请求
     *
     * @return
     */
    public static String sendHttpsGetWithCret() {
        return null;
    }

    /**
     * 发送 带证书的 https post 请求
     *
     * @return
     */
    public static String sendHttpsPostWithCret() {
        return null;
    }

    /**
     * 发送http post 请求
     *
     * @param url
     * @param data
     * @param headerMap 消息头map集合,key-vulue形式,不需要则传入null
     * @return result
     * @throws Exception
     */
    public static String sendHttpPost(String url, String data, Map<String, String> headerMap) throws Exception {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        HttpPost post = new HttpPost(url);

        if (headerMap != null) {
            for (Map.Entry<String, String> header : headerMap.entrySet()) {
                if (header.getValue() != null && !"".equals(header.getValue())) {
                    post.addHeader(header.getKey(), header.getValue());
                }
            }
        }

        HttpEntity reqEntity = new StringEntity(data, "utf-8");
        post.setEntity(reqEntity);

        CloseableHttpResponse response = httpclient.execute(post);
        HttpEntity entity = response.getEntity();

        return EntityUtils.toString(entity, "utf-8");
    }

    /**
     * 发送http post 请求  application/x-www-form-urlencoded 格式
     *
     * @param url
     * @param headerMap
     * @param param
     * @return
     * @throws Exception
     */
    public static String sendHttpPostFormUrlEncoded(String url, Map<String, String> headerMap, Map<String, String> param) throws Exception {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        HttpPost post = new HttpPost(url);

        if (headerMap != null) {
            for (Map.Entry<String, String> header : headerMap.entrySet()) {
                if (header.getValue() != null && !"".equals(header.getValue())) {
                    post.addHeader(header.getKey(), header.getValue());
                }
            }
        }

        List<NameValuePair> nvps = new ArrayList<>();

        for (Entry<String, String> ob : param.entrySet()) {
            nvps.add(new BasicNameValuePair(ob.getKey(), ob.getValue()));
        }

        post.setEntity(new UrlEncodedFormEntity(nvps));
        CloseableHttpResponse response = httpclient.execute(post);
        HttpEntity entity = response.getEntity();

        return EntityUtils.toString(entity, "utf-8");
    }


    /**
     * 发送 http get请求 json格式
     *
     * @param url
     * @param headerMap 消息头map集合,key-vulue形式,不需要则传入null
     * @return result
     * @throws Exception
     */
    public static String sendHttpGet(String url, Map<String, String> headerMap) throws Exception {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        HttpGet get = new HttpGet(url);

        if (headerMap != null) {
            for (Map.Entry<String, String> header : headerMap.entrySet()) {
                if (header.getValue() != null && !"".equals(header.getValue())) {
                    get.addHeader(header.getKey(), header.getValue());
                }
            }
        }

        CloseableHttpResponse response = httpclient.execute(get);
        HttpEntity entity = response.getEntity();

        return EntityUtils.toString(entity, "utf-8");
    }

    /**
     * 发送http post 请求
     *
     * @param url
     * @param data
     * @return
     * @throws Exception
     */
    public static String sendHttpPost(String url, String data) throws Exception {
        CloseableHttpClient httpclient = HttpClients.createDefault();
        HttpPost post = new HttpPost(url);
        HttpEntity reqEntity = new StringEntity(data, "utf-8");
        post.setEntity(reqEntity);

        CloseableHttpResponse response = httpclient.execute(post);
        HttpEntity entity = response.getEntity();

        return EntityUtils.toString(entity, "utf-8");
    }

    /**
     * 调用对方接口方法
     *
     * @param path 对方或第三方提供的路径
     * @param data 向对方或第三方发送的数据，大多数情况下给对方发送JSON数据让对方解析
     */
    public static String sendGet(String path, String data) {
        StringBuilder sb = new StringBuilder(200);
        try {
            URL url = new URL(path);
            //打开和url之间的连接
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            PrintWriter out = null;

            /**设置URLConnection的参数和普通的请求属性****start***/

            conn.setRequestProperty("accept", "*/*");
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1; SV1)");

            /**设置URLConnection的参数和普通的请求属性****end***/

            //设置是否向httpUrlConnection输出，设置是否从httpUrlConnection读入，此外发送post请求必须设置这两个
            //最常用的Http请求无非是get和post，get请求可以获取静态页面，也可以把参数放在URL字串后面，传递给servlet，
            //post与get的 不同之处在于post的参数不是放在URL字串里面，而是放在http请求的正文内。
            conn.setDoOutput(true);
            conn.setDoInput(true);

            conn.setRequestMethod("GET");//GET和POST必须全大写
            /**GET方法请求*****start*/
            /**
             * 如果只是发送GET方式请求，使用connet方法建立和远程资源之间的实际连接即可；
             * 如果发送POST方式的请求，需要获取URLConnection实例对应的输出流来发送请求参数。
             * */
            conn.connect();
            //获取URLConnection对象对应的输入流
            InputStream is = conn.getInputStream();
            //构造一个字符流缓存
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String str;
            while ((str = br.readLine()) != null) {
                str = new String(str.getBytes(), "UTF-8");//解决中文乱码问题
                sb = sb.append(str);
            }
            //关闭流
            is.close();
            //断开连接，最好写上，disconnect是在底层tcp socket链接空闲时才切断。如果正在被其他线程使用就不切断。
            //固定多线程的话，如果不disconnect，链接会增多，直到收发不出信息。写上disconnect后正常一些。
            conn.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    /**
     * //TODO 模拟get请求
     *
     * @param strUrl
     * @param Params
     * @return java.lang.String
     * @author yl
     * @date 2021/4/28 0028 18:20
     */
    public static String simulationSendGet(String strUrl, String Params) {
        StringBuilder responseParams = new StringBuilder();
        BufferedReader bufferedReader = null;
        try {
            String strRequestUrl = strUrl + "?" + "currency=" + Params;
            URL url = new URL(strRequestUrl);
            URLConnection urlConnection = url.openConnection();    // 打开与 URL 之间的连接

            // 设置通用的请求属性
            urlConnection.setRequestProperty("accept", "*/*");
            urlConnection.setRequestProperty("connection", "Keep-Alive");
            urlConnection.setRequestProperty("user-agent",
                    "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");

            urlConnection.connect();    // 建立连接

            Map<String, List<String>> map = urlConnection.getHeaderFields();    // 获取所有响应头字段

            // 使用BufferedReader输入流来读取URL的响应
            bufferedReader = new BufferedReader(new InputStreamReader(
                    urlConnection.getInputStream()));
            String strLine;
            while ((strLine = bufferedReader.readLine()) != null) {
                responseParams.append(strLine);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        String json = responseParams.toString();
        JSONObject jsonObject = JSONObject.parseObject(json);
        return jsonObject.getString("last");
    }
}
