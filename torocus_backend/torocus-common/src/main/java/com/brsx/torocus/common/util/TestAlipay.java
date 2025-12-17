package com.brsx.torocus.common.util;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.GoodsDetail;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;

import java.util.ArrayList;
import java.util.List;

public class TestAlipay {
	
	public static String publicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAlGmbZgTkrw7aGiyGKCtVQMK9z0b2UaEJwUFlfw/psPiHCCmmCZD6HW7v3KnzEskJKzNQixVEt22M4ZTp3Hdb7LCTIiWWVKalcg4ZlraX5pIgGM8qtqoVg+sRavzsQudu4QHoidPlqSbSa1WhZbMa/U+MZTdScRv5Y5pp27N08VwrViB4s74frPrUAYa3Uvq4ko9DRCusnOTSRKGxS9eM8cYUYjGw+AGhjRZO1P8rqaK4rru3mi5bkQz28Jeo2UFw3qFJsZnO89pIcoWkDrHkgvodlZKAEH6SETTHIJ5RYV58FggZNS+5CBA6BaxMBqdF72FAHPe6b6l3Vr2JFRTw+wIDAQAB";
	public static String privateKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCUaZtmBOSvDtoaLIYoK1VAwr3PRvZRoQnBQWV/D+mw+IcIKaYJkPodbu/cqfMSyQkrM1CLFUS3bYzhlOncd1vssJMiJZZUpqVyDhmWtpfmkiAYzyq2qhWD6xFq/OxC527hAeiJ0+WpJtJrVaFlsxr9T4xlN1JxG/ljmmnbs3TxXCtWIHizvh+s+tQBhrdS+riSj0NEK6yc5NJEobFL14zxxhRiMbD4AaGNFk7U/yuporiuu7eaLluRDPbwl6jZQXDeoUmxmc7z2khyhaQOseSC+h2VkoAQfpIRNMcgnlFhXnwWCBk1L7kIEDoFrEwGp0XvYUAc97pvqXdWvYkVFPD7AgMBAAECggEAANVW+gus/Q6oSt1VI4SaxfJR/of3eh3dYCht2XjNZyD+IR2awRL/VIr67dJGeySF2KhBG4bTC/ShheLALWy+J2YWbWqonXESHMHXgvEjiTfo1jrTkpMB6+u1/VPOP9Hs3XaVR7DY6Uo+hDvG3DtVO3bm4uqcm+X8UILddU5cqb5IjE9MTjq4aEvhoYngdS1sDKLJzUZ9ELpAuoxJH3z58g7LYAnnQy3Yn18HKYg7LULAcbO9R8xrwkbd7YDDBRb66pX/Nkvft0048pFQ3DY3VpKwEHiwq88Xg71A6B3O93pf9BpHvvWbJcSjsdonlDqQdABn4hVO1VverjdjYAKuAQKBgQDZSRf2yu1kIkKJfY6FJv7/Ntc/4TC4d7IoYZCcpZbX9UYYHEhiyekGXJ0jiN521ZIJh2I7L2l8HWm2yYwKG4noCjTOEZTVfQMdm+j9P77cUeAWuRd0I06XnhyCSNDOmpK/DsnA6GNCm+s6pMXAldjywJrwImEtSYi54Ky4lNxoCwKBgQCu2w2lBVGuUBWPF8pJFzKF1vZRQWMQhEfpVHKzaluJIvETWIANbVMt0huUpZfdh5fYk75eITzVOiisar1X40g508nXP0OTFMvdEkE5OVS8gyurnr0Iy/YDnEywaWRo1o7qm/NR31YgmNCAbYbwvTpfT5GF5kgAKdAEW5VFyewA0QKBgGCn3CojUQCHIPQKTzi6BRrAaXX4FXUpga3m4K5eFsDQUbLt+eFAEhGLZzdkbhmMnZ7xg2fyikj0yI7QDyR75Ze72ouEVKG3L4ifT0BAeAWHwlg5U86M2iwl4GawP3p4Vij5ShQvC+CYfUYj//fQcKZjuUhy8qlzmYeeAxdE2NrLAoGARvkA489x5Qf6iDdG0z4IMs0a88ZPmH+o1KuDVxG/j71QDuMoLssGLR4QNdi0+KU13CGz7m8dSwstQTaeHhNR2K7/SVATdJrHWLc1JC4CF/ZB/ooS/oQTGkoR0rUknW0hW1brf3rgcaC1WLucPxD/pXodfjUHWpGeLnah807PbVECgYEAhy2sT6vm+GDkbSRe7eR+dwQOQ6zybUEX3SVuWYUrYdvdd+ewtuvxxjanwPRyt7mn82ia768k46XxFXoO71Fz+Hreh0lA6yLDEuIbI9MUYVlgE15nodZu30nYqwVA/fKkqUbJSlWziFSCYGwLM4w3xF0y1KyvLKoQGZhmpPm/vtQ=";
	public static AlipayClient alipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do",
			"2021001164641730",
			privateKey,
			"json",
			"UTF-8",
			publicKey,
			"RSA2");

	public static void main(String[] args) {
		
    	
    	
    	//实例化具体API对应的request类,类名称和接口名称对应,当前调用接口名称：alipay.trade.app.pay
    	AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
    	//SDK已经封装掉了公共参数，这里只需要传入业务参数。以下方法为sdk的model入参方式(model和biz_content同时存在的情况下取biz_content)。
    	AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
    	
    	//model.setBody("我是测试数据");
    	model.setSubject("会员卡购买");
    	model.setOutTradeNo(new String(System.currentTimeMillis() + ""));
    	model.setTimeoutExpress("30m");
    	model.setTotalAmount("0.01");
    	model.setProductCode("QUICK_MSECURITY_PAY");
    	
    	List<GoodsDetail> goodsDetailList = new ArrayList<GoodsDetail>();
    	
    	GoodsDetail goodsDetail = new GoodsDetail();
    	goodsDetail.setGoodsId("1");
    	goodsDetail.setGoodsName("会员卡");
    	goodsDetail.setQuantity(1l);
    	goodsDetail.setPrice("0.01");
    	
    	goodsDetailList.add(goodsDetail);
    	
    	model.setGoodsDetail(goodsDetailList);
    	
    	//SignParams  signParams = new SignParams();
    	//model.setAgreementSignParams(signParams);
    	
    	
    	
    	//model.seta
    	
    	
    	
    	request.setBizModel(model);
    	request.setNotifyUrl("http://www.b.com");
    	
    	AlipayTradeAppPayResponse response = null;
		try {
			response = alipayClient.sdkExecute(request);
		} catch (AlipayApiException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
    	if(response.isSuccess()){
	    	System.out.println("调用成功");
	    	System.out.println(response.getBody());
    	} else {
    	    System.out.println("调用失败");
    	}
    	
    	
    	//AlipaySignature.
	}
}
