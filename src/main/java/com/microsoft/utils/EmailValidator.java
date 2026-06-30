package com.microsoft.utils;

import java.util.Set;

public class EmailValidator {
    // 常见的合法顶级域名（可根据业务扩展）
    private static final Set<String> VALID_TLDS = Set.of(
        "com", "net", "org", "edu", "gov", "cn", "com.cn", "net.cn",
        "org.cn", "edu.cn", "gov.cn", "com.hk", "com.tw", "co.jp",
        "co.uk", "de", "fr", "it", "es", "ru", "io", "app", "dev"
    );

    /**
     * 从邮箱中提取顶级域名
     * @param domain 完整域名，如 outlook.co
     * @return 顶级域名，如 co
     */
    public static String extractTld(String domain) {
        if (domain == null || !domain.contains(".")) {
            return "";
        }
        // 取最后一个点后面的部分
        return domain.substring(domain.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 校验顶级域名是否合法
     */
    public static boolean isTldValid(String domain) {
        String tld = extractTld(domain);
        return VALID_TLDS.contains(tld);
    }
}