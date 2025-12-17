package com.brsx.torocus.common.util.jpush;


import cn.jpush.api.JPushClient;
import cn.jpush.api.push.PushResult;
import cn.jpush.api.push.model.Message;
import cn.jpush.api.push.model.Options;
import cn.jpush.api.push.model.Platform;
import cn.jpush.api.push.model.PushPayload;
import cn.jpush.api.push.model.audience.Audience;
import cn.jpush.api.push.model.notification.AndroidNotification;
import cn.jpush.api.push.model.notification.IosNotification;
import cn.jpush.api.push.model.notification.Notification;
import com.brsx.torocus.common.constant.CommonConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * JPush极光推送Java服务器端实例
 *
 * @author tangxiyao
 * <p>用于向Android设备和iOS设备推送消息 </p>
 */
public class JpushClientUtil {

    private static Logger logger = LoggerFactory.getLogger(JpushClientUtil.class);

    private final static String appKey = "52c61321c9968ced2d5a367a";

    private final static String masterSecret = "b37b39316ccfd7bee5d0de57";

    private static JPushClient jPushClient = new JPushClient(masterSecret,appKey);


    public static void main(String[] args) {

        //sendMsgByAliasIos("AI", "content");
        Map<String,String> params = new HashMap<String,String>();
        params.put("type","1");
        params.put("type1","1");
        params.put("type2","1");
        params.put("type3","1");
        //sendToAllAndroid("好好干", "好好干", "好好干", JSONObject.toJSONString(params));
        //sendToAllIos("好好干", "好好干", "好好干", "好好干");
        //sendMsgByAliasAndroid("123","好好干");
        //sendToRegistrationId("190e35f7e02e05b6a48","csd", "csd", "csd","csd");
        //int r1 = sendMsgByAliasAndroid("412195138798878721","好好干", params);
        int r = sendMsgByAliasIos("411856261597626369","好好干", params);
        //int r = sendToAllIos("411855988154957825","411855988154957825","好好干","好好干");
        //System.out.println(r1);
        System.out.println(r);
    }

    /**
     * 推送给设备标识参数的用户
     *
     * @param registrationId     设备标识
     * @param notification_title 通知内容标题
     * @param msg_title          消息内容标题
     * @param msg_content        消息内容
     * @param extrasparam        扩展字段
     * @return 0推送失败，1推送成功
     */
    /*
    public static int sendToRegistrationId(String registrationId,String notification_title, String msg_title, String msg_content,String extrasparam) {
        int result = 0;
        try {
            PushPayload pushPayload = JpushClientUtil.buildPushObject_all_registrationId_alertWithTitle(registrationId, notification_title, msg_title,msg_content, extrasparam);
            System.out.println(pushPayload);
            PushResult pushResult = jPushClient.sendPush(pushPayload);
            System.out.println(pushResult);
            if (pushResult.isResultOK()) {
                result = 1;
            }
        } catch (APIConnectionException e) {
            e.printStackTrace();

        } catch (APIRequestException e) {
            e.printStackTrace();
        }

        return result;
    }
    */

    /**
     * 发送给所有安卓用户
     *
     * @param notification_title 通知内容标题
     * @param msg_title          消息内容标题
     * @param msg_content        消息内容
     * @param extrasparam        扩展字段
     * @return 0推送失败，1推送成功
     */
    public static int sendToAllAndroid(String notification_title,String msg_title, String msg_content, String extrasparam) {
        int result = 0;
        try {
            PushPayload pushPayload = JpushClientUtil.buildPushObject_android_all_alertWithTitle(notification_title, msg_title, msg_content,extrasparam);
            System.out.println(pushPayload);
            PushResult pushResult = jPushClient.sendPush(pushPayload);
            System.out.println(pushResult);
            if (pushResult.isResultOK()) {
                result = 1;
            }
        } catch (Exception e) {

            e.printStackTrace();
        }

        return result;
    }

