package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.GroupUtil;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.GroupAttribute.GroupAttributeDto;
import com.brsx.torocus.dto.GroupDto;
import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.model.Group;
import com.brsx.torocus.model.GroupMembers;
import com.brsx.torocus.model.User;
import com.brsx.torocus.service.IGroupMembersService;
import com.brsx.torocus.service.IGroupService;
import com.brsx.torocus.service.IUserApplyLogService;
import com.brsx.torocus.service.IUserService;
import com.brsx.torocus.vo.GroupVO;
import com.github.pagehelper.util.StringUtil;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;


/**
 * 群表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(value = "群表", tags = "群表")
@Controller
@RequestMapping("app/group")
public class GroupController extends BaseController {

    @Autowired
    private IGroupService groupService;

    @Autowired
    private IGroupMembersService groupMembersService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IUserApplyLogService userApplyLogService;


    /**
     * 详情
     */
    @ApiOperation(value = "详情", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = Group.class)
    })
    @ResponseBody
    @GetMapping("view")
    public Object view(@ApiParam(name = "id", value = "主键ID", required = true) @RequestParam Long id) {

        try {

            GroupDto groupDto = GroupUtil.getGroupInfoCache(id);

            if (null == groupDto) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }
            int count = 0;
            if(null != groupDto){
                Long owner = groupDto.getOwner();
                List<GroupMembersDto> groupMembers = groupDto.getMembers();
                if(!CollectionUtils.isEmpty(groupMembers)){
                    for(GroupMembersDto member : groupMembers){
                        if(null != member.getManagerFlag() && member.getManagerFlag().intValue() == 1 && member.getUid().longValue() != owner.longValue()){
                            count++;
                        }
                    }
                }
                groupDto.setManagerCount(count);
            }

            //查询群申请数量
            int applyCount = 0;
            Map<String,Object> map = new HashMap<>();
            map.put("groupId", id);
            map.put("status", 0);
            map.put("type", 1);
            List applys = userApplyLogService.getByMap(map);
            if(!CollectionUtils.isEmpty(applys)){
                applyCount = applys.size();
            }

            groupDto.setApplyCount(applyCount);

            return MsgUtil.success(groupDto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


    /**
     * 保存或者修改
     */
    @ApiOperation(value = "保存或者修改 并非创建群接口", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("store")
    public Object store(@RequestBody Group group) {

        try {

            Date now = new Date();

            if (null == group.getId()) {
                group.setAttributes(GroupUtil.generalAttributes());
                group.setCreated(now);
                groupService.create(group);
            } else {
                groupService.update(group);
            }

            GroupUtil.synchGroupInfoCache(group.getId());

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }


        return MsgUtil.failure();
    }


    /**
     * 删除 多个用逗号分隔
     */
    @ApiOperation(value = "删除 多个用逗号分隔", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("remove")
    public Object remove(@ApiParam(name = "id", value = "主键ID 多个用逗号分隔", required = true) @RequestParam String id) {

        try {
            if (StringUtil.isEmpty(id)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("select_more_than_one"));
            }
            String[] ids = id.split(",");
            for (String sid : ids) {
                groupService.delete(Long.valueOf(sid));
                //TODO 其他业务数据自行补充
            }

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }

    //修改群属性
    @ApiOperation(value = "修改群属性", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = GroupDto.class)
    })
    @ResponseBody
    @RequestMapping(value = "set/attr", method = RequestMethod.POST)
    public Object editGroupAttribute(HttpServletRequest request, @RequestBody GroupAttributeDto groupAttribute) {
        try {
            Long groupId = groupAttribute.getGroupId();

            if (null == groupId) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            Group group = groupService.getById(groupId);
            if (null == group) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            String attr = group.getAttributes();
            JSONObject attributes = new JSONObject();
            if (StringUtils.isNotBlank(attr)) {
                attributes = JSONObject.parseObject(attr, JSONObject.class);
            }

            if (null != groupAttribute.getMemberProtect()) {
                //群成员保护 默认关闭
                attributes.put("memberProtect", groupAttribute.getMemberProtect());
            }

            if (null != groupAttribute.getAllowSpeak()) {
                //是否允许聊天 默认开启
                attributes.put("allowSpeak", groupAttribute.getAllowSpeak());
            }

            if (null != groupAttribute.getJionAuth()) {
                //群认证 默认开启
                attributes.put("jionAuth", groupAttribute.getJionAuth());
            }

            if (null != groupAttribute.getUsePwd()) {
                //是否使用密码 默认关闭
                attributes.put("usePwd", groupAttribute.getUsePwd());
            }

            if (null != groupAttribute.getThunderPacketsAmountLimit()) {
                //群红包金额上下限额度
                attributes.put("thunderPacketsAmountLimit", groupAttribute.getThunderPacketsAmountLimit());
            }

            if (null != groupAttribute.getAllowRedPacketsRob()) {
                //是否允许抢雷红包 默认开启
                attributes.put("allowThunderRob", groupAttribute.getAllowRedPacketsRob());
            }

            if (null != groupAttribute.getAllowRedPacketsRob()) {
                //是否允许发雷红包 默认开启
                attributes.put("allowThunder", groupAttribute.getAllowThunder());
            }

            if (!CollectionUtils.isEmpty(groupAttribute.getOddsList())) {
                attributes.put("oddsList", groupAttribute.getOddsList());
            }


            String attrString = attributes.toJSONString();
            Group groupParams = new Group();
            groupParams.setId(groupId);
            groupParams.setAttributes(attrString);
            int r = groupService.update(groupParams);
            if (r > 0) {
                GroupUtil.synchGroupInfoCache(groupId);
                return MsgUtil.success(GroupUtil.getGroupInfoCache(groupId));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure(ResponseCode.ERROR);
    }


    /**
     * 修改群名称
     */
    @ApiOperation(value = "修改群名称", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("update/name")
    public Object updateGroupName(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId, @ApiParam(name = "groupName", value = "群名称", required = true) @RequestParam String groupName) {

        try {

            if (StringUtils.isBlank(groupName) || groupName.length() > 60) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            Group oldGroup = groupService.getById(gId);
            if (null == oldGroup) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            Long loginUserId = getCurrentUserIdApp();
            if (null == loginUserId) {
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }

            boolean isOwner = false;
            if (null != oldGroup.getOwner() && loginUserId.longValue() == oldGroup.getOwner()) {
                isOwner = true;
            }

            GroupMembersDto dto = groupMembersService.getManagerMembersByGroupId(gId, loginUserId, 1);

            boolean isManager = false;
            if (null != dto) {
                isManager = true;
            }

            if (isOwner || isManager) {
                Date now = new Date();
                Group group = new Group();
                group.setId(gId);
                group.setName(groupName);
                group.setModifyed(now);
                int r = groupService.update(group);
                if (r > 0) {
                    GroupUtil.synchGroupInfoCache(gId);
                    return MsgUtil.success();
                }
            } else {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "抱歉，您没有操作权限");
            }


        } catch (Exception e) {
            e.printStackTrace();
        }


        return MsgUtil.failure();
    }


    /**
     * 修改群名称
     */
    @ApiOperation(value = "修改群备注", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("update/member/name")
    public Object updateMemberName(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId, @ApiParam(name = "memberName", value = "我在群里的昵称", required = true) @RequestParam String memberName) {

        try {

            if (StringUtils.isBlank(memberName) || memberName.length() > 60) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            Group oldGroup = groupService.getById(gId);
            if (null == oldGroup) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            Long loginUserId = getCurrentUserIdApp();
            if (null == loginUserId) {
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }

            GroupMembersDto dto = groupMembersService.getManagerMembersByGroupId(gId, loginUserId, null);
            if (null == dto) {
                return MsgUtil.failure(ResponseCode.NO_GROUP_MEMBER);
            }

            GroupMembers groupMembers = new GroupMembersDto();
            groupMembers.setId(dto.getId());
            groupMembers.setQName(memberName);
            int r = groupMembersService.update(groupMembers);
            if (r > 0) {
                GroupUtil.synchGroupInfoCache(gId);
                return MsgUtil.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return MsgUtil.failure();
    }


    /**
     * 踢人
     *
     * @param gId
     * @param uids
     * @return
     */
    @ApiOperation(value = "踢人", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "remove/member", method = RequestMethod.POST)
    public Object groupRemoveMember(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId, @ApiParam(name = "uids", value = "成员ID 是成员数据中的uid 多个用逗号分隔", required = true) @RequestParam Long[] uids) {
        if (gId != null) {
            try {

                Long loginUserId = getCurrentUserIdApp();
                if (null == loginUserId) {
                    return MsgUtil.failure(ResponseCode.TIMEOUT);
                }

                if (null == uids) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
                }

                boolean isGroupManager = GroupUtil.isGroupMember(gId, getCurrentUserIdApp(), true);
                boolean isGroupOwner = GroupUtil.isGroupOnwer(gId, getCurrentUserIdApp());

                //获取群主
                GroupDto groupDto = GroupUtil.getGroupInfoCache(gId);
                Long onwer = groupDto.getOwner();
                if (isGroupManager || isGroupOwner) {
                    for (Long uid : uids) {

                        if (loginUserId.longValue() == uid.longValue()) {
                            return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "抱歉，不能移除自己");
                        }

                        //群管理员不能删除群主
                        if (!isGroupOwner) {
                            if (null != onwer && onwer.longValue() == uid.longValue()) {
                                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "您不能移除群主");
                            }
                        }
                    }
                } else {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "抱歉，您没有操作权限");
                }


                for (Long uid : uids) {
                    groupMembersService.removeMember(gId, uid);
                }

                GroupUtil.synchGroupInfoCache(gId);
                return MsgUtil.success();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return MsgUtil.failure();
    }


    /**
     * 退群
     *
     * @param gId
     * @param
     * @return
     */
    @ApiOperation(value = "退群", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "exit", method = RequestMethod.POST)
    public Object groupExit(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId) {
        if (gId != null) {
            try {

                Long loginUserId = getCurrentUserIdApp();
                if (null == loginUserId) {
                    return MsgUtil.failure(ResponseCode.TIMEOUT);
                }

                boolean isGroupManager = GroupUtil.isGroupMember(gId, getCurrentUserIdApp(), true);
                int r = 0;
                if (isGroupManager) {
                    //群主退群就是解散群
                    r = groupService.delete(gId);
                } else {
                    r = groupMembersService.removeMember(gId, loginUserId);
                }

                if (r > 0) {
                    GroupUtil.removeGroupInfoCache(gId);
                    return MsgUtil.success();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return MsgUtil.failure();
    }


    /**
     * 添加群成员
     *
     * @param gId
     * @return
     */
    @ApiOperation(value = "添加群成员", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "add/member", method = RequestMethod.POST)
    public Object addGroupMember(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId, @ApiParam(name = "uids", value = "成员ID 多个用逗号分隔", required = true) @RequestParam Long[] uids) {

        try {

            Date now = new Date();
            Long loginUserId = getCurrentUserIdApp();
            if (null == loginUserId) {
                return MsgUtil.failure(ResponseCode.TIMEOUT, "登录超时");
            }

            if (null == uids || uids.length == 0) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            List<GroupMembers> groupMembers = new ArrayList<>();
            for (Long uid : uids) {
                if (loginUserId.longValue() == uid.longValue()) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
                }

                boolean isGroupMember = GroupUtil.isGroupMember(gId, uid, false);
                if (isGroupMember) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
                }
                GroupMembers groupMember = new GroupMembers();
                User user = userService.getById(uid.toString());
                if (null == user) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
                }

                groupMember.setCreated(now);
                groupMember.setModifyed(now);
                groupMember.setGroupId(gId);
                groupMember.setUid(uid);
                groupMember.setMute(0);
                groupMember.setManagerFlag(0);
                groupMember.setQName(user.getNickName());
                groupMembers.add(groupMember);
            }

            int r = groupMembersService.createBatch(groupMembers);

            if (r > 0) {
                GroupUtil.synchGroupInfoCache(gId);
                return MsgUtil.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 红包赔率详情
     *
     * @param gId
     * @return
     */
    @ApiOperation(value = "红包赔率详情", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "odds/detail", method = RequestMethod.POST)
    public Object oddsDetail(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId) {

        try {

            GroupDto groupDto = GroupUtil.getGroupInfoCache(gId);
            if (null == groupDto) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "未找到群属性");
            }

            String attr = groupDto.getAttributes();
            if (null == attr) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "未找到群属性");
            }

            GroupAttributeDto attribute = JSONObject.parseObject(attr, GroupAttributeDto.class);

            List list = attribute.getOddsList();
            if (CollectionUtils.isEmpty(list)) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "未找到群属性");
            } else {
                return MsgUtil.success(list.get(0));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 设置群公告
     *
     * @param gId
     * @return
     */
    @ApiOperation(value = "设置群公告", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "set/notice", method = RequestMethod.POST)
    public Object oddsDetail(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId, @ApiParam(name = "notice", value = "群ID", required = true) @RequestParam String notice) {

        try {

            Long loginUserId = getCurrentUserIdApp();
            if(null == loginUserId){
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }
            boolean isManager = GroupUtil.isGroupMember(gId, loginUserId, true);
            boolean isOwner = GroupUtil.isGroupOnwer(gId, loginUserId);

            if(isManager || isOwner){
                Group group = new Group();
                group.setId(gId);
                group.setNotice(notice);
                int r = groupService.update(group);
                if (r > 0) {
                    return MsgUtil.success();
                }
            }else {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "抱歉，您没有操作权限");
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 设置/取消群管理员
     *
     * @param gId
     * @return
     */
    @ApiOperation(value = "设置/取消群管理员", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "set/manager", method = RequestMethod.POST)
    public Object setManager(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId, @ApiParam(name = "uids", value = "成员ID", required = true) @RequestParam Long[] uids, @ApiParam(name = "managerFlag", value = "0取消 1设置", required = true) @RequestParam Integer managerFlag) {

        try {

            if (null == uids) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
            }

            Boolean isOnwer = GroupUtil.isGroupOnwer(gId, getCurrentUserIdApp());
            if (!isOnwer) {
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "抱歉，权限不足");
            }

            int r = 0;
            List<GroupMembers> groupMembers = new ArrayList<>();
            for (Long uid : uids) {

                if (uid.longValue() == getCurrentUserIdApp().longValue()) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "抱歉，您已经是群管理员");
                }

                GroupMembersDto groupMember = groupMembersService.getManagerMembersByGroupId(gId, uid, null);

                if (null == groupMember) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "抱歉，只能设置群成员");
                }

                GroupMembers params = new GroupMembers();
                params.setId(groupMember.getId());
                params.setManagerFlag(managerFlag);
                groupMembers.add(params);
            }

            for (GroupMembers member : groupMembers) {
                r = groupMembersService.update(member);
                if (r == 0) {
                    return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "设置失败");
                }
            }

            GroupUtil.synchGroupInfoCache(gId);

            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 群转让
     * @param uid
     * @return
     */
    @ApiOperation(value = "群转让", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "transfer",method = RequestMethod.POST)
    public Object convertGroupMaster(@RequestParam Long gId, @RequestParam Long uid) {

        try {

            Long loginUserId = getCurrentUserIdApp();

            if(null == loginUserId){
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }

            if(!GroupUtil.isGroupOnwer(gId, loginUserId)){
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "抱歉，您没有权限");
            }

            Group group = groupService.getById(gId);
            if(null == group){
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "未找到群信息，请刷新后重试");
            }

            boolean isMember = GroupUtil.isGroupMember(gId,uid,false);
            if(!isMember){
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "该用户不是群成员");
            }
            int r = groupService.transfer(gId, uid);
            if (r > 0){
                GroupUtil.synchGroupInfoCache(gId);
                return MsgUtil.success();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure(ResponseCode.ERROR);
    }

    /**
     * 设置群声音
     * @return
     */
    @ApiOperation(value = "设置群声音", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "set/mute",method = RequestMethod.POST)
    public Object setMute(@ApiParam(name = "gId", value = "群ID", required = true) @RequestParam Long gId, @ApiParam(name = "mute", value = "消息静音:0否 1 是", required = true)@RequestParam Integer mute) {

        try {

            Long loginUserId = getCurrentUserIdApp();

            if(null == loginUserId){
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }

            GroupMembersDto groupMembersDto = groupMembersService.getManagerMembersByGroupId(gId, loginUserId , null);
            if(null == groupMembersDto){
                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "未找到您的数据");
            }

            GroupMembers groupMembers = new GroupMembers();
            groupMembers.setId(groupMembersDto.getId());
            groupMembers.setMute(mute);
            int r = groupMembersService.update(groupMembers);
            if(r > 0){
                return MsgUtil.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure(ResponseCode.ERROR);
    }


    /**
     * 发起群聊
     */
    @ApiOperation(value="发起群聊", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200,message = "请求成功",response = ResultMsg.class)
    })
    @ResponseBody
    @PostMapping("create")
    public Object createGroup(@RequestBody GroupVO groupVO) {
        Long userId = this.getCurrentUserIdApp();
        List<Long> memberIds = groupVO.getMemberIds();
        if(memberIds != null && memberIds.size() < 2) {
            return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "人数太少不满足创建群聊条件");
        }else if(memberIds != null && memberIds.size() >= 2){
            int isGroupOk = -1;
            memberIds.add(userId);
            Group group = new Group();
            try {
                String attributes = GroupUtil.generalAttributes();
                group.setCreator(userId);
                group.setCreated(new Date());
                group.setOwner(userId);
                group.setName(groupVO.getGroupName());
                group.setStatus(1);
                group.setAttributes(attributes);
                group.setIsDel(0);
                isGroupOk = groupService.saveGroup(group, memberIds);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if(isGroupOk > 0) {
                Long gid = group.getId();
                GroupUtil.synchGroupInfoCache(gid);
                return MsgUtil.success(gid);
            }else {
                return MsgUtil.failure();
            }
        }
        return MsgUtil.failure();
    }


}
