package com.operator.utils;

public class IdCardUtil {
    public static boolean isValid(String idCard) {
        if (idCard == null) {
            return false;
        }
        // Only check length (15 or 18 characters)
        return idCard.length() == 15 || idCard.length() == 18;
    }
}
