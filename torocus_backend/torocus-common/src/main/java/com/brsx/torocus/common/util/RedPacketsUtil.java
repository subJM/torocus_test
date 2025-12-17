package com.brsx.torocus.common.util;

import org.apache.commons.lang3.RandomUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 红包工具类
 *
 * @author Administrator
 */
public class RedPacketsUtil {

    public static final double MIN_REDPACKETS_VALUE = 0.01;

    public static final double MIN_REDPACKETS_VALUE_PLATFORM = 5.0;

    public static final double MAX_REDPACKETS_VALUE_PLATFORM = 80.0;

    private static final int CAPACITY = 512;

    private static final ConcurrentHashMap<String, Lock> lockMap = new ConcurrentHashMap<String, Lock>(CAPACITY);

    private static final Map<String, Integer> surplusNumMap = new HashMap<String, Integer>(CAPACITY);

    private static final Map<String, LinkedList<BigDecimal>> amountValues = new HashMap<String, LinkedList<BigDecimal>>(CAPACITY);

    private static final Random random = new Random();

    private static final Map<String, Integer> robotRedPacketThunderNum = new HashMap<String, Integer>(CAPACITY);

    /**
     * 机器人单次红包中雷数
     *
     * @param groupRedPacketsId
     * @return
     */
    public static int robotRedPacketThunderNum(String groupRedPacketsId) {
        Integer robotThunderNum = robotRedPacketThunderNum.get(groupRedPacketsId.toString());
        if (robotThunderNum != null) {
            robotThunderNum = robotThunderNum += 1;
        } else {
            robotThunderNum = 1;
        }
        robotRedPacketThunderNum.put(groupRedPacketsId, robotThunderNum);
        return robotThunderNum;
    }

    /**
     * 清理机器人单次红包中雷数缓存
     *
     * @param groupRedPacketsId
     * @return
     */
    public static void resetRobotRedPacketThunderNum(String groupRedPacketsId) {
        Integer robotThunderNum = robotRedPacketThunderNum.get(groupRedPacketsId.toString());
        if (robotThunderNum != null) {
            robotRedPacketThunderNum.remove(groupRedPacketsId);
        }
    }


    /**
     * 初始化剩余红包数量
     *
     * @param groupRedPacketsId
     * @param num
     * @return
     */
    public static boolean initSurplusNum(String groupRedPacketsId, Integer num) {
        surplusNumMap.put(groupRedPacketsId, num);
        return true;
    }

    /**
     * 扣减红包剩余数量
     *
     * @param groupRedPacketsId
     * @return
     */
    public static boolean decreaseSurplusNum(String groupRedPacketsId) {
        Integer surplusNum = surplusNumMap.get(groupRedPacketsId);
        if (surplusNum == null) {
            return false;
        }
        surplusNum--;
        surplusNumMap.put(groupRedPacketsId, surplusNum);
        return true;
    }

    /**
     * 获取红包剩余数量
     *
     * @param groupRedPacketsId
     * @return
     */
    public static int getSurplusNum(String groupRedPacketsId) {
        Integer surplusNum = surplusNumMap.get(groupRedPacketsId);
        if (surplusNum == null) {
            return 0;
        }
        return surplusNum;
    }


    /**
     * 获取剩余红包值
     *
     * @param groupRedPacketsId
     * @return
     */
    public static BigDecimal getSurplusAmount(String groupRedPacketsId) {
        LinkedList<BigDecimal> amounts = amountValues.get(groupRedPacketsId);
        BigDecimal initAmount = new BigDecimal(0);
        for (BigDecimal amount : amounts) {
            initAmount.add(amount);
        }
        return initAmount;
    }


    /**
     * 获取锁
     *
     * @param groupRedPacketsId
     * @return
     */
    public static Lock getLock(String groupRedPacketsId) {
        return lockMap.get(groupRedPacketsId);
    }