    /**
     * 发送给所有IOS用户
     *
     * @param notification_title 通知内容标题
     * @param msg_title          消息内容标题
     * @param msg_content        消息内容
     * @param extrasparam        扩展字段
     * @return 0推送失败，1推送成功
     */
    public static int sendToAllIos(String notification_title, String msg_title,String msg_content, String extrasparam) {
        int result = 0;
        try {
            PushPayload pushPayload = JpushClientUtil.buildPushObject_ios_all_alertWithTitle(notification_title,msg_title, msg_content, extrasparam);
            pushPayload.resetOptionsApnsProduction(true);
            System.out.println(pushPayload);
            PushResult pushResult = jPushClient.sendPush(pushPayload);
            System.out.println(pushResult);
            if (pushResult.isResultOK()) {
                result = 1;
            }
        } catch (Exception e) {

            e.printStackTrace();
        }

        return result;
    }


    /**
     * 发送给所有用户
     *
     * @param notification_title 通知内容标题
     * @param msg_title          消息内容标题
     * @param msg_content        消息内容
     * @param extrasparam        扩展字段
     * @return 0推送失败，1推送成功
     */
    public static int sendToAll(String notification_title, String msg_title,String msg_content, String extrasparam) {
        int result = 0;
        try {
            PushPayload pushPayload = JpushClientUtil.buildPushObject_android_and_ios(notification_title,msg_title, msg_content, extrasparam);
            System.out.println(pushPayload);
            PushResult pushResult = jPushClient.sendPush(pushPayload);
            System.out.println(pushResult);
            if (pushResult.isResultOK()) {
                result = 1;
            }
        } catch (Exception e) {

            e.printStackTrace();
        }

        return result;
    }

    public static PushPayload buildPushObject_android_and_ios(
            String notification_title, String msg_title, String msg_content,
            String extrasparam) {
        return PushPayload.newBuilder().setPlatform(Platform.android_ios()).setAudience(Audience.all()).setNotification(Notification.newBuilder().setAlert(notification_title).addPlatformNotification(AndroidNotification.newBuilder().setAlert(notification_title).setTitle(notification_title)
                                // 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
                                .addExtra("androidNotification extras key",
                                        extrasparam)
                                .build())
                        .addPlatformNotification(IosNotification.newBuilder()
                                // 传一个IosAlert对象，指定apns title、title、subtitle等
                                .setAlert(notification_title)
                                // 直接传alert
                                // 此项是指定此推送的badge自动加1
                                .incrBadge(1)
                                // 此字段的值default表示系统默认声音；传sound.caf表示此推送以项目里面打包的sound.caf声音来提醒，
                                // 如果系统没有此音频则以系统默认声音提醒；此字段如果传空字符串，iOS9及以上的系统是无声音提醒，以下的系统是默认声音
                                .setSound("sound.caf")
                                // 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
                                .addExtra("iosNotification extras key",
                                        extrasparam)
                                // 此项说明此推送是一个background推送，想了解background看：http://docs.jpush.io/client/ios_tutorials/#ios-7-background-remote-notification
                                // .setContentAvailable(true)

                                .build())
                        .build())
                // Platform指定了哪些平台就会像指定平台中符合推送条件的设备进行推送。 jpush的自定义消息，
                // sdk默认不做任何处理，不会有通知提示。建议看文档http://docs.jpush.io/guideline/faq/的
                // [通知与自定义消息有什么区别？]了解通知和自定义消息的区别
                .setMessage(Message.newBuilder().setMsgContent(msg_content)
                        .setTitle(msg_title)
                        .addExtra("message extras key", extrasparam).build())

                .setOptions(Options.newBuilder()
                        // 此字段的值是用来指定本推送要推送的apns环境，false表示开发，true表示生产；对android和自定义消息无意义
                        .setApnsProduction(true)
                        // 此字段是给开发者自己给推送编号，方便推送者分辨推送记录
                        .setSendno(1)
                        // 此字段的值是用来指定本推送的离线保存时长，如果不传此字段则默认保存一天，最多指定保留十天，单位为秒
                        .setTimeToLive(86400).build())
                .build();
    }

