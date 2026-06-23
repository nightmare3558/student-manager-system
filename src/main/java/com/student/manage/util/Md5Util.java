package com.student.manage.util;

import cn.hutool.crypto.SecureUtil;

public class Md5Util {

    public static String encrypt(String password) {
        return SecureUtil.md5(password);
    }

    public static boolean verify(String raw, String encoded) {
        return SecureUtil.md5(raw).equals(encoded);
    }

}
