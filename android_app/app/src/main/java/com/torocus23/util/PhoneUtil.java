package com.torocus23.util;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.text.TextUtils;

import com.torocus23.model.PhoneBean;

import java.util.ArrayList;
import java.util.List;

public class PhoneUtil {
    // 号码
    public final static String NUM = ContactsContract.CommonDataKinds.Phone.NUMBER;
    // 联系人姓名
    public final static String NAME = ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME;

    //上下文对象
    private Context context;
    //联系人提供者的uri
    private Uri phoneUri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI;

    public PhoneUtil(Context context){
        this.context = context;
    }

    //获取所有联系人
    public List<PhoneBean> getPhoneName(){
        List<PhoneBean> phoneList = new ArrayList<>();
        ContentResolver cr = context.getContentResolver();
        Cursor cursor = cr.query(phoneUri,new String[]{NUM,NAME},null,null,null);
        while (cursor.moveToNext()){
            PhoneBean phoneBean = new PhoneBean();
            phoneBean.setName(cursor.getString(cursor.getColumnIndex(NAME)));
            String phone = cursor.getString(cursor.getColumnIndex(NUM)).replace(" ","").replace("-","");
            String phoneStr = phone;
            if(!TextUtils.isEmpty(phone)){
                if(phone.substring(0,1).equals("0")){
                    phone = phoneStr.substring(1,phone.length());
                }
            }
            phoneBean.setTelPhone(phone);
            phoneList.add(phoneBean);
        }
        return phoneList;
    }

    public String getPhone(){
        String phone = "",phoneStr="";
        ContentResolver cr = context.getContentResolver();
        Cursor cursor = cr.query(phoneUri,new String[]{NUM,NAME},null,null,null);
        while (cursor.moveToNext()){
            String str = cursor.getString(cursor.getColumnIndex(NUM)).replace(" ","").replace("-","");
            phoneStr = str;
            if(!TextUtils.isEmpty(str)){
                if(str.substring(0,1).equals("0")){
                    str = phoneStr.substring(1,phoneStr.length());
                }
            }
            phone += str+",";
        }
        if(TextUtils.isEmpty(phone)){
            return null;
        }else{
            return phone.substring(0,phone.length()-1);
        }
    }
}
