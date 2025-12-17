package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.cache.CacheResource;
import com.brsx.torocus.common.util.FileUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.SysFileRule;
import com.brsx.torocus.service.IFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

@Service(value = "fileService")
public class FileServiceImpl implements IFileService {

    @Autowired
    private Environment evn;

    /**
     * 根据规则上传图片
     *
     * @param multipartFile
     * @param ruleCode
     * @return
     */
    public Object uploadFile(MultipartFile multipartFile, String ruleCode) {

        List<SysFileRule> allRuleList = CacheResource.getFileRule();

        SysFileRule rule = null;

        for (SysFileRule fileRule : allRuleList) {
            if (ruleCode.equals(fileRule.getRuleCode())) {
                rule = fileRule;
                break;
            }
        }

        if (rule == null) {
            throw new RuntimeException("没有找到文件规则");
        }

        // 构建文件存储目录
        StringBuilder targetSB = new StringBuilder();
        targetSB.append(evn.getProperty("file.dir")).append(File.separator);

        String path = rule.getPath();
        if (path != null && !"".equals(path)) {
            targetSB.append(path).append(File.separator);
        }

        File file = FileUtil.uploadFile(multipartFile, targetSB.toString());

        // 返回图片相对路径
        String relativePath = FileUtil.getRelativePath(file.getPath(), evn.getProperty("file.dir"));

        return MsgUtil.success(relativePath);
    }

    @Override
    public Object uploadFileVoice(MultipartFile multipartFile) {
        // 构建文件存储目录
        StringBuilder targetSB = new StringBuilder();
        targetSB.append(evn.getProperty("file.dir")).append(File.separator);

        File file = FileUtil.uploadFile(multipartFile, targetSB.toString());

        // 返回语音相对路径
        String relativePath = FileUtil.getRelativePath(file.getPath(), evn.getProperty("file.dir"));

        return MsgUtil.success(relativePath);
    }


}
