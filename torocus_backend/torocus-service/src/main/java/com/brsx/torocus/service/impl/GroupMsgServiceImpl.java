package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.constant.GroupConstants;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.common.util.GroupUtil;
import com.brsx.torocus.common.util.RedPacketsUtil;
import com.brsx.torocus.dto.ChatGroupLogDto;
import com.brsx.torocus.dto.GroupDto;
import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.mapper.*;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.IGroupMsgService;
import com.brsx.torocus.vo.GroupChatUnPushMsgVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.WebSocketSession;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service("groupMsgService")
public class GroupMsgServiceImpl implements IGroupMsgService {

    @Resource
    private GroupMsgMapper groupMsgMapper;

    @Resource
    private GroupUnpushMsgMapper groupUnpushMsgMapper;

    @Resource
    private RedPacketsGroupMapper redPacketsGroupMapper;

    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private UserWalletLogMapper userWalletLogMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;



    /**
    * 根据ID获取单个数据
    */
    public GroupMsg getById(String id){
        return groupMsgMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return groupMsgMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<GroupMsg> getByMap(Map<String,Object> map){
        return groupMsgMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(GroupMsg groupMsg){
        return groupMsgMapper.create(groupMsg);
    }

    /**
    * 更新
    * @return
    */
    public int update(GroupMsg groupMsg){
        return groupMsgMapper.update(groupMsg);
    }

    @Override
    public Long saveGroupMsgLog(GroupMsg groupMsg) {
        groupMsgMapper.create(groupMsg);
        GroupDto groupDto = GroupUtil.getGroupInfoCache(groupMsg.getGroupId());
        List<GroupMembersDto> members = groupDto.getMembers();
        List<GroupUnpushMsg> unpushMsgList = new ArrayList<>();
        if(members != null && members.size() > 0) {
            for (GroupMembersDto groupMembersDto : members) {
                Long rUid = groupMembersDto.getUid();
                if (groupMsg.getUid() != null && rUid.longValue() != groupMsg.getUid().longValue()) {
                    GroupUnpushMsg groupUnpushMsg = new GroupUnpushMsg();
                    groupUnpushMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_FAIL);
                    groupUnpushMsg.setMsgId(groupMsg.getId());
                    groupUnpushMsg.setContent(groupMsg.getContent());
                    groupUnpushMsg.setRuid(rUid);
                    groupUnpushMsg.setUid(groupMsg.getUid());
                    groupUnpushMsg.setType(groupMsg.getType());
                    groupUnpushMsg.setGroupId(groupMsg.getGroupId());
                    groupUnpushMsg.setCreated(new Date());
                    unpushMsgList.add(groupUnpushMsg);
                }
            }
            if(unpushMsgList.size() > 0) {
                groupUnpushMsgMapper.insertBatch(unpushMsgList);
            }
        }
        return groupMsg.getId();
    }

    @Override
    @Transactional
    public Map<String, Object> saveMessageAndRedPackets(GroupMsg groupMsg, Map<String, Object> pMap, List<GroupMembersDto> members) {
        Map<String, Object> tMap = new HashMap<String,Object>();
        boolean toBreak = false;
        do {
            UserWallet userWallet = userWalletMapper.selectUserWalletByUid(groupMsg.getUid());
            BigDecimal senderBalance = userWallet.getBitTorocusTrc20();
            BigDecimal senderFrozenAmount = userWallet.getFrozenAmount();
            BigDecimal redPacketsAmount = new BigDecimal((String) pMap.get("redPacketsAmount"));
            BigDecimal redPacketsNum = new BigDecimal((String) pMap.get("redPacketsNum"));
            String redPacketsType = (String) pMap.get("redPacketsType");
            /*
            if(CommonConstants.RED_PACKET_ORDINARY.equals(redPacketsType)){
                redPacketsAmount = redPacketsNum.multiply(redPacketsAmount).setScale(2,BigDecimal.ROUND_DOWN);
            }
            */
            if(senderBalance.compareTo(redPacketsAmount) >= 0) {
                UserWallet modify = new UserWallet();
                modify.setId(userWallet.getId());
                modify.setModified(new Date());
                modify.setVersion(userWallet.getVersion());
                modify.setBitTorocusTrc20(senderBalance.subtract(redPacketsAmount));
                modify.setFrozenAmount(senderFrozenAmount.add(redPacketsAmount));
                int ok = userWalletMapper.updateBalanceByObj(modify);
                if(ok > 0){
                    toBreak = true;
                    this.create(groupMsg);
                    Calendar c = Calendar.getInstance();
                    c.add(Calendar.MINUTE, 30);
                    Date expireTime = c.getTime();
                    RedPacketsGroup redPacketsGroup = new RedPacketsGroup();
                    redPacketsGroup.setAmount(redPacketsAmount);
                    redPacketsGroup.setChatGroupLogId(groupMsg.getId());
                    redPacketsGroup.setExpireTime(expireTime);
                    redPacketsGroup.setMessage(groupMsg.getContent());
                    redPacketsGroup.setNum(Integer.valueOf(redPacketsNum.toString()));
                    if(CommonConstants.RED_PACKET_LUCK.equals(redPacketsType)){
                        redPacketsGroup.setType(CommonConstants.RED_PACKET_LUCK);
                    }else if(CommonConstants.RED_PACKET_THUNDER.equals(redPacketsType)){
                        redPacketsGroup.setType(CommonConstants.RED_PACKET_THUNDER);
                        String thunderValues = (String) pMap.get("thunderValues");
                        redPacketsGroup.setThunderValues(thunderValues);
                        String redPacketsOdds = (String) pMap.get("redPacketsOdds");
                        redPacketsGroup.setOdds(new BigDecimal(redPacketsOdds));
                    }else {
                        redPacketsGroup.setType(CommonConstants.RED_PACKET_ORDINARY);
                    }
                    redPacketsGroup.setUid(groupMsg.getUid());
                    redPacketsGroup.setStatus(CommonConstants.GROUP_REDPACKETS_STATE_WAIT);
                    redPacketsGroup.setCreated(new Date());
                    redPacketsGroupMapper.create(redPacketsGroup);
                    UserWalletLog userWalletLog = new UserWalletLog();
                    userWalletLog.setAmount(redPacketsAmount);
                    userWalletLog.setBitType(BitNameType.TOROCUS.code());
                    userWalletLog.setIsAdds(0);
                    userWalletLog.setCreated(new Date());
                    userWalletLog.setUid(groupMsg.getUid());
                    userWalletLog.setType(WalletConstants.LOG_TYPE_SDPKS);
                    userWalletLog.setBalance(modify.getBitTorocusTrc20());
                    userWalletLogMapper.create(userWalletLog);
                    if(members != null && members.size() > 0) {
                        List<GroupUnpushMsg> unpushMsgList = new ArrayList<GroupUnpushMsg>();
                        for (GroupMembersDto groupMembersDto : members) {
                            Long uid = groupMembersDto.getUid();
                            if(uid.longValue() != groupMsg.getUid().longValue()){
                                GroupUnpushMsg groupUnpushMsg = new GroupUnpushMsg();
                                groupUnpushMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_FAIL);
                                groupUnpushMsg.setMsgId(groupMsg.getId());
                                groupUnpushMsg.setContent(groupMsg.getContent());
                                groupUnpushMsg.setRuid(groupMembersDto.getUid());
                                groupUnpushMsg.setUid(groupMsg.getUid());
                                groupUnpushMsg.setType(groupMsg.getType());
                                groupUnpushMsg.setGroupId(groupMsg.getGroupId());
                                groupUnpushMsg.setCreated(new Date());
                                unpushMsgList.add(groupUnpushMsg);
                            }

                        }
                        if(unpushMsgList.size() > 0) {
                            groupUnpushMsgMapper.insertBatch(unpushMsgList);
                        }
                    }
                    tMap.put("success", true);
                    tMap.put("groupMsg", groupMsg);
                    tMap.put("redPacketsGroup", redPacketsGroup);

                    //初始化红包缓存信息
                    String groupRedPacketsId = redPacketsGroup.getId().toString();
                    RedPacketsUtil.initSurplusNum(groupRedPacketsId, redPacketsGroup.getNum());
                    LinkedList<BigDecimal> rpList = new LinkedList<BigDecimal>();
                    Set<String> thunderSet = new HashSet<String>();
                    boolean isEx = false;
                    if(GroupConstants.GROUP_REDPACKET_TYPE_LUCK.equals(redPacketsGroup.getType())) {
                        do {
                            try {
                                isEx = false;
                                rpList = RedPacketsUtil.randomFair(redPacketsGroup.getAmount(), redPacketsGroup.getNum());
                            } catch (Exception e) {
                                isEx = true;
                            }
                        } while (isEx);
                    }else if(GroupConstants.GROUP_REDPACKET_TYPE_ORDINARY.equals(redPacketsGroup.getType())) {
                        do {
                            try {
                                isEx = false;
                                rpList = RedPacketsUtil.alikeFair(redPacketsGroup.getAmount(), redPacketsGroup.getNum());
                            } catch (Exception e) {
                                isEx = true;
                            }
                        } while (isEx);
                    }else if(GroupConstants.GROUP_REDPACKET_TYPE_THUNDER.equals(redPacketsGroup.getType())) {
                        String[] thunderValues = redPacketsGroup.getThunderValues().split(",");
                        Collections.addAll(thunderSet, thunderValues);
                        do {
                            try {
                                rpList = RedPacketsUtil.randomFalfRange(redPacketsGroup.getAmount(), redPacketsGroup.getNum());
                                isEx = false;
                            } catch (Exception e) {
                                isEx = true;
                            }
                        } while (isEx);
                    }
                    RedPacketsUtil.initAmountValues(groupRedPacketsId, rpList);

                    RedPacketsUtil.initLock(groupRedPacketsId);

                    String redPacketId = redPacketsGroup.getId().toString();
                    String redPacketKey = CommonConstants.GROUP_RED_PACKET_KEY.concat(redPacketId);
                    stringRedisTemplate.boundValueOps(redPacketKey).set(redPacketId);
                    stringRedisTemplate.boundValueOps(redPacketKey).expire(redPacketsGroup.getExpireTime().getTime() - System.currentTimeMillis(), TimeUnit.MILLISECONDS);
                }
            }else {
                toBreak = true;
                tMap.put("success", false);
            }
        }while (!toBreak);

        return tMap;
    }

    @Override
    public List<ChatGroupLogDto> getChatLogByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO) {
        return groupMsgMapper.selectChatLogByObject(groupChatUnPushMsgVO);
    }

    @Override
    public int getMsgTotalByUser(Long gid) {
        return groupMsgMapper.selectMsgTotalByUser(gid);
    }
}