    /**
     * 初始化锁
     *
     * @param groupRedPacketsId
     * @return
     */
    public static boolean initLock(String groupRedPacketsId) {
        Lock lock = new ReentrantLock();
        lockMap.put(groupRedPacketsId, lock);
        return true;
    }

    /**
     * 初始化金额散列分布
     *
     * @param groupRedPacketsId
     * @return
     */
    public static boolean initAmountValues(String groupRedPacketsId, LinkedList<BigDecimal> list) {
        amountValues.put(groupRedPacketsId, list);
        return true;
    }

    /**
     * 从金额池中获取普通金额
     *
     * @param groupRedPacketsId
     */
    public static BigDecimal pollAmountNomal(String groupRedPacketsId) {
        LinkedList<BigDecimal> list = amountValues.get(groupRedPacketsId);
        Collections.shuffle(list);
        BigDecimal amount = list.get(0);
        //移除集合
        list.remove(0);

        return amount;
    }

    /**
     * 获取中雷的红包值
     *
     * @param groupRedPacketsId
     * @param thunderValues
     * @return
     */
    public static BigDecimal pollAmountThunder(String groupRedPacketsId, String[] thunderValues) {
        LinkedList<BigDecimal> list = amountValues.get(groupRedPacketsId);
        Collections.shuffle(list);

        BigDecimal amount = BigDecimal.ZERO;
        int index = 0;
        for (int i = 0; i < list.size(); i++) {
            index = i;

            for (String thunder : thunderValues) {
                if (amount.compareTo(BigDecimal.ZERO) == 1) {
                    break;
                }
                if (list.get(i).toString().endsWith(thunder)) {
                    amount = list.get(i);
                    break;
                }
            }

            if (amount.compareTo(BigDecimal.ZERO) == 1) {
                break;
            }
        }
        //移除集合
        list.remove(index);

        return amount;
    }

