package com.microsoft.utils;

import lombok.extern.slf4j.Slf4j;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.util.Hashtable;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class DnsMxUtil {

    // 5分钟缓存
    private static final long CACHE_TTL = 5 * 60 * 1000;
    private static final ConcurrentHashMap<String, Boolean> MX_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> TIME_MAP = new ConcurrentHashMap<>();

    // 关键：指定靠谱公共DNS，解决国内解析失败
    private static final String DNS_SERVER = "223.5.5.5";

    /**
     * 提取邮箱域名
     */
    public static String getEmailDomain(String email) {
        if (email == null || !email.contains("@")) {
            return "";
        }
        return email.split("@")[1].toLowerCase().trim();
    }

    /**
     * 标准查询：是否存在MX记录（工业级、无硬编码）
     */
    public static boolean hasMxRecord(String domain) {
        if (domain.isBlank()) {
            return false;
        }

        // 缓存命中
        long now = System.currentTimeMillis();
        if (MX_CACHE.containsKey(domain)) {
            long saveTime = TIME_MAP.get(domain);
            if (now - saveTime < CACHE_TTL) {
                return MX_CACHE.get(domain);
            }
            // 过期清理
            MX_CACHE.remove(domain);
            TIME_MAP.remove(domain);
        }

        // 真实DNS MX查询
        boolean result = doQueryMx(domain);

        // 写入缓存
        MX_CACHE.put(domain, result);
        TIME_MAP.put(domain, now);
        return result;
    }

    /**
     * 底层标准MX查询 + 指定阿里云DNS
     */
    private static boolean doQueryMx(String domain) {
        Hashtable<String, String> env = new Hashtable<>();
        env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
        // 强制使用阿里云公共DNS，解决解析失败
        env.put("java.naming.provider.url", "dns://" + DNS_SERVER);
        // 超时防止卡死
        env.put("com.sun.jndi.dns.timeout.initial", "2000");
        env.put("com.sun.jndi.dns.timeout.retries", "1");

        DirContext context = null;
        try {
            context = new InitialDirContext(env);
            // 只查 MX 记录
            Attributes attrs = context.getAttributes(domain, new String[]{"MX"});
            // MX 不为null = 有邮件服务器
            return attrs.get("MX") != null;
        } catch (NamingException e) {
            // 无MX / 域名不存在 / DNS错误 统一返回false
            return false;
        } finally {
            try {
                if (context != null) context.close();
            } catch (NamingException ignored) {}
        }
    }
}