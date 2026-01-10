package com.amway.demo.context;

import lombok.AllArgsConstructor;

public class UserContext {

    private static final ThreadLocal<User> INFO = new ThreadLocal<>();

    @AllArgsConstructor
    public static class User {

        private String uid;
    }

    public static User getInfo() {

        return INFO.get();
    }

    public static void setInfo(User info) {

        UserContext.INFO.set(info);
    }

    public static void clear() {

        INFO.remove();
    }
}
