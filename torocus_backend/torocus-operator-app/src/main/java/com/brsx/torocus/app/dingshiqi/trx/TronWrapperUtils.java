package com.brsx.torocus.app.dingshiqi.trx;

import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.tron.trident.core.ApiWrapper;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Date 2023/2/7
 * @Description
 **/
@Component
@Slf4j
public class TronWrapperUtils {
//    @Resource
//    private ApiWrapper apiWrapper1;
//    @Resource
//    private ApiWrapper apiWrapper2;
//    @Resource
//    private ApiWrapper apiWrapper3;
//    @Resource
//    private ApiWrapper apiWrapper4;
//    @Resource
//    private ApiWrapper apiWrapper5;

    public static Integer wrapperIndex = 0;
    public static ConcurrentHashMap<String, AtomicInteger> callCounters = new ConcurrentHashMap<>();
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    // 每秒钟输出并重置所有计数器的任务
    static {
        Runnable reportAndResetCounters = () -> {
            for (Map.Entry<String, AtomicInteger> entry : callCounters.entrySet()) {
                entry.getValue().set(0);
            }
        };
        scheduler.scheduleAtFixedRate(reportAndResetCounters, 1, 1, TimeUnit.SECONDS);
    }

    /**
     * 随机选择 Wrapper
     */
    @Synchronized
    public ApiWrapper randomWrapper() {
        wrapperIndex++;
        if (wrapperIndex > 3) wrapperIndex = 1;
        wrapperCounted("wrapper_" + wrapperIndex + "_count");
        switch (wrapperIndex) {
            case 1:
                System.out.println("选中了1");
                return ApiWrapper.ofMainnet("16b4afab4d3ac9272b787cd4541ba1c986505f86b9b8f7d0f511db14cdb3a637", "9044a259-f6f1-4542-97d2-b63a249ca831");
            case 2:
                System.out.println("选中了222222");
                return ApiWrapper.ofMainnet("61887eff23d0ac5706cf7458aea6595668d217d973a90fcd78d5599f415e2133", "633fb337-3392-4096-9ccd-45c8fb98a024");
            case 3:
                System.out.println("选中了3333333");
                return ApiWrapper.ofMainnet("8a71e320aaf49507fff109df6680ab8c0ba5923aa382d4c0eef7812ba2c06f78", "8eb8d54c-a7e7-4351-b7a1-6e9bec141d68");
            default:
                System.out.println("选中了defualtfualtfualtfualt");
                return ApiWrapper.ofMainnet("16b4afab4d3ac9272b787cd4541ba1c986505f86b9b8f7d0f511db14cdb3a637", "9044a259-f6f1-4542-97d2-b63a249ca831");
        }
    }

    private Integer wrapperCounted(String key) {
        callCounters.putIfAbsent(key, new AtomicInteger(0));
        int beforeCount = callCounters.get(key).intValue();
        int count;
        if (beforeCount >= 2) {
            try {
                count = callCounters.get(key).incrementAndGet();
                Thread.sleep(300);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        } else {
            count = callCounters.get(key).incrementAndGet();
        }
        return count;
    }
}