    /**
     * 获取不中雷的红包值
     *
     * @param groupRedPacketsId
     * @param thunderValues
     * @return
     */
    public static BigDecimal pollAmountNoThunder(String groupRedPacketsId, String[] thunderValues) {
        LinkedList<BigDecimal> list = amountValues.get(groupRedPacketsId);
        if (list.size() == 1) {
            return list.get(0);
        }
        Collections.shuffle(list);
        BigDecimal amount = BigDecimal.ZERO;
        int index = 0;
        int isSure = 0;
        for (int i = 0; i < list.size(); i++) {
            index = i;
            for (int j = 0; j < thunderValues.length; j++) {
                if (list.get(i).toString().endsWith(thunderValues[j])) {
                    break;
                } else {
                    amount = list.get(i);
                    if (j == thunderValues.length - 1) {
                        isSure = 1;
                        break;
                    }
                    continue;
                }
            }
            if (isSure == 1) {
                break;
            }
        }
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            amount = list.get(0);
            list.remove(0);
        } else {
            list.remove(index);
        }
        return amount;
    }

    /**
     * 处理特殊金额生成
     *
     * @param totalAmount
     * @param num
     */
    private static void handleSpecialAomount(BigDecimal totalAmount, int num, LinkedList<BigDecimal> list) {

        boolean isSpecial = false;

        BigDecimal specialAomount = BigDecimal.valueOf(MIN_REDPACKETS_VALUE).multiply(BigDecimal.valueOf(num));
        if (specialAomount.compareTo(totalAmount) == 0) {
            isSpecial = true;
        }
        //specialAomount = totalAmount.divide(BigDecimal.valueOf(num));
        specialAomount = totalAmount.divide(BigDecimal.valueOf(num), 2, BigDecimal.ROUND_DOWN);
        if (specialAomount.compareTo(BigDecimal.valueOf(MIN_REDPACKETS_VALUE)) <= 0) {
            isSpecial = true;
        }

        if (isSpecial) {

            for (int i = 0; i < num; i++) {

                BigDecimal itemAmount = BigDecimal.ZERO;
                BigDecimal genarateTotalAmount = BigDecimal.ZERO;

                for (BigDecimal item : list) {
                    genarateTotalAmount = genarateTotalAmount.add(item);
                }

                BigDecimal surplusAmount = totalAmount.subtract(genarateTotalAmount);

                if (i == Math.subtractExact(num, 1)) {
                    itemAmount = surplusAmount;
                } else {
                    itemAmount = BigDecimal.valueOf(MIN_REDPACKETS_VALUE);
                }
                list.add(itemAmount);
            }
        }
    }

    /**
     * 完全随机生成红包值
     *
     * @param totalAmount
     * @param num
     * @return
     */
    public static LinkedList<BigDecimal> randomFair(BigDecimal totalAmount, int num) {
        LinkedList<BigDecimal> list = new LinkedList<BigDecimal>();

        handleSpecialAomount(totalAmount, num, list);
        if (!list.isEmpty()) {
            return list;
        }

        for (int i = 0; i < num; i++) {

            BigDecimal genarateTotalAmount = BigDecimal.ZERO;
            for (BigDecimal item : list) {
                genarateTotalAmount = genarateTotalAmount.add(item);
            }

            BigDecimal surplusAmount = totalAmount.subtract(genarateTotalAmount);
            BigDecimal itemAmount = BigDecimal.ZERO;

            if (i == Math.subtractExact(num, 1)) {
                itemAmount = surplusAmount;
            } else {

                double itemValue = RandomUtils.nextDouble(RedPacketsUtil.MIN_REDPACKETS_VALUE, surplusAmount.doubleValue());
                itemAmount = new BigDecimal(itemValue).setScale(2, BigDecimal.ROUND_DOWN);
            }
            list.add(itemAmount);
        }

        BigDecimal sumAmount = BigDecimal.ZERO;
        boolean isZero = false;

        for (BigDecimal itemAmount : list) {

            if (itemAmount.compareTo(BigDecimal.ZERO) == 0) {
                isZero = true;
                break;
            }
            sumAmount = sumAmount.add(itemAmount);
        }
        if (isZero) {
            throw new RuntimeException("生成各个红包金额有误");
        }
        if (sumAmount.compareTo(totalAmount) != 0) {
            throw new RuntimeException("生成各个红包金额有误");
        }

        return list;
    }


    /**
     * 生成同等金额红包值
     *
     * @param totalAmount
     * @param num
     * @return
     */
    public static LinkedList<BigDecimal> alikeFair(BigDecimal totalAmount, int num) {
        LinkedList<BigDecimal> list = new LinkedList<>();
        BigDecimal numBig = new BigDecimal(num);
        BigDecimal everyAmount = totalAmount.divide(numBig, 2, BigDecimal.ROUND_DOWN);
        BigDecimal tempValue = totalAmount.subtract(everyAmount.multiply(numBig));
        for (int i = 0;i < num;i++){
            if(i == (num-1)){
                list.add(everyAmount.add(tempValue));
            }else {
                list.add(everyAmount);
            }
        }
        return list;
    }


    /**
     * 半值范围随机生成红包值
     *
     * @param totalAmount
     * @param num
     * @return
     */
    public static LinkedList<BigDecimal> randomFalfRange(BigDecimal totalAmount, int num) {
        LinkedList<BigDecimal> list = new LinkedList<BigDecimal>();

        for (int i = 0; i < num; i++) {

            BigDecimal genarateTotalAmount = BigDecimal.ZERO;
            for (BigDecimal item : list) {
                genarateTotalAmount = genarateTotalAmount.add(item);
            }
            int listSize = list.size();
            listSize = num - listSize;
            BigDecimal surplusAmount = totalAmount.subtract(genarateTotalAmount);
            BigDecimal itemAmount = BigDecimal.ZERO;

            if (i == Math.subtractExact(num, 1)) {
                itemAmount = surplusAmount;
            } else {

                double itemValue = RandomUtils.nextDouble(RedPacketsUtil.MIN_REDPACKETS_VALUE,
                        surplusAmount.divide(new BigDecimal(listSize), 2, BigDecimal.ROUND_DOWN).doubleValue()
                );
                itemAmount = new BigDecimal(itemValue).setScale(2, BigDecimal.ROUND_DOWN);
            }
            list.add(itemAmount);
        }

        BigDecimal sumAmount = BigDecimal.ZERO;
        boolean isZero = false;

        for (BigDecimal itemAmount : list) {
            if (itemAmount.compareTo(BigDecimal.ZERO) == 0) {
                isZero = true;
                break;
            }
            sumAmount = sumAmount.add(itemAmount);
        }
        if (isZero) {
            throw new RuntimeException("生成各个红包金额有误");
        }
        if (sumAmount.compareTo(totalAmount) != 0) {
            throw new RuntimeException("生成各个红包金额有误");
        }

        return list;
    }


    /**
     * 半值范围随机生成红包值(三分天下群专用)
     *
     * @param totalAmount
     * @param num
     * @return
     */
    public static LinkedList<BigDecimal> randomFalfRangePlatform(BigDecimal totalAmount, int num) {
        LinkedList<BigDecimal> list = new LinkedList<BigDecimal>();

        for (int i = 0; i < num; i++) {

            BigDecimal genarateTotalAmount = BigDecimal.ZERO;
            for (BigDecimal item : list) {
                genarateTotalAmount = genarateTotalAmount.add(item);
            }
            int listSize = list.size();
            listSize = num - listSize;
            BigDecimal surplusAmount = totalAmount.subtract(genarateTotalAmount);
            BigDecimal itemAmount = BigDecimal.ZERO;

            if (i == Math.subtractExact(num, 1)) {
                itemAmount = surplusAmount;
            } else {
                boolean isOk;
                do {
                    double itemValue = RandomUtils.nextDouble(RedPacketsUtil.MIN_REDPACKETS_VALUE_PLATFORM,
                            surplusAmount.divide(new BigDecimal(listSize), 2, BigDecimal.ROUND_DOWN).doubleValue());
                    itemAmount = new BigDecimal(itemValue).setScale(2, BigDecimal.ROUND_DOWN);
                    if (itemAmount.compareTo(new BigDecimal(RedPacketsUtil.MIN_REDPACKETS_VALUE_PLATFORM)) < 0 ||
                            itemAmount.compareTo(new BigDecimal(RedPacketsUtil.MAX_REDPACKETS_VALUE_PLATFORM)) > 0) {
                        isOk = true;
                    } else {
                        isOk = false;
                    }
                } while (isOk);
            }
            list.add(itemAmount);
        }

        BigDecimal sumAmount = BigDecimal.ZERO;
        boolean isZero = false;

        for (BigDecimal itemAmount : list) {
            if (itemAmount.compareTo(BigDecimal.ZERO) == 0) {
                isZero = true;
                break;
            }
            sumAmount = sumAmount.add(itemAmount);
        }
        if (isZero) {
            throw new RuntimeException("生成各个红包金额有误");
        }
        if (sumAmount.compareTo(totalAmount) != 0) {
            throw new RuntimeException("生成各个红包金额有误");
        }
        BigDecimal maxValue = new BigDecimal(RedPacketsUtil.MAX_REDPACKETS_VALUE_PLATFORM);
        boolean unComplete = false;
        boolean isFirst = true;
        do {
            //第一次进入
            if (isFirst) {
                //最后一个红包值
                BigDecimal redPacketsValue = list.get(list.size() - 1);
                //大于红包限制最大值
                if (redPacketsValue.compareTo(maxValue) > 0) {
                    int randomValue = (int) (Math.random() * 9 + 1);
                    BigDecimal subValue = redPacketsValue.subtract(maxValue);
                    subValue = subValue.add(new BigDecimal(randomValue));
                    redPacketsValue = redPacketsValue.subtract(subValue);
                    list.set(list.size() - 1, redPacketsValue);
                    BigDecimal changeValue = list.get(randomValue);
                    changeValue = changeValue.add(subValue);
                    list.set(randomValue, changeValue);
                    unComplete = true;
                    isFirst = false;
                    continue;
                } else {
                    unComplete = false;
                    break;
                }
            }
            int j = 0;
            for (int i = 0; i < list.size(); i++) {
                BigDecimal redPacketsValue = list.get(i);
                if (redPacketsValue.compareTo(maxValue) > 0) {
                    j = 1;
                    int randomValue = (int) (Math.random() * 9 + 1);
                    BigDecimal subValue = redPacketsValue.subtract(maxValue);
                    subValue = subValue.add(new BigDecimal(randomValue));
                    redPacketsValue = redPacketsValue.subtract(subValue);
                    BigDecimal changeValue = list.get(randomValue);
                    changeValue = changeValue.add(subValue);
                    list.remove(randomValue);
                    list.set(randomValue, changeValue);
                }
            }
            if (j == 0) {
                unComplete = false;
            } else if (j == 1) {
                unComplete = true;
            }
        } while (unComplete);
        Collections.shuffle(list);
        return list;
    }

    /**
     * 生成带有雷值红包值。(VIP使用)
     *
     * @param totalAmount   原始金额
     * @param num           红包数量
     * @param thunderValues 雷值集合
     * @param minThunderNum 最小雷值数量
     * @param isFair        是否公平:为false的时候 由于金额，和雷值，数量分配   可能会失败。需要重复调用直到成功生成
     * @return
     */
    public static LinkedList<BigDecimal> randomThunder(BigDecimal totalAmount,
                                                       int num,
                                                       HashSet<String> thunderValues,
                                                       int minThunderNum,
                                                       boolean isFair) {

        if (minThunderNum >= num) {
            throw new RuntimeException("雷值红包个数错误");
        }
        if (minThunderNum <= 0) {
            minThunderNum = thunderValues.size();
        }

        LinkedList<BigDecimal> list = new LinkedList<BigDecimal>();

        //已经生成雷值红包个数
        int haveCreateThunderNum = 0;

        List<String> thunderValueList = new ArrayList<String>(thunderValues);

        //循环红包个数,逐个生成红包
        for (int i = 0; i < num; i++) {

            BigDecimal genarateTotalAmount = BigDecimal.ZERO;
            for (BigDecimal item : list) {
                genarateTotalAmount = genarateTotalAmount.add(item);
            }

            BigDecimal surplusAmount = totalAmount.subtract(genarateTotalAmount);
            BigDecimal itemAmount = BigDecimal.ZERO;

            if (i == Math.subtractExact(num, 1)) {
                itemAmount = surplusAmount;
            } else {

                if (haveCreateThunderNum < minThunderNum) {

                    String tValue = null;
                    //生产雷值红包
                    //创建小数点左边值
                    double itemValue = 0;
                    if (isFair) {
                        itemValue = RandomUtils.nextDouble(RedPacketsUtil.MIN_REDPACKETS_VALUE,
                                surplusAmount.divide(new BigDecimal(2), 2, BigDecimal.ROUND_DOWN).doubleValue()
                        );
                    } else {
                        itemValue = RandomUtils.nextDouble(RedPacketsUtil.MIN_REDPACKETS_VALUE,
                                surplusAmount.doubleValue()
                        );
                    }

                    BigDecimal tempDecimail = new BigDecimal(itemValue).setScale(2, BigDecimal.ROUND_DOWN);

                    tValue = new Double(tempDecimail.doubleValue()).toString();
                    if (tValue.contains(".")) {
                        tValue = tValue.substring(0, tValue.length() - 1);
                    } else {
                        tValue = tValue.concat(".");
                    }

                    String value = null;
                    for (String tvalue : thunderValues) {
                        value = tvalue;
                        break;
                    }

                    thunderValues.remove(value);

                    //如果value为null,则表示thunderValues 里的雷值已经正常生成完.剩余则随机挑选雷值生成。
                    if (value == null) {
                        value = thunderValueList.get(random.nextInt(thunderValueList.size()));
                    }
                    tValue = tValue.concat(value);

                    //已经生成雷值红包个数量累加
                    haveCreateThunderNum++;
                    itemAmount = new BigDecimal(tValue);
                } else {
                    //生产随机红包值
                    double itemValue = 0;
                    if (isFair) {
                        itemValue = RandomUtils.nextDouble(RedPacketsUtil.MIN_REDPACKETS_VALUE,
                                surplusAmount.divide(new BigDecimal(2), 2, BigDecimal.ROUND_DOWN).doubleValue()
                        );
                    } else {
                        itemValue = RandomUtils.nextDouble(RedPacketsUtil.MIN_REDPACKETS_VALUE,
                                surplusAmount.doubleValue()
                        );
                    }

                    itemAmount = new BigDecimal(itemValue).setScale(2, BigDecimal.ROUND_DOWN);
                }
            }
            list.add(itemAmount);
        }

        BigDecimal sumAmount = BigDecimal.ZERO;
        boolean isZero = false;

        for (BigDecimal itemAmount : list) {
            if (itemAmount.compareTo(BigDecimal.ZERO) == 0) {
                isZero = true;
                break;
            }
            sumAmount = sumAmount.add(itemAmount);
        }
        if (isZero) {
            throw new RuntimeException("生成各个红包金额有误");
        }
        if (sumAmount.compareTo(totalAmount) != 0) {
            throw new RuntimeException("生成各个红包金额有误");
        }


        return list;
    }


    /**
     * 清理
     *
     * @param groupRedPacketsId
     */
    public static void clear(String groupRedPacketsId) {
        lockMap.remove(groupRedPacketsId);
        surplusNumMap.remove(groupRedPacketsId);
        amountValues.remove(groupRedPacketsId);
    }

    public static void main(String[] args) {
        boolean isEx = false;
        for (int i = 0; i < 50; i++) {
            BigDecimal total = BigDecimal.ZERO;
            LinkedList<BigDecimal> randomFalfRangePlatform = randomFalfRangePlatform(new BigDecimal("500"), 50);
            System.out.println(randomFalfRangePlatform);
            System.out.println("--------------------------------------------------------------");
            for (BigDecimal bigDecimal : randomFalfRangePlatform) {
                total = total.add(bigDecimal);
                if (bigDecimal.compareTo(new BigDecimal("80.0")) > 0 || bigDecimal.compareTo(new BigDecimal("5.0")) < 0) {
                    isEx = true;
                    System.out.println("发生异常了");
                    System.out.println(bigDecimal);
                    System.out.println("-------------------");
                }
            }
            System.out.println("总值:" + total);
        }
        if (!isEx) {
            System.out.println("执行完了未发生异常");
        }
        //HashSet<String> values = new HashSet<String>();
        //values.add("4");
        //values.add("9");
        //System.out.println(new BigDecimal("0.5").intValue());

        //System.out.println(RandomUtils.nextInt(0, 1));

        //System.out.println(randomThunder(new BigDecimal("50"),7,values,1,true));

        //LinkedList<BigDecimal> a = randomThunder(new BigDecimal("0.3"),2,values,1,true);

        long start = System.currentTimeMillis();
        System.out.println("开始:" + start);
        List<BigDecimal> a = randomFalfRange(new BigDecimal("1000"), 50);
        long end = System.currentTimeMillis();
        System.out.println("结束:" + end);
        System.out.println(end - start);
        //LinkedList<BigDecimal> a = randomFalfRange(new BigDecimal("0.03"),3);


//		for (BigDecimal bigDecimal : a) {
//			System.out.println(bigDecimal);
//		}
//		System.out.println(  Arrays.toString(a.toArray()));

        BigDecimal b = BigDecimal.ZERO;
        for (BigDecimal c : a) {
            b = b.add(c);
        }
        System.out.println(b);
        //System.out.println(RandomUtils.nextDouble(0.01, 0.03));
    }
}
