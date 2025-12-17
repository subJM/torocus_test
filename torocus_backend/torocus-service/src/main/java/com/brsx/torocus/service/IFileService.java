package com.brsx.torocus.service;

import org.springframework.web.multipart.MultipartFile;

public interface IFileService {


    /**
     * 根据规则上传文件
     *
     * @param multipartFile
     * @param ruleCode
     * @return
     */
    Object uploadFile(MultipartFile multipartFile, String ruleCode);


    Object uploadFileVoice(MultipartFile multipartFile);
}