    private static PushPayload buildPushObject_all_registrationId_alertWithTitle(
            String registrationId, String notification_title, String msg_title,
            String msg_content, String extrasparam) {

        System.out.println("----------buildPushObject_all_all_alert");
        // 创建一个IosAlert对象，可指定APNs的alert、title等字段
        // IosAlert iosAlert = IosAlert.newBuilder().setTitleAndBody("title",
        // "alert body").build();

        return PushPayload.newBuilder()
                // 指定要推送的平台，all代表当前应用配置了的所有平台，也可以传android等具体平台
                .setPlatform(Platform.all())
                // 指定推送的接收对象，all代表所有人，也可以指定已经设置成功的tag或alias或该应应用客户端调用接口获取到的registration
                // id
                .setAudience(Audience.registrationId(registrationId))
                // jpush的通知，android的由jpush直接下发，iOS的由apns服务器下发，Winphone的由mpns下发
                .setNotification(Notification.newBuilder()
                        // 指定当前推送的android通知
                        .addPlatformNotification(
                                AndroidNotification.newBuilder()

                                        .setAlert(notification_title)
                                        .setTitle(notification_title)
                                        // 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
                                        .addExtra(
                                                "androidNotification extras key",
                                                extrasparam)

                                        .build())
                        // 指定当前推送的iOS通知
                        .addPlatformNotification(IosNotification.newBuilder()
                                // 传一个IosAlert对象，指定apns title、title、subtitle等
                                .setAlert(notification_title)
                                // 直接传alert
                                // 此项是指定此推送的badge自动加1
                                .incrBadge(1)
                                // 此字段的值default表示系统默认声音；传sound.caf表示此推送以项目里面打包的sound.caf声音来提醒，
                                // 如果系统没有此音频则以系统默认声音提醒；此字段如果传空字符串，iOS9及以上的系统是无声音提醒，以下的系统是默认声音
                                .setSound("sound.caf")
                                // 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
                                .addExtra("iosNotification extras key",
                                        extrasparam)
                                // 此项说明此推送是一个background推送，想了解background看：http://docs.jpush.io/client/ios_tutorials/#ios-7-background-remote-notification
                                // 取消此注释，消息推送时ios将无法在锁屏情况接收
                                // .setContentAvailable(true)

                                .build())

                        .build())
                // Platform指定了哪些平台就会像指定平台中符合推送条件的设备进行推送。 jpush的自定义消息，
                // sdk默认不做任何处理，不会有通知提示。建议看文档http://docs.jpush.io/guideline/faq/的
                // [通知与自定义消息有什么区别？]了解通知和自定义消息的区别
                .setMessage(Message.newBuilder()

                        .setMsgContent(msg_content)

                        .setTitle(msg_title)

                        .addExtra("message extras key", extrasparam)

                        .build())

                .setOptions(Options.newBuilder()
                        // 此字段的值是用来指定本推送要推送的apns环境，false表示开发，true表示生产；对android和自定义消息无意义
                        .setApnsProduction(true)
                        // 此字段是给开发者自己给推送编号，方便推送者分辨推送记录
                        .setSendno(1)
                        // 此字段的值是用来指定本推送的离线保存时长，如果不传此字段则默认保存一天，最多指定保留十天；
                        .setTimeToLive(86400)

                        .build())

                .build();

    }

