package com.yunjivip.cloud.admin.util;


import java.security.SecureRandom;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 配对码生成器：生成 6 位随机码，包含 2 个大写字母和 4 个数字，且保证不重复。
 */
public class PairingCodeGenerator {

    // 用于随机数生成，线程安全
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS  = "0123456789";

    // 内存中保存已经生成过的配对码，保证不重复
    private static final Set<String> GENERATED = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private PairingCodeGenerator() {
        // 私有构造，禁止实例化
    }

    /**
     * 生成一个唯一的配对码。如果已生成过则自动重试。
     *
     * @return 长度 6，且包含恰好 2 个大写字母和 4 个数字的随机字符串
     */
    public static String generate() {
        String code;
        // Set.add 返回 true 表示添加成功（即之前未存在），添加失败则重试
        do {
            code = generateCode();
        } while (!GENERATED.add(code));
        return code;
    }

    /**
     * 清空已生成记录，只有在你确实想“重置”时才调用。
     */
    public static void reset() {
        GENERATED.clear();
    }

    /**
     * 真正随机拼凑出 2 个大写字母 + 4 个数字，并打乱顺序。
     */
    private static String generateCode() {
        char[] pool = new char[6];
        // 前两位先放字母
        for (int i = 0; i < 2; i++) {
            pool[i] = LETTERS.charAt(RANDOM.nextInt(LETTERS.length()));
        }
        // 接下来放数字
        for (int i = 2; i < 6; i++) {
            pool[i] = DIGITS.charAt(RANDOM.nextInt(DIGITS.length()));
        }
        // Fisher–Yates 洗牌，打乱字母和数字的位置
        for (int i = pool.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char tmp = pool[i];
            pool[i] = pool[j];
            pool[j] = tmp;
        }
        return new String(pool);
    }
}
