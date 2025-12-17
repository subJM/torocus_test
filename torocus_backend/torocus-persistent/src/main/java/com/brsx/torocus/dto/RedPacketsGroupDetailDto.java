package com.brsx.torocus.dto;

import com.brsx.torocus.model.RedPacketsGroupDetail;

import java.io.Serializable;

/**
 * @ClassName: RedPacketsGroupDetail
 * @Author: yl
 * @CreateTime: 2020/8/3 0003 15:59
 * @Description:
 */
public class RedPacketsGroupDetailDto extends RedPacketsGroupDetail implements Serializable {
    private static final long serialVersionUID = -4748491163230249323L;
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