    private static PushPayload buildPushObject_android_all_alertWithTitle(
            String notification_title, String msg_title, String msg_content,
            String extrasparam) {
        System.out.println(
                "----------buildPushObject_android_registrationId_alertWithTitle");
        return PushPayload.newBuilder()
                // 指定要推送的平台，all代表当前应用配置了的所有平台，也可以传android等具体平台
                .setPlatform(Platform.android())
                // 指定推送的接收对象，all代表所有人，也可以指定已经设置成功的tag或alias或该应应用客户端调用接口获取到的registration
                // id
                .setAudience(Audience.all())
                // jpush的通知，android的由jpush直接下发，iOS的由apns服务器下发，Winphone的由mpns下发
                .setNotification(Notification.newBuilder()
                        // 指定当前推送的android通知
                        .addPlatformNotification(AndroidNotification
                                .newBuilder().setAlert(notification_title)
                                .setTitle(notification_title)
                                // 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
                                .addExtra("androidNotification extras key",
                                        extrasparam)
                                .build())
                        .build())
                // Platform指定了哪些平台就会像指定平台中符合推送条件的设备进行推送。 jpush的自定义消息，
                // sdk默认不做任何处理，不会有通知提示。建议看文档http://docs.jpush.io/guideline/faq/的
                // [通知与自定义消息有什么区别？]了解通知和自定义消息的区别
                .setMessage(Message.newBuilder().setMsgContent(msg_content)
                        .setTitle(msg_title)
                        .addExtra("message extras key", extrasparam).build())

                .setOptions(Options.newBuilder()
                        // 此字段的值是用来指定本推送要推送的apns环境，false表示开发，true表示生产；对android和自定义消息无意义
                        .setApnsProduction(true)
                        // 此字段是给开发者自己给推送编号，方便推送者分辨推送记录
                        .setSendno(1)
                        // 此字段的值是用来指定本推送的离线保存时长，如果不传此字段则默认保存一天，最多指定保留十天，单位为秒
                        .setTimeToLive(86400).build())
                .build();
    }

    private static PushPayload buildPushObject_ios_all_alertWithTitle(
            String notification_title, String msg_title, String msg_content,
            String extrasparam) {
        System.out.println(
                "----------buildPushObject_ios_registrationId_alertWithTitle");
        return PushPayload.newBuilder()
                // 指定要推送的平台，all代表当前应用配置了的所有平台，也可以传android等具体平台
                .setPlatform(Platform.ios())
                // 指定推送的接收对象，all代表所有人，也可以指定已经设置成功的tag或alias或该应应用客户端调用接口获取到的registration
                // id
                .setAudience(Audience.all())
                // jpush的通知，android的由jpush直接下发，iOS的由apns服务器下发，Winphone的由mpns下发
                .setNotification(Notification.newBuilder()
                        // 指定当前推送的android通知
                        .addPlatformNotification(IosNotification.newBuilder()
                                // 传一个IosAlert对象，指定apns title、title、subtitle等
                                .setAlert(notification_title)
                                // 直接传alert
                                // 此项是指定此推送的badge自动加1
                                .incrBadge(1)
                                // 此字段的值default表示系统默认声音；传sound.caf表示此推送以项目里面打包的sound.caf声音来提醒，
                                // 如果系统没有此音频则以系统默认声音提醒；此字段如果传空字符串，iOS9及以上的系统是无声音提醒，以下的系统是默认声音
                                .setSound("sound.caf")
                                // 此字段为透传字段，不会显示在通知栏。用户可以通过此字段来做一些定制需求，如特定的key传要指定跳转的页面（value）
                                .addExtra("iosNotification extras key",
                                        extrasparam)
                                // 此项说明此推送是一个background推送，想了解background看：http://docs.jpush.io/client/ios_tutorials/#ios-7-background-remote-notification
                                // .setContentAvailable(true)

                                .build())
                        .build())
                // Platform指定了哪些平台就会像指定平台中符合推送条件的设备进行推送。 jpush的自定义消息，
                // sdk默认不做任何处理，不会有通知提示。建议看文档http://docs.jpush.io/guideline/faq/的
                // [通知与自定义消息有什么区别？]了解通知和自定义消息的区别
                .setMessage(Message.newBuilder().setMsgContent(msg_content)
                        .setTitle(msg_title)
                        .addExtra("message extras key", extrasparam).build())

                .setOptions(Options.newBuilder()
                        // 此字段的值是用来指定本推送要推送的apns环境，false表示开发，true表示生产；对android和自定义消息无意义
                        .setApnsProduction(true)
                        // 此字段是给开发者自己给推送编号，方便推送者分辨推送记录
                        .setSendno(1)
                        // 此字段的值是用来指定本推送的离线保存时长，如果不传此字段则默认保存一天，最多指定保留十天，单位为秒
                        .setTimeToLive(86400).build())
                .build();
    }

