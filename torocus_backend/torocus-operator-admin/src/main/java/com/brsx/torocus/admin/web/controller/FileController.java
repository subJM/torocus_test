package com.brsx.torocus.admin.web.controller;

import com.brsx.torocus.common.constant.FileConstant;
import com.brsx.torocus.common.util.FileUtil;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.service.IFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

/**
 * @ClassName: FileController
 * @Author: yl
 * @CreateTime: 2020/7/29 0029 11:30
 * @Description:
 */
@Controller
@Api(tags = "文件上传")
@RequestMapping("admin/file")
public class FileController {
    @Autowired
    private IFileService fileService;
    @Autowired
    private Environment evn;

    private static final String encode = "utf-8";

    @ApiOperation(value = "上传文件")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "file", value = "文件", required = true),
            @ApiImplicitParam(name = "ruleCode", value = "规则编码,参考字典表type=12", required = true)
    })
    @ResponseBody
    @RequestMapping(value = "upload", method = RequestMethod.POST)
    public Object upload(@RequestParam(value = "file", required = true) MultipartFile multipartFile,
                         @RequestParam(value = "ruleCode", required = true) String ruleCode) {

        if (multipartFile == null) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10018"));
        }

        try {

            String fileName = multipartFile.getOriginalFilename();
            String pixName = FileUtil.getFileSuffix(fileName);

            if (FileConstant.IMAGE_TYPE_FOR_JPEG.toUpperCase().equals(pixName.toUpperCase())
                    || FileConstant.IMAGE_TYPE_FOR_PNG.toUpperCase().equals(pixName.toUpperCase())
                    || FileConstant.IMAGE_TYPE_FOR_JPG.toUpperCase().equals(pixName.toUpperCase())
                    || FileConstant.IMAGE_TYPE_FOR_GIF.toUpperCase().equals(pixName.toUpperCase())) {
                //执行上传文件
                return fileService.uploadFile(multipartFile, ruleCode);
            }

            //后期再扩展
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10019"));
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        }
    }


}
