package com.genesis.hrm.client.employee;

import com.genesis.hrm.client.employee.data.IdType;
import java.util.regex.Pattern;

/**
 * Format checks for what employees type in. Empty values pass: whether a value is required is up to each form.
 *
 * <p>TODO: hrm-server must check these too; the client only catches typing mistakes early.
 */
final class ProfileRules {

    private static final Pattern PHONE = Pattern.compile("\\+?[0-9][0-9 -]{6,15}");
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("[0-9]{8,17}");
    private static final Pattern IC_NUMBER = Pattern.compile("[0-9]{6}-[0-9]{2}-[0-9]{4}");
    private static final Pattern PASSPORT_NUMBER = Pattern.compile("[A-Za-z0-9]{6,12}");

    private ProfileRules() {
    }

    static boolean isPhone(String value) {
        return value.isBlank() || PHONE.matcher(value.strip()).matches();
    }

    static boolean isEmail(String value) {
        return value.isBlank() || EMAIL.matcher(value.strip()).matches();
    }

    /** Spaces between digit groups are allowed. */
    static boolean isAccountNumber(String value) {
        return value.isBlank() || ACCOUNT_NUMBER.matcher(value.replaceAll("\\s", "")).matches();
    }

    static boolean isIdNumber(IdType type, String value) {
        Pattern pattern = type == IdType.IC ? IC_NUMBER : PASSPORT_NUMBER;
        return value.isBlank() || pattern.matcher(value.strip()).matches();
    }
}