    /**
     * 构建推送对象：所有平台，推送目标是别名为alias，通知内容为 content。
     *
     * @param alias
     * @param content
     * @return
     */
    public static PushPayload buildPushObject_all_alias_alert_android(String alias, String content, Map<String, String> map) {

        return PushPayload.newBuilder()
                .setPlatform(Platform.android())//所有平台
                .setAudience(Audience.alias(alias))//向选定的人推送
                .setNotification(Notification.android(content, "", map))//消息内容
                .build();
    }
    public static PushPayload buildPushObject_all_alias_alert_android_fcm(String alias, String content, Map<String, String> map, String urlStr) {
        Notification notification = Notification.newBuilder()
                .addPlatformNotification(AndroidNotification.newBuilder()
                        .setAlert(content)
                        .setTitle("")
                        .addCustom("uri_action", urlStr)
                        .addExtras(map)
                        .build())
                .build();

        return PushPayload.newBuilder()
                .setPlatform(Platform.android())//所有平台
                .setAudience(Audience.alias(alias))//向选定的人推送
                .setNotification(notification)//消息内容
                .build();
    }

    /**
     * 构建推送对象：所有平台，推送目标是别名为alias，通知内容为 content。
     *
     * @param alias
     * @param content
     * @return
     */
    public static PushPayload buildPushObject_all_alias_alert_ios(String alias, String content, Map<String, String> map) {
        return PushPayload.newBuilder()
                .setPlatform(Platform.ios())//所有平台
                .setAudience(Audience.alias(alias))//向选定的人推送
                .setNotification(Notification.ios(content, map))
                .build();
    }

    /**
     * 指定别名推送（别名对应工号）
     *
     * @param alias
     * @param content
     * @return
     */
    public static int sendMsgByAliasIos(String alias, String content) {
        int result = 0;
        try {
            Map<String, String> map = new HashMap<String,String>();
            map.put("type", "2");
            PushPayload pushPayload = JpushClientUtil.buildPushObject_all_alias_alert_ios(alias, content, map);

            pushPayload.resetOptionsApnsProduction(true);
            PushResult pushResult = jPushClient.sendPush(pushPayload);
            if (pushResult.isResultOK()) {
                result = 1;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 指定别名推送
     *
     * @param alias
     * @param content
     * @return
     */
    public static int sendMsgByAliasIos(String alias, String content, Map<String, String> map) {
        int result = 0;
        try {
            PushPayload pushPayload = JpushClientUtil.buildPushObject_all_alias_alert_ios(alias, content, map);

            pushPayload.resetOptionsApnsProduction(false);
            PushResult pushResult = jPushClient.sendPush(pushPayload);
            if (pushResult.isResultOK()) {
                result = 1;
                logger.info("苹果系统>>>>>>>>>>>>>>>推送成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }


    /**
     * 指定别名推送（别名对应工号android）
     *
     * @param alias
     * @param content
     * @return
     */
    public static int sendMsgByAliasAndroid(String alias, String content) {
        int result = 0;
        try {
            Map<String, String> map = new HashMap<String,String>();
            map.put("type", "2");
            PushPayload push = JpushClientUtil.buildPushObject_all_alias_alert_android(alias, content, map);
            push.resetOptionsApnsProduction(true);
            PushResult resultPush = jPushClient.sendPush(push);
            if (resultPush.isResultOK()) {
                result = 1;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 指定别名推送
     *
     * @param alias
     * @param content
     * @return
     */
    public static int sendMsgByAliasAndroid(String alias, String content, Map<String, String> map) {
        int result = 0;
        try {
            PushPayload push = JpushClientUtil.buildPushObject_all_alias_alert_android_fcm(alias, content, map, CommonConstants.JUMP_PAGE_IM);
            push.resetOptionsApnsProduction(true);
            PushResult resultPush = jPushClient.sendPush(push);
            if (resultPush.isResultOK()) {
                result = 1;
                logger.info("安卓系统>>>>>>>>>>>>>>>推送成功");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}
