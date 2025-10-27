package com.juniorscenter.minikadimlar.service.rules;

public class PasswordRules {
    // At least 1 letter, 1 digit, 6-64 length (RegisterRequest already enforces size)
    private static final String REGEX = "^(?=.*[A-Za-z])(?=.*\\d).{6,64}$";

    public static boolean strongEnough(String password) {
        if (password == null) return false;
        return password.matches(REGEX);
    }
}
