package com.brsx.torocus.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.ExportUserDto;
import com.brsx.torocus.dto.UserWalletDto;
import com.brsx.torocus.mapper.UserMapper;
import com.brsx.torocus.mapper.UserWalletBittsLogMapper;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.IUserService;
import com.brsx.torocus.service.IUserWalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("userService")
public class UserServiceImpl implements IUserService {

    @Autowired
    private IUserWalletService userWalletService;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private UserWalletLogMapper userWalletLogMapper;

    @Resource
    private UserWalletBittsLogMapper userWalletBittsLogMapper;


    /**
     * 根据ID获取单个数据
     */
    public User getById(String id) {
        return userMapper.selectById(id);
    }

    /**
     * 根据昵称获取用户信息
     */
    @Override
    public User getByNickName(String nickName) {
        return userMapper.selectByNickName(nickName);
    }

    @Override
    public User getByPhone(String phone) {
        return userMapper.getByPhone(phone);
    }

    @Override
    public List<User> getAllByPhone(String phone) {
        return userMapper.selectAllByPhone(phone);
    }

    @Override
    public User getByEmail(String email) {
        return userMapper.selectByEmail(email);
    }

    @Override
    public User getByIdAndPhone(Long idAndPhone) {
        return userMapper.getByIdAndPhone(idAndPhone);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return userMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<User> getByMap(Map<String, Object> map) {
        return userMapper.selectByMap(map);
    }

    @Override
    public List<UserWalletDto> getByIdAndPhoneAndNickName(Map<String, Object> map) {
        List<UserWalletDto> list = userMapper.selectByIdAndPhoneAndNickName(map);
        for (UserWalletDto userWalletDto : list) {
            if (userWalletDto.getBitBtc() == null) {
                userWalletDto.setBitBtc("0");
            }
            if (userWalletDto.getBitEth() == null) {
                userWalletDto.setBitEth("0");
            }
            if (userWalletDto.getBitTorocusTrc20() == null) {
                userWalletDto.setBitTorocusTrc20("0");
            }
            if (userWalletDto.getBitTorocusErc20() == null) {
                userWalletDto.setBitTorocusErc20("0");
            }
            if (userWalletDto.getBitUsdtErc20() == null) {
                userWalletDto.setBitUsdtErc20("0");
            }
            Long phone = userWalletDto.getPhone();
            if (null != phone) {
                String format = new DecimalFormat("00000000000").format(phone);
                userWalletDto.setPhoneStr(format);
            }
            userWalletDto.setBitBtc(new DecimalFormat(",##0.000000").format(new BigDecimal(userWalletDto.getBitBtc())));
            userWalletDto.setBitUsdtErc20(new DecimalFormat(",##0.000000").format(new BigDecimal(userWalletDto.getBitUsdtErc20())));
            userWalletDto.setBitEth(new DecimalFormat(",##0.000000").format(new BigDecimal(userWalletDto.getBitEth())));
            userWalletDto.setBitTorocusTrc20(new DecimalFormat(",##0.000000").format(new BigDecimal(userWalletDto.getBitTorocusTrc20())));
            userWalletDto.setBitTorocusErc20(new DecimalFormat(",##0.000000").format(new BigDecimal(userWalletDto.getBitTorocusErc20())));
        }
        return list;
    }

    @Override
    public List<ExportUserDto> exportUser(Map<String, Object> map) {
        return userMapper.exportUser(map);
    }

    @Override
    public List<User> getByPhoneAndEmail(Map<String, Object> map) {
        return userMapper.getByPhoneAndEmail(map);
    }

    /**
     * 新增
     *
     * @return
     */
    @Transactional
    public int create(User user) {
        int isOk = userMapper.create(user);
        if (isOk > 0) {
            userWalletService.initWalletByUid(user.getId());
        }
        return isOk;
    }

    /**
     * 新增用户并奖励
     *
     * @return
     */
    @Transactional
    public int createAndReward(User user, boolean rewardFlag) {
        int isOk = userMapper.create(user);
        if (isOk > 0) {
            userWalletService.initWalletByUid(user.getId());
            if (rewardFlag) {
                String inviteRewardAmount = (String) SysConfigCache.getVal(SysConfigEnum.COMMON_USER_INVITE_REWARD_AMOUNT.code());//普通用户邀请人奖励金额
                String beInviteRewardAmount = (String) SysConfigCache.getVal(SysConfigEnum.COMMON_USER_BE_INVITE_REWARD_AMOUNT.code());//普通用户被邀请人奖励金额
                boolean self = false;
                boolean parent = false;
                do {
                    UserWallet userWallet = userWalletMapper.selectUserWalletByUid(user.getId());
                    UserWallet modifyWallet = new UserWallet();
                    modifyWallet.setId(userWallet.getId());
                    modifyWallet.setRebateBalance(userWallet.getRebateBalance().add(new BigDecimal(beInviteRewardAmount)));
                    modifyWallet.setVersion(userWallet.getVersion());
                    int ok = userWalletMapper.updateBalanceByObj(modifyWallet);
                    if (ok > 0) {
                        self = true;
                        UserWalletLog userWalletLog = new UserWalletLog();
                        userWalletLog.setUid(user.getId());
                        userWalletLog.setCreated(new Date());
                        userWalletLog.setBitType(BitNameType.REBATE_BALANCE.code());
                        userWalletLog.setIsAdds(1);
                        userWalletLog.setAmount(new BigDecimal(beInviteRewardAmount));
                        userWalletLog.setBalance(modifyWallet.getRebateBalance());
                        userWalletLog.setType(WalletConstants.BE_INVITE_REWARD);
                        userWalletLogMapper.create(userWalletLog);
                    }
                } while (!self);
                do {
                    UserWallet userWallet = userWalletMapper.selectUserWalletByUid(user.getInviteId());
                    UserWallet modifyWallet = new UserWallet();
                    modifyWallet.setId(userWallet.getId());
                    modifyWallet.setRebateBalance(userWallet.getRebateBalance().add(new BigDecimal(inviteRewardAmount)));
                    modifyWallet.setVersion(userWallet.getVersion());
                    int ok = userWalletMapper.updateBalanceByObj(modifyWallet);
                    if (ok > 0) {
                        parent = true;
                        UserWalletLog userWalletLog = new UserWalletLog();
                        userWalletLog.setUid(user.getInviteId());
                        userWalletLog.setCreated(new Date());
                        userWalletLog.setBitType(BitNameType.REBATE_BALANCE.code());
                        userWalletLog.setIsAdds(1);
                        userWalletLog.setAmount(new BigDecimal(inviteRewardAmount));
                        userWalletLog.setBalance(modifyWallet.getRebateBalance());
                        userWalletLog.setType(WalletConstants.INVITE_REWARD);
                        userWalletLogMapper.create(userWalletLog);
                    }
                } while (!parent);
            }
        }
        return isOk;
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(User user) {
        return userMapper.update(user);
    }

    /**
     * 开放给外部个人信息
     *
     * @param id
     * @return
     */
    public Object outInfo(Long id) {
        User user = userMapper.selectById(id.toString());

        if (user == null) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":user");
        }

        JSONObject userInfo = new JSONObject();

        userInfo.put("uid", user.getId());
        userInfo.put("phone", user.getPhone());
        userInfo.put("nickName", user.getNickName());
        userInfo.put("email", user.getEmail());

        UserWallet wallet = userWalletMapper.selectUserWalletByUid(user.getId());

        JSONObject walletInfo = new JSONObject();

        BigDecimal torocusBalance = BigDecimal.ZERO;
        if (wallet != null) {
            torocusBalance = wallet.getGameBalance();
        }

        walletInfo.put("torocusBalance", torocusBalance.toPlainString());

        walletInfo.put("tor20", wallet.getBitTorocusTrc20());

        userInfo.put("walletInfo", walletInfo);

        return MsgUtil.success(userInfo);
    }

    @Override
    public User getByInviteCode(String sb) {
        return userMapper.selectByInviteCode(sb);
    }

    @Override
    public int updateInviteCode(Long userId, String inviteCode) {
        Map<String, Object> params = new HashMap<>();
        params.put("id", userId);
        params.put("inviteCode", inviteCode);
        return userMapper.updateInviteCode(params);
    }

    @Override
    public List<User> getUsers() {
        return userMapper.getUsers();
    }

    @Override
    public int updateBitStatus(String bitStatus) {
        return userMapper.updateBitStatus(bitStatus);
    }

	@Override
	public int updateStatus(Integer status) {
		return userMapper.updateStatus(status);
	}


}