package com.sqa.simplyrugby.common;

import java.util.List;

public class BaseContext {
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> EMAIL = new ThreadLocal<>();
    private static final ThreadLocal<String> NICK_NAME = new ThreadLocal<>();
    private static final ThreadLocal<List<String>> PERMISSIONS = new ThreadLocal<>();

    public static Long getUserIdThreadLocal() {
        return USER_ID.get();
    }

    public static void setUserIdThreadLocal(Long userId) {
        USER_ID.set(userId);
    }

    public static String getEmailThreadLocal() {
        return EMAIL.get();
    }

    public static void setEmailThreadLocal(String email) {
        EMAIL.set(email);
    }

    public static String getNickNameThreadLocal() {
        return NICK_NAME.get();
    }

    public static void setNickNameThreadLocal(String nickName) {
        NICK_NAME.set(nickName);
    }

    public static List<String> getPermissions() {
        return PERMISSIONS.get();
    }

    public static void setPermissions(List<String> permissions) {
        PERMISSIONS.set(permissions);
    }

    public static void clear() {
        USER_ID.remove();
        EMAIL.remove();
        NICK_NAME.remove();
        PERMISSIONS.remove();
    }
}
