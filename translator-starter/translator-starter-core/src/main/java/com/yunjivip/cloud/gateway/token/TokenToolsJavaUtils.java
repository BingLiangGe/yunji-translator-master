package com.yunjivip.cloud.gateway.token;

import java.util.Locale;

/**
 * TokenDynamicsUtils 类用于处理令牌动态编码和解码。
 */
public class TokenToolsJavaUtils {
    /**
     * 获取当前时间戳（秒）。
     * 必须是10位数
     *
     * @return 当前时间戳（秒）。
     */
    private static long getTimeTemp() {
        return System.currentTimeMillis() / 1000;
    }

    /**
     * 处理数据长度参数，生成编码所需的参数。
     *
     * @param dataSize 数据长度。
     * @return 包含 baseSize、split、numLength 的 int 数组，如果 dataSize <= 50 则返回 null。
     * baseSize 扩容后的长度，split 分块数，numLength 每块的长度
     */
    private static int[] processX(int dataSize) {
        if (dataSize <= 50) return null;
        int baseSize = dataSize * 2;
        int split = (int) (getTimeTemp() % 50 + 23);
        split = Math.max(split, 23); // 确保 split >= 23
        int numLength = dataSize / split;
        System.out.println("baseSize=" + baseSize + ",split=" + split + ",numLength=" + numLength + ",dataSize=" + dataSize);
        return new int[]{baseSize, split, numLength};
    }

    /**
     * 将字符串编码为数字。
     * 将传入的字符串编码转为对应的数字 A -> 0, B -> 1 ....J->9
     *
     * @param encoded 待编码的字符串，仅包含 'A' 到 'J' 之间的字符。
     * @return 编码后的数字。
     */
    private static int stringToNum(String encoded) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < encoded.length(); i++) {
            char c = encoded.charAt(i);
            int result = (c - 'A'); // 'A'→0, 'B'→1...'J'→9
            stringBuilder.insert(0, result);
        }
        String string = stringBuilder.toString();
        return Integer.parseInt(string);
    }

    /**
     * 将数字转换为字符串编码。
     *
     * @param num 待编码的数字。
     * @return 编码后的字符串。
     */
    private static String numToString(int num) {
        //将数字转为字符串并根据index规则转码
        String tempStr = String.valueOf(num);
        StringBuilder stringBuilder = new StringBuilder();
        char[] index = "ABCDEFGHIJKLMNO".toCharArray();
        System.out.println(index.length);
        for (char c : tempStr.toCharArray()) {
            int i = c - '0';
            stringBuilder.insert(0, index[i]);
        }
        return stringBuilder.toString();
    }

    /**
     * 编码函数，将字节数组进行编码。
     *
     * @param input 待编码的字节数组。
     * @return 编码后的字符串，如果输入为 null 或数据长度不满足条件则返回 null。
     * output = baseSize长度
     */
    public static String encode(byte[] input) {
        if (input == null) return null;
        int[] params = processX(input.length);
        if (params == null) return null;

        int baseSize = params[0];
        int split = params[1];
        int numLength = params[2];

        byte[] output = new byte[baseSize];
        byte[] tempOutput = new byte[baseSize];
        int totalCount = split - 1;

        // 数据重组逻辑：将数据按照一定规则进行重排
        for (int i = 0; i < split / 2; i++) {
            totalCount--;
            int start = totalCount * numLength;
            int start1 = i * numLength;
            System.arraycopy(input, start, tempOutput, start, numLength);
            System.arraycopy(input, start1, output, (totalCount) * numLength, numLength);
            System.arraycopy(tempOutput, start, output, i * numLength, numLength);
        }
        System.arraycopy(input, (split - 1) * numLength, output, split * numLength, input.length - ((split - 1) * numLength));
        // 添加时间戳
        String timeStr = numToString((int) getTimeTemp());
        return String.format(Locale.ROOT, "%d.%d.%s%s", split * 2 + 1, numLength * 2 + 1, timeStr, new String(removeEmptyBytes(output)));
    }

    /**
     * 移除空的元素
     *
     * @param bytes 待处理的字节数组。
     * @return 移除空元素后的字节数组。
     * 移除 bytes数组中0的元素
     */
    private static byte[] removeEmptyBytes(byte[] bytes) {
        int count = 0;
        // 先统计非 0 元素个数
        for (byte b : bytes) {
            if (b != 0) {
                count++;
            }
        }
        // 创建新数组并复制非 0 元素
        byte[] result = new byte[count];
        int index = 0;
        for (byte b : bytes) {
            if (b != 0) {
                result[index++] = b;
            }
        }
        return result;


    }

    /**
     * 解码函数，将编码后的字符串进行解码。
     *
     * @param encoded 待解码的字符串。
     * @return 解码后的字节数组，如果输入为 null、长度不足或格式错误则返回 null。
     * @return
     */
    public static String decode(String encoded) {
        if (encoded == null) return null;
        if (encoded.length() < 10) return null; // 至少包含时间戳，如果内容长度小于10认为数据有问题
        String[] parts = encoded.split("\\.");
        if (parts.length < 3) {
            return null;
        }
        int split = (Integer.parseInt(parts[0]) - 1) / 2;
        int numLength = (Integer.parseInt(parts[1]) - 1) / 2;
        String timeStr = parts[2].substring(0, 10);

        String dataStr = encoded.substring(encoded.indexOf(timeStr) + timeStr.length());
        // 真正要解析的内容
        byte[] data = dataStr.getBytes();

        byte[] output = new byte[dataStr.length()];
        int totalCount = split - 1;

        // 反向数据重组
        for (int i = 0; i < split / 2; i++) {
            totalCount--;
            int start = totalCount * numLength;
            int start1 = i * numLength;
            System.arraycopy(data, start, output, start1, numLength);
            System.arraycopy(data, start1, output, start, numLength);
        }
        System.arraycopy(data, (split - 1) * numLength, output, (split - 1) * numLength, dataStr.length() - (split - 1) * numLength);
        return new String(output);
    }
}
