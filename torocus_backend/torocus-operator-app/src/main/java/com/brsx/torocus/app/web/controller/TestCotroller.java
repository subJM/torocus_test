package com.brsx.torocus.app.web.controller;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.common.util.bitcoin.ZtpayUtil;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.UserWallet;

@Controller
@RequestMapping("t")
public class TestCotroller {
	
	@Resource
	private UserWalletMapper userWalletMapper;

	@ResponseBody
	@RequestMapping(value = "test", method = RequestMethod.GET)
	public Object test(){
		
		Map<String, Object> map=new HashMap<>();
		List<UserWallet> list =  userWalletMapper.selectByMap(map);
		
		for (UserWallet userWallet : list) {
			UserWallet modify = new UserWallet();
			modify.setId(userWallet.getId());
			if (userWallet.getBitTorocusTrc20Addr() == null || "".equals(userWallet.getBitTorocusTrc20Addr())) {
				String result = ZtpayUtil.get_address(BitCoinConstant.BIT_TOROCUS_TRC20);
				System.out.println(result);
                JSONObject resultObj = JSONObject.parseObject(result);
                if (resultObj.getString("code").equals("0")) {
                    JSONObject data = resultObj.getJSONObject("data");
                    String address = data.getString("address");
                    String rsName = data.getString("name");
                    modify.setBitTorocusTrc20Addr(address);
                    
                    modify.setModified(new Date());
                    userWalletMapper.update(modify);
                }
			}
		}
		
		
		return MsgUtil.success();
	}
}
