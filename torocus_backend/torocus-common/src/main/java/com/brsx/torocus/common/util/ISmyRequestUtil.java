package com.brsx.torocus.common.util;

import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ISmyRequestUtil {

    //创建订单
    private static final String CREATE_URL = "http://b.sanmaoyou.com/api/order.jsp";
    //支付地址
    private static final String PAY_URL = "http://b.sanmaoyou.com/api/pay.jsp";
    //商户id
    private static final String CUST_ID = "3815739";
    //key
    private static final String API_KEY = "FBEEF8054E3952540702178AB02B1B60";


    /**
     *
     * 进行AI导览发货请求
     */
    public static boolean doAIDeliveryRequest(String code, String num, String linkMan, String phone) throws Exception {
        return doPayRequest(doCreateOrder(code, num, linkMan, phone));
    }

    /**
     * 下单
     * @param code AI激活码
     * @param num 数量
     * @param linkMan 联系人
     * @param phone 联系电话
     * @return
     * @throws IOException
     * @throws DocumentException
     */
    public static String doCreateOrder(String code, String num, String linkMan, String phone) throws IOException, DocumentException {

        String param = null;

        Document document = DocumentHelper.createDocument();
        Element rootElement = DocumentHelper.createElement("order");
        document.setRootElement(rootElement);

        //游玩日期
        rootElement.addElement("travel_date").addText(DateUtils.getCurrentDate());
        //info_id 产品号
        rootElement.addElement("info_id").addText(code);
        //cust_id 分销商帐号
        rootElement.addElement("cust_id").addText(CUST_ID);

        //num预定数量
        rootElement.addElement("num").addText(num);
        //link_man 联系人姓名
        rootElement.addElement("link_man").addText(linkMan);
        //link_phone 联系人手机号
        rootElement.addElement("link_phone").addText(phone);

        param = document.asXML();

        CloseableHttpClient httpclient = HttpClients.createDefault();

        HttpPost post = new HttpPost(CREATE_URL);

        List<NameValuePair> nvps = new ArrayList<>();
        nvps.add(new BasicNameValuePair("custId", CUST_ID));
        nvps.add(new BasicNameValuePair("apikey", API_KEY));
        nvps.add(new BasicNameValuePair("param", param));

        post.setEntity(new UrlEncodedFormEntity(nvps));

        CloseableHttpResponse response = httpclient.execute(post);
        HttpEntity entity = response.getEntity();
        String result = EntityUtils.toString(entity,"utf-8");
        document = DocumentHelper.parseText(result);
        Element root = document.getRootElement();
        String orderId = root.elementText("order_id");
        if(null == orderId){
            throw new RuntimeException("调用AI导览下单接口异常，未获取到订单ID，结果\n"+result);
        }
        return orderId;
    }

    /**
     * 进行支付
     * @param orderId
     */
    public static boolean doPayRequest(String orderId) throws Exception {

        Map<String, String> map = new HashMap<String, String>();
        map.put("custId", CUST_ID);
        map.put("apikey", API_KEY);
        map.put("orderId", orderId);

        String result = HTTPUitls.sendHttpPostFormUrlEncoded(PAY_URL, null, map);

        Document resultDoc = DocumentHelper.parseText(result);
        Element rsRoot = resultDoc.getRootElement();
        if ("1".equals(rsRoot.element("status").getText())) {
            return true;
        }else {
            throw new RuntimeException("调用AI导览支付接口异常，未获取到订单ID，结果\n"+result);
        }
    }

    public static void main(String[] args) {
        try {
            ISmyRequestUtil.doPayRequest("159516672");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
