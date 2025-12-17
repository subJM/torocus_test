package com.brsx.torocus.app.web.controller;

import com.brsx.torocus.common.constant.FileConstant;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.util.DateUtils;
import com.brsx.torocus.common.util.FileUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.service.IFileService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.jodconverter.core.office.OfficeException;
import org.jodconverter.local.LocalConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.jodconverter.core.office.OfficeManager;
import org.jodconverter.local.office.LocalOfficeManager;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLDecoder;

/**
 * @ClassName: FileController
 * @Author: yl
 * @CreateTime: 2020/7/29 0029 11:30
 * @Description:
 */
@Controller
@Api(tags = "文件上传")
@RequestMapping("pub/file")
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
            return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "上传文件为空");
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
            return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "文件格式暂时不支持");
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        }
    }

    @ApiOperation(value = "文件信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "path", value = "文件路径,即为上传成功后的服务器存储的相对路径", required = true),
            @ApiImplicitParam(name = "download", value = "下载标识: true为下载文件 ,   非true或者不传则为查看文件 ", required = true)
    })
    @RequestMapping(value = "info", method = RequestMethod.GET)
    public void view(HttpServletRequest request, HttpServletResponse response) {
        ServletOutputStream outputStream = null;
        try {
            String result = "错误";
            String path = request.getParameter("path");
            String downLoad = request.getParameter("download");

            outputStream = response.getOutputStream();
            response.reset();

            if (StringUtils.isEmpty(path)) {
                result = "路径参数错误";
                outputStream.write(result.getBytes(encode));
                ;
                return;
            }

            //解码中文名称,遇到中文名称urlencode 编码即可.(目前系统预览都是系统生成的名字，没有中文)
            String realyPath = URLDecoder.decode(path, encode);
            //得到原始文件存储路径
            String sourcePath = evn.getProperty("file.dir") + realyPath;

            File sourceFile = new File(sourcePath);

            if (!sourceFile.exists()) {
                result = "文件不存在";
                outputStream.write(result.getBytes(encode));
                ;
                return;
            }

            String fileName = sourceFile.getName();
            String pixName = FileUtil.getFileSuffix(fileName);

            //如果是下载文件则直接返回文件信息
            if ("true".equals(downLoad)) {

                String downloadRpsHeaderAttr = "Content-Disposition";
                String downloadRpsHeaderAttrValue = "attachment;filename=" + fileName;
                //设置返回内容为文件流
                response.setContentType("application/octet-stream");
                response.setHeader(downloadRpsHeaderAttr, downloadRpsHeaderAttrValue);

                FileInputStream fileInputStream = new FileInputStream(sourceFile);

                byte[] data = new byte[fileInputStream.available()];
                fileInputStream.read(data);
                outputStream.write(data);

                fileInputStream.close();
                return;
            }

            //============================================以下为预览======================================
            //如果是图片预览则直接返回
            if (FileConstant.IMAGE_TYPE_FOR_JPEG.toUpperCase().equals(pixName.toUpperCase())
                    || FileConstant.IMAGE_TYPE_FOR_PNG.toUpperCase().equals(pixName.toUpperCase())
                    || FileConstant.IMAGE_TYPE_FOR_JPG.toUpperCase().equals(pixName.toUpperCase())
                    || FileConstant.IMAGE_TYPE_FOR_GIF.toUpperCase().equals(pixName.toUpperCase())
                    || FileConstant.PDF_TYPE.toUpperCase().equals(pixName.toUpperCase())) {

                //返回文件流
                FileInputStream fileInputStream = new FileInputStream(sourceFile);
                byte[] data = new byte[fileInputStream.available()];
                fileInputStream.read(data);
                outputStream.write(data);

                fileInputStream.close();
            } else {
                //如果是word,  excel , ppt , txt 等文件则 转换成零时pdf预览
                //step 1 构建文件零时目录>>>>>>>>>>>>>> 文件存储总目录-temp - yyyyMMdd - xxx.pdf
                String targetFilePath = evn.getProperty("file.dir")
                        + File.separator
                        + "temp"
                        + File.separator
                        + DateUtils.getCurrentDate2();

                // 文件存储目录是否存在，不存在则创建
                File targetFile = new File(targetFilePath);
                if (!targetFile.exists()) {
                    if (!targetFile.mkdirs()) {
                        throw new RuntimeException("创建文件存储目录失败, path:" + targetFile);
                    }
                }

                String tempFileName = fileName.replace(pixName, "pdf");
                targetFilePath = targetFilePath + File.separator + tempFileName;
                targetFile = new File(targetFilePath);

                //如果临时pdf不存在则 创建临时pdf,输出
                if (!targetFile.exists()) {
                    OfficeManager officeManager = null;
                    try {

                        officeManager = LocalOfficeManager.builder()
                                .portNumbers(2002, 2003)
                                .taskExecutionTimeout(60000l)
                                .officeHome(evn.getProperty("openoffice.home"))
                                .build();

                        officeManager.start();

                        LocalConverter.make(officeManager)
                                .convert(sourceFile)
                                .to(targetFile)
                                .execute();
                    } catch (Exception e) {
                        throw new Exception("openOffice执行错误");
                    } finally {
                        if (officeManager != null) {
                            try {
                                officeManager.stop();
                            } catch (OfficeException ex) {
                                throw new Exception("openOffice关闭错误");
                            }
                        }
                    }

                    //返回文件流
                    FileInputStream fileInputStream = new FileInputStream(targetFile);

                    byte[] data = new byte[fileInputStream.available()];
                    fileInputStream.read(data);
                    outputStream.write(data);

                    fileInputStream.close();

                } else {
                    //如果临时pdf存在则直接返回文件流
                    FileInputStream fileInputStream = new FileInputStream(targetFile);

                    byte[] data = new byte[fileInputStream.available()];
                    fileInputStream.read(data);
                    outputStream.write(data);

                    fileInputStream.close();
                }
            }
        } catch (Exception e) {

            if (outputStream != null) {
                response.reset();
                try {
                    outputStream.write(e.getMessage().getBytes(encode));
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }

        }
    }

    @ApiOperation(value = "上传语音信息api")
    @ApiImplicitParams(@ApiImplicitParam(name="file",value="语音文件",required = true))
    @ResponseBody
    @RequestMapping(value="upload/voice",method = RequestMethod.POST)
    public Object uploadVoice(@RequestParam(value="file", required=true) MultipartFile multipartFile){

        if (multipartFile == null) {
            return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL,"上传文件为空");
        }

        try {

            String fileName = multipartFile.getOriginalFilename();
            String pixName = FileUtil.getFileSuffix(fileName);

            /*
			if (FileConstant.VOICE_TYPE_FOR_MP3.toUpperCase().equals(pixName.toUpperCase())
				|| FileConstant.VOICE_TYPE_FOR_AMR.toUpperCase().equals(pixName.toUpperCase())) {
				//执行上传文件
				return fileService.uploadFileVoice(multipartFile);
			}
			*/
            boolean isOk = true;
            if(isOk) {
                return fileService.uploadFileVoice(multipartFile);
            }

            //后期再扩展
            return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL,"文件格式暂时不支持");
        } catch (Exception e) {
            return MsgUtil.failure();
        }
    }

}
