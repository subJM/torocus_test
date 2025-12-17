package com.brsx.torocus.admin.web.controller;


import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.ComputeInfo;
import com.brsx.torocus.service.IUserWalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("admin/test")
public class TestController {


    @Autowired
    private IUserWalletService userWalletService;


    @RequestMapping("compute")
    public Object compute(){
        try{
            long l1 = System.currentTimeMillis();
            List<ComputeInfo> computeInfoList = userWalletService.compute();
            System.out.println("花费了"+(System.currentTimeMillis()-l1)/1000+"秒");
            return MsgUtil.success(computeInfoList);
        }catch (Exception e){
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }
}
