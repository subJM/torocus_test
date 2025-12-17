package com.torocus23.im;


import android.text.TextUtils;

import com.torocus23.im.model.GroupBean;
import com.torocus23.im.model.GroupDetailsBean;
import com.torocus23.model.Contact;

import java.util.ArrayList;
import java.util.List;

public class GlobalVariable {
    public static List<Contact> ContactsList= new ArrayList<>();//通讯录
    public static GroupDetailsBean groupDetailsBean ;//群信息
    public static List<GroupBean> groupBean= new ArrayList<>();//群列表

    public static int unReadMsg;
    public static int unReadContactMsg;

    public static boolean backstage = false;//APP是否在后台
    /**
     * 查询好友昵称和头像
     * */
    public static String[] getFriendInfo(String id){
        if(TextUtils.isEmpty(id)){
            return null;
        }
        if(ContactsList != null && !ContactsList.isEmpty()){
            String [] str = new String[2];
            for(Contact a : ContactsList){
                if(id.equals(a.getFid())){
                    str[0] = TextUtils.isEmpty(a.getHeadimgurl()) ? "123" : a.getHeadimgurl();
                    if(TextUtils.isEmpty(a.getNote())){
                        str[1] = a.getNickName();
                    }else{
                        str[1] = a.getNote();
                    }
                    break;
                }
            }
            return str;
        }
        return null;

    }
    /**
     * 查询群成员昵称和头像
     * */
    public static String[] getGroupMembersInfo(String id){
        if(TextUtils.isEmpty(id)){
            return null;
        }
        if(groupDetailsBean != null && groupDetailsBean.getMembers().size() > 0){
            String [] str = new String[2];
            for(GroupDetailsBean.MembersBean members : groupDetailsBean.getMembers()){
                if(id.equals(members.getUid())){
                    str[0] = members.getHeadUrl();
                    if(TextUtils.isEmpty(members.getQname())){
                        str[1] = members.getMemberNickName();
                    }else{
                        str[1] = members.getMemberNickName();
                    }
                    break;
                }
            }
            return str;
        }
        return null;
    }


    /**
     * 聊天记录查询群头像和昵称
     * */
    public static String[] getGroupInfo(String groupId){
        boolean isHave = false;
        if(TextUtils.isEmpty(groupId)){
            return null;
        }
        if(groupBean != null && groupBean.size() > 0){
            String [] str = new String[2];
            for(GroupBean g : groupBean){
                if(groupId.equals(g.getId())){
                    isHave = true;
                    str[0] = g.getImg();
                    str[1] = g.getName();
                    break;
                }
            }
            if(isHave){
                return str;
            }else{
                return null;
            }

        }
        return null;
    }
}
