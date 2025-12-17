package com.torocus23.util;

import com.torocus23.model.Contact;


import java.util.Comparator;

public class PinYinUtils implements Comparator<Contact> {
    public static PinYinUtils instance = null;

    public static PinYinUtils getInstance() {
        if (instance == null) {
            instance = new PinYinUtils();
        }
        return instance;
    }


    @Override
    public int compare(Contact o1, Contact o2) {
        if (o1.getLetter().equals("@") || o2.getLetter().equals("#")) {
            return -1;
        } else if (o1.getLetter().equals("#") || o2.getLetter().equals("@")) {
            return 1;
        } else {
            return o1.getLetter().compareTo(o2.getLetter());
        }
    }
}
