package com.torocus23.event;

import com.torocus23.model.UserBean;

public class MyfragmentEvent {
    private UserBean user;

    public MyfragmentEvent(UserBean user) {
        this.user = user;
    }

    public UserBean getUser() {
        return user;
    }

    public void setUser(UserBean user) {
        this.user = user;
    }
}
