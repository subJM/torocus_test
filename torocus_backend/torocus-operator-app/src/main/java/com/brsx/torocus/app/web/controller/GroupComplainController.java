package com.brsx.torocus.app.web.controller;

import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.GroupComplain;
import com.brsx.torocus.service.IGroupComplainService;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;


/**
 * 群投诉
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-31 14:03:30
 */
@Api(value = "群投诉", tags = "群投诉")
@Controller
@RequestMapping("app/groupComplain")
public class GroupComplainController extends BaseController {

    @Autowired
    private IGroupComplainService groupComplainService;


    /**
     * 保存
     */
    @ApiOperation(value = "投诉群", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("create")
    public Object create(@ApiParam(name = "content", value = "内容") @RequestParam String content, @ApiParam(name = "imgUrl", value = "图片地址", required = false) @RequestParam(required = false) String imgUrl, @ApiParam(name = "gId", value = "群ID") @RequestParam Long gId) {

        try {

            Date now = new Date();

            GroupComplain groupComplain = new GroupComplain();
            groupComplain.setTitle("群投诉");
            groupComplain.setContent(content);
            groupComplain.setCreateBy(getCurrentUserIdApp());
            groupComplain.setCreateTime(now);
            groupComplain.setGroupId(gId);
            if (StringUtils.isNotBlank(imgUrl)) {
                groupComplain.setImageUrl(imgUrl);
            }
            groupComplain.setIsDelete(0);
            groupComplain.setStatus(0);
            int r = groupComplainService.create(groupComplain);
            if (r > 0) {
                return MsgUtil.success();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }


        return MsgUtil.failure();
    }

}
