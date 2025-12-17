
package com.torocus23.im.utils;




import com.torocus23.R;

import java.util.LinkedHashMap;

/**
 * 表情加载类,可自己添加多种表情，分别建立不同的map存放和不同的标志符即可
 */
public class EmotionUtils {

    /**
     * key-表情文字;
     * value-表情图片资源
     */
    public static LinkedHashMap<String, Integer> EMPTY_GIF_MAP;
    public static LinkedHashMap<String, Integer> EMOTION_STATIC_MAP;


    static {
        //放gif图
        EMPTY_GIF_MAP = new LinkedHashMap<>();
        EMPTY_GIF_MAP.put("[最右]", R.mipmap.d_zuiyou);
        EMPTY_GIF_MAP.put("[微笑]", R.mipmap.d_hehe);
        EMPTY_GIF_MAP.put("[嘻嘻]", R.mipmap.d_xixi);
        EMPTY_GIF_MAP.put("[哈哈]", R.mipmap.d_haha);
        EMPTY_GIF_MAP.put("[爱你]", R.mipmap.d_aini);
        EMPTY_GIF_MAP.put("[挖鼻]", R.mipmap.d_wabishi);
        EMPTY_GIF_MAP.put("[吃惊]", R.mipmap.d_chijing);
        EMPTY_GIF_MAP.put("[晕]", R.mipmap.d_yun);
        EMPTY_GIF_MAP.put("[泪]", R.mipmap.d_lei);
        EMPTY_GIF_MAP.put("[馋嘴]", R.mipmap.d_chanzui);
        EMPTY_GIF_MAP.put("[抓狂]", R.mipmap.d_zhuakuang);
        EMPTY_GIF_MAP.put("[哼]", R.mipmap.d_heng);
        EMPTY_GIF_MAP.put("[可爱]", R.mipmap.d_keai);
        EMPTY_GIF_MAP.put("[怒]", R.mipmap.d_nu);
        EMPTY_GIF_MAP.put("[汗]", R.mipmap.d_han);
        EMPTY_GIF_MAP.put("[害羞]", R.mipmap.d_haixiu);
        EMPTY_GIF_MAP.put("[睡]", R.mipmap.d_shuijiao);
        EMPTY_GIF_MAP.put("[钱]", R.mipmap.d_qian);
        EMPTY_GIF_MAP.put("[偷笑]", R.mipmap.d_touxiao);
        EMPTY_GIF_MAP.put("[笑cry]", R.mipmap.d_xiaoku);
        EMPTY_GIF_MAP.put("[doge]", R.mipmap.d_doge);
        EMPTY_GIF_MAP.put("[喵喵]", R.mipmap.d_miao);
        EMPTY_GIF_MAP.put("[酷]", R.mipmap.d_ku);
        EMPTY_GIF_MAP.put("[衰]", R.mipmap.d_shuai);
        EMPTY_GIF_MAP.put("[闭嘴]", R.mipmap.d_bizui);
        EMPTY_GIF_MAP.put("[鄙视]", R.mipmap.d_bishi);
        EMPTY_GIF_MAP.put("[色]", R.mipmap.d_huaxin);
        EMPTY_GIF_MAP.put("[鼓掌]", R.mipmap.d_guzhang);
        EMPTY_GIF_MAP.put("[悲伤]", R.mipmap.d_beishang);
        EMPTY_GIF_MAP.put("[思考]", R.mipmap.d_sikao);
        EMPTY_GIF_MAP.put("[生病]", R.mipmap.d_shengbing);
        EMPTY_GIF_MAP.put("[亲亲]", R.mipmap.d_qinqin);
        EMPTY_GIF_MAP.put("[怒骂]", R.mipmap.d_numa);
        EMPTY_GIF_MAP.put("[太开心]", R.mipmap.d_taikaixin);
        EMPTY_GIF_MAP.put("[白眼]", R.mipmap.d_landelini);
        EMPTY_GIF_MAP.put("[右哼哼]", R.mipmap.d_youhengheng);
        EMPTY_GIF_MAP.put("[左哼哼]", R.mipmap.d_zuohengheng);
        EMPTY_GIF_MAP.put("[嘘]", R.mipmap.d_xu);
        EMPTY_GIF_MAP.put("[委屈]", R.mipmap.d_weiqu);
        EMPTY_GIF_MAP.put("[吐]", R.mipmap.d_tu);
        EMPTY_GIF_MAP.put("[可怜]", R.mipmap.d_kelian);
        EMPTY_GIF_MAP.put("[哈欠]", R.mipmap.d_dahaqi);
        EMPTY_GIF_MAP.put("[挤眼]", R.mipmap.d_jiyan);
        EMPTY_GIF_MAP.put("[失望]", R.mipmap.d_shiwang);
        EMPTY_GIF_MAP.put("[顶]", R.mipmap.d_ding);
        EMPTY_GIF_MAP.put("[疑问]", R.mipmap.d_yiwen);
        EMPTY_GIF_MAP.put("[困]", R.mipmap.d_kun);
        EMPTY_GIF_MAP.put("[感冒]", R.mipmap.d_ganmao);
        EMPTY_GIF_MAP.put("[拜拜]", R.mipmap.d_baibai);
        EMPTY_GIF_MAP.put("[黑线]", R.mipmap.d_heixian);
        EMPTY_GIF_MAP.put("[阴险]", R.mipmap.d_yinxian);
        EMPTY_GIF_MAP.put("[打脸]", R.mipmap.d_dalian);
        EMPTY_GIF_MAP.put("[傻眼]", R.mipmap.d_shayan);
        EMPTY_GIF_MAP.put("[互粉]", R.mipmap.f_hufen);
        EMPTY_GIF_MAP.put("[心]", R.mipmap.l_xin);
        EMPTY_GIF_MAP.put("[伤心]", R.mipmap.l_shangxin);
        EMPTY_GIF_MAP.put("[猪头]", R.mipmap.d_zhutou);
        EMPTY_GIF_MAP.put("[熊猫]", R.mipmap.d_xiongmao);
        EMPTY_GIF_MAP.put("[兔子]", R.mipmap.d_tuzi);
        EMPTY_GIF_MAP.put("[握手]", R.mipmap.h_woshou);
        EMPTY_GIF_MAP.put("[作揖]", R.mipmap.h_zuoyi);
        EMPTY_GIF_MAP.put("[赞]", R.mipmap.h_zan);
        EMPTY_GIF_MAP.put("[耶]", R.mipmap.h_ye);
        EMPTY_GIF_MAP.put("[good]", R.mipmap.h_good);
        EMPTY_GIF_MAP.put("[弱]", R.mipmap.h_ruo);
        EMPTY_GIF_MAP.put("[NO]", R.mipmap.h_buyao);
        EMPTY_GIF_MAP.put("[ok]", R.mipmap.h_ok);
        EMPTY_GIF_MAP.put("[haha]", R.mipmap.h_haha);
        EMPTY_GIF_MAP.put("[来]", R.mipmap.h_lai);
        EMPTY_GIF_MAP.put("[拳头]", R.mipmap.h_quantou);
        EMPTY_GIF_MAP.put("[威武]", R.mipmap.f_v5);
        EMPTY_GIF_MAP.put("[鲜花]", R.mipmap.w_xianhua);
        EMPTY_GIF_MAP.put("[钟]", R.mipmap.o_zhong);
        EMPTY_GIF_MAP.put("[浮云]", R.mipmap.w_fuyun);
        EMPTY_GIF_MAP.put("[飞机]", R.mipmap.o_feiji);
        EMPTY_GIF_MAP.put("[月亮]", R.mipmap.w_yueliang);
        EMPTY_GIF_MAP.put("[太阳]", R.mipmap.w_taiyang);
        EMPTY_GIF_MAP.put("[微风]", R.mipmap.w_weifeng);
        EMPTY_GIF_MAP.put("[下雨]", R.mipmap.w_xiayu);
        EMPTY_GIF_MAP.put("[给力]", R.mipmap.f_geili);
        EMPTY_GIF_MAP.put("[神马]", R.mipmap.f_shenma);
        EMPTY_GIF_MAP.put("[围观]", R.mipmap.o_weiguan);
        EMPTY_GIF_MAP.put("[话筒]", R.mipmap.o_huatong);
        EMPTY_GIF_MAP.put("[奥特曼]", R.mipmap.d_aoteman);
        EMPTY_GIF_MAP.put("[草泥马]", R.mipmap.d_shenshou);
        EMPTY_GIF_MAP.put("[萌]", R.mipmap.f_meng);
        EMPTY_GIF_MAP.put("[囧]", R.mipmap.f_jiong);
        EMPTY_GIF_MAP.put("[织]", R.mipmap.f_zhi);
        EMPTY_GIF_MAP.put("[礼物]", R.mipmap.o_liwu);
        EMPTY_GIF_MAP.put("[喜]", R.mipmap.f_xi);
        EMPTY_GIF_MAP.put("[围脖]", R.mipmap.o_weibo);
        EMPTY_GIF_MAP.put("[音乐]", R.mipmap.o_yinyue);
        EMPTY_GIF_MAP.put("[绿丝带]", R.mipmap.o_lvsidai);
        EMPTY_GIF_MAP.put("[蛋糕]", R.mipmap.o_dangao);
        EMPTY_GIF_MAP.put("[蜡烛]", R.mipmap.o_lazhu);
        EMPTY_GIF_MAP.put("[干杯]", R.mipmap.o_ganbei);
        EMPTY_GIF_MAP.put("[男孩儿]", R.mipmap.d_nanhaier);
        EMPTY_GIF_MAP.put("[女孩儿]", R.mipmap.d_nvhaier);
        EMPTY_GIF_MAP.put("[肥皂]", R.mipmap.d_feizao);
        EMPTY_GIF_MAP.put("[照相机]", R.mipmap.o_zhaoxiangji);
        EMPTY_GIF_MAP.put("[浪]", R.mipmap.d_lang);
        EMPTY_GIF_MAP.put("[沙尘暴]", R.mipmap.w_shachenbao);

        //放静态图片
        EMOTION_STATIC_MAP = new LinkedHashMap<>();

        EMOTION_STATIC_MAP.put("[最右]", R.mipmap.d_zuiyou);
        EMOTION_STATIC_MAP.put("[微笑]", R.mipmap.d_hehe);
        EMOTION_STATIC_MAP.put("[嘻嘻]", R.mipmap.d_xixi);
        EMOTION_STATIC_MAP.put("[哈哈]", R.mipmap.d_haha);
        EMOTION_STATIC_MAP.put("[爱你]", R.mipmap.d_aini);
        EMOTION_STATIC_MAP.put("[挖鼻]", R.mipmap.d_wabishi);
        EMOTION_STATIC_MAP.put("[吃惊]", R.mipmap.d_chijing);
        EMOTION_STATIC_MAP.put("[晕]", R.mipmap.d_yun);
        EMOTION_STATIC_MAP.put("[泪]", R.mipmap.d_lei);
        EMOTION_STATIC_MAP.put("[馋嘴]", R.mipmap.d_chanzui);
        EMOTION_STATIC_MAP.put("[抓狂]", R.mipmap.d_zhuakuang);
        EMOTION_STATIC_MAP.put("[哼]", R.mipmap.d_heng);
        EMOTION_STATIC_MAP.put("[可爱]", R.mipmap.d_keai);
        EMOTION_STATIC_MAP.put("[怒]", R.mipmap.d_nu);
        EMOTION_STATIC_MAP.put("[汗]", R.mipmap.d_han);
        EMOTION_STATIC_MAP.put("[害羞]", R.mipmap.d_haixiu);
        EMOTION_STATIC_MAP.put("[睡]", R.mipmap.d_shuijiao);
        EMOTION_STATIC_MAP.put("[钱]", R.mipmap.d_qian);
        EMOTION_STATIC_MAP.put("[偷笑]", R.mipmap.d_touxiao);
        EMOTION_STATIC_MAP.put("[笑cry]", R.mipmap.d_xiaoku);
        EMOTION_STATIC_MAP.put("[doge]", R.mipmap.d_doge);
        EMOTION_STATIC_MAP.put("[喵喵]", R.mipmap.d_miao);
        EMOTION_STATIC_MAP.put("[酷]", R.mipmap.d_ku);
        EMOTION_STATIC_MAP.put("[衰]", R.mipmap.d_shuai);
        EMOTION_STATIC_MAP.put("[闭嘴]", R.mipmap.d_bizui);
        EMOTION_STATIC_MAP.put("[鄙视]", R.mipmap.d_bishi);
        EMOTION_STATIC_MAP.put("[色]", R.mipmap.d_huaxin);
        EMOTION_STATIC_MAP.put("[鼓掌]", R.mipmap.d_guzhang);
        EMOTION_STATIC_MAP.put("[悲伤]", R.mipmap.d_beishang);
        EMOTION_STATIC_MAP.put("[思考]", R.mipmap.d_sikao);
        EMOTION_STATIC_MAP.put("[生病]", R.mipmap.d_shengbing);
        EMOTION_STATIC_MAP.put("[亲亲]", R.mipmap.d_qinqin);
        EMOTION_STATIC_MAP.put("[怒骂]", R.mipmap.d_numa);
        EMOTION_STATIC_MAP.put("[太开心]", R.mipmap.d_taikaixin);
        EMOTION_STATIC_MAP.put("[白眼]", R.mipmap.d_landelini);
        EMOTION_STATIC_MAP.put("[右哼哼]", R.mipmap.d_youhengheng);
        EMOTION_STATIC_MAP.put("[左哼哼]", R.mipmap.d_zuohengheng);
        EMOTION_STATIC_MAP.put("[嘘]", R.mipmap.d_xu);
        EMOTION_STATIC_MAP.put("[委屈]", R.mipmap.d_weiqu);
        EMOTION_STATIC_MAP.put("[吐]", R.mipmap.d_tu);
        EMOTION_STATIC_MAP.put("[可怜]", R.mipmap.d_kelian);
        EMOTION_STATIC_MAP.put("[哈欠]", R.mipmap.d_dahaqi);
        EMOTION_STATIC_MAP.put("[挤眼]", R.mipmap.d_jiyan);
        EMOTION_STATIC_MAP.put("[失望]", R.mipmap.d_shiwang);
        EMOTION_STATIC_MAP.put("[顶]", R.mipmap.d_ding);
        EMOTION_STATIC_MAP.put("[疑问]", R.mipmap.d_yiwen);
        EMOTION_STATIC_MAP.put("[困]", R.mipmap.d_kun);
        EMOTION_STATIC_MAP.put("[感冒]", R.mipmap.d_ganmao);
        EMOTION_STATIC_MAP.put("[拜拜]", R.mipmap.d_baibai);
        EMOTION_STATIC_MAP.put("[黑线]", R.mipmap.d_heixian);
        EMOTION_STATIC_MAP.put("[阴险]", R.mipmap.d_yinxian);
        EMOTION_STATIC_MAP.put("[打脸]", R.mipmap.d_dalian);
        EMOTION_STATIC_MAP.put("[傻眼]", R.mipmap.d_shayan);
        EMOTION_STATIC_MAP.put("[互粉]", R.mipmap.f_hufen);
        EMOTION_STATIC_MAP.put("[心]", R.mipmap.l_xin);
        EMOTION_STATIC_MAP.put("[伤心]", R.mipmap.l_shangxin);
        EMOTION_STATIC_MAP.put("[猪头]", R.mipmap.d_zhutou);
        EMOTION_STATIC_MAP.put("[熊猫]", R.mipmap.d_xiongmao);
        EMOTION_STATIC_MAP.put("[兔子]", R.mipmap.d_tuzi);
        EMOTION_STATIC_MAP.put("[握手]", R.mipmap.h_woshou);
        EMOTION_STATIC_MAP.put("[作揖]", R.mipmap.h_zuoyi);
        EMOTION_STATIC_MAP.put("[赞]", R.mipmap.h_zan);
        EMOTION_STATIC_MAP.put("[耶]", R.mipmap.h_ye);
        EMOTION_STATIC_MAP.put("[good]", R.mipmap.h_good);
        EMOTION_STATIC_MAP.put("[弱]", R.mipmap.h_ruo);
        EMOTION_STATIC_MAP.put("[NO]", R.mipmap.h_buyao);
        EMOTION_STATIC_MAP.put("[ok]", R.mipmap.h_ok);
        EMOTION_STATIC_MAP.put("[haha]", R.mipmap.h_haha);
        EMOTION_STATIC_MAP.put("[来]", R.mipmap.h_lai);
        EMOTION_STATIC_MAP.put("[拳头]", R.mipmap.h_quantou);
        EMOTION_STATIC_MAP.put("[威武]", R.mipmap.f_v5);
        EMOTION_STATIC_MAP.put("[鲜花]", R.mipmap.w_xianhua);
        EMOTION_STATIC_MAP.put("[钟]", R.mipmap.o_zhong);
        EMOTION_STATIC_MAP.put("[浮云]", R.mipmap.w_fuyun);
        EMOTION_STATIC_MAP.put("[飞机]", R.mipmap.o_feiji);
        EMOTION_STATIC_MAP.put("[月亮]", R.mipmap.w_yueliang);
        EMOTION_STATIC_MAP.put("[太阳]", R.mipmap.w_taiyang);
        EMOTION_STATIC_MAP.put("[微风]", R.mipmap.w_weifeng);
        EMOTION_STATIC_MAP.put("[下雨]", R.mipmap.w_xiayu);
        EMOTION_STATIC_MAP.put("[给力]", R.mipmap.f_geili);
        EMOTION_STATIC_MAP.put("[神马]", R.mipmap.f_shenma);
        EMOTION_STATIC_MAP.put("[围观]", R.mipmap.o_weiguan);
        EMOTION_STATIC_MAP.put("[话筒]", R.mipmap.o_huatong);
        EMOTION_STATIC_MAP.put("[奥特曼]", R.mipmap.d_aoteman);
        EMOTION_STATIC_MAP.put("[草泥马]", R.mipmap.d_shenshou);
        EMOTION_STATIC_MAP.put("[萌]", R.mipmap.f_meng);
        EMOTION_STATIC_MAP.put("[囧]", R.mipmap.f_jiong);
        EMOTION_STATIC_MAP.put("[织]", R.mipmap.f_zhi);
        EMOTION_STATIC_MAP.put("[礼物]", R.mipmap.o_liwu);
        EMOTION_STATIC_MAP.put("[喜]", R.mipmap.f_xi);
        EMOTION_STATIC_MAP.put("[围脖]", R.mipmap.o_weibo);
        EMOTION_STATIC_MAP.put("[音乐]", R.mipmap.o_yinyue);
        EMOTION_STATIC_MAP.put("[绿丝带]", R.mipmap.o_lvsidai);
        EMOTION_STATIC_MAP.put("[蛋糕]", R.mipmap.o_dangao);
        EMOTION_STATIC_MAP.put("[蜡烛]", R.mipmap.o_lazhu);
        EMOTION_STATIC_MAP.put("[干杯]", R.mipmap.o_ganbei);
        EMOTION_STATIC_MAP.put("[男孩儿]", R.mipmap.d_nanhaier);
        EMOTION_STATIC_MAP.put("[女孩儿]", R.mipmap.d_nvhaier);
        EMOTION_STATIC_MAP.put("[肥皂]", R.mipmap.d_feizao);
        EMOTION_STATIC_MAP.put("[照相机]", R.mipmap.o_zhaoxiangji);
        EMOTION_STATIC_MAP.put("[浪]", R.mipmap.d_lang);
        EMOTION_STATIC_MAP.put("[沙尘暴]", R.mipmap.w_shachenbao);
    }
}
