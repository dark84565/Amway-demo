package com.amway.demo.context;

import lombok.AllArgsConstructor;
import lombok.Data;

public class UserContext {

    private static final ThreadLocal<User> INFO = new ThreadLocal<>();

    @Data
    @AllArgsConstructor
    public static class User {

        private Long uid;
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
