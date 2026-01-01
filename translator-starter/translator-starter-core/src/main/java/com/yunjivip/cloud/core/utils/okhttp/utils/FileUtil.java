package com.yunjivip.cloud.core.utils.okhttp.utils;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;

/**
 * Created by pc on 2017/8/8.
 */
@Slf4j
public class FileUtil {

    public final static BigDecimal byteLength = BigDecimal.valueOf(1024);

    public final static String COMPANY_KB = "KB";

    public final static String COMPANY_MB = "MB";

    public final static String COMPANY_GB = "GB";


    /**
     * 单位转换
     * 最小不足1kb，以1kb计算
     *
     * @param size 文件大小 b
     * @return
     */
    public static BigDecimal BYTE_TO_KB(BigDecimal size) {
        return size.divide(byteLength, 0, BigDecimal.ROUND_UP);
    }

    /**
     * 重新换算数据单位
     *
     * @param kb
     * @return
     */
    public static BigDecimal getEndCompany(BigDecimal kb) {
        if (kb.compareTo(byteLength) > 0) {
            BigDecimal mb = companyConvert(kb);
            if (mb.compareTo(byteLength) >= 0) {
                return companyConvert(mb).multiply(byteLength).multiply(byteLength).setScale(0, BigDecimal.ROUND_DOWN);
            }
            return mb.multiply(byteLength).setScale(0, BigDecimal.ROUND_DOWN);
        }
        return kb;
    }

    /**
     * 给文件大小增加单位
     *
     * @param kb 文件大小，单位(KB)
     * @return
     */
    public static String addCompanyToString(BigDecimal kb) {
        if (kb.compareTo(byteLength) > 0) {
            BigDecimal mb = companyConvert(kb);
            if (mb.compareTo(byteLength) >= 0) {
                return companyConvert(mb).toString().concat(COMPANY_GB);
            }
            return mb.toString().concat(COMPANY_MB);
        }
        return kb.toString().concat(COMPANY_KB);
    }

    /**
     * 单位转换
     * 从KB开始向上换算
     * 如果是传入KB大于1024则变换单位为MB
     * 如果是传入MB大于1024则变换单位为GB
     * 保留两位小数并且两位小数后向上取整
     *
     * @param size 文件大小 最小kb
     * @return
     */
    private static BigDecimal companyConvert(BigDecimal size) {
        return size.divide(byteLength, 2, BigDecimal.ROUND_UP);
    }


    /**
     * 输入流转byte[]
     */
    public static byte[] input2byte(InputStream inStream) {
        if (inStream == null) {
            return null;
        }
        byte[] in2b = null;
        BufferedInputStream in = new BufferedInputStream(inStream);
        ByteArrayOutputStream swapStream = new ByteArrayOutputStream();
        int rc = 0;
        try {
            while ((rc = in.read()) != -1) {
                swapStream.write(rc);
            }
            in2b = swapStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            closeIo(inStream, in, swapStream);
        }
        return in2b;
    }

    /**
     * 输入流转byte[]
     */
    public static byte[] file2byte(String filename) throws FileNotFoundException {
        File file = new File(filename);
        if (!file.exists()) {
            throw new FileNotFoundException(filename);
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream((int) file.length());
        BufferedInputStream in = null;
        try {
            in = new BufferedInputStream(new FileInputStream(file));
            int bufSize = 1024;
            byte[] buffer = new byte[bufSize];
            int len = 0;
            while (-1 != (len = in.read(buffer, 0, bufSize))) {
                bos.write(buffer, 0, len);
            }
            return bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 关闭流
     */
    public static void closeIo(Closeable... closeable) {
        if (null == closeable || closeable.length <= 0) {
            return;
        }
        for (Closeable cb : closeable) {
            try {
                if (null == cb) {
                    continue;
                }
                cb.close();
            } catch (IOException e) {
                throw new RuntimeException(
                        FileUtil.class.getName(), e);
            }
        }
    }

    @SneakyThrows
    public static void input2File(InputStream is, String filePath) {
        File file = new File(filePath);
        // 判断父文件是否存在,不存在就创建
        if (!file.getParentFile().exists()) {
            if (!file.getParentFile().mkdirs()) {
                // 新建文件目录失败，抛异常
                throw new IOException("创建文件(父层文件夹)失败, filepath: " + file.getAbsolutePath());
            }
        }
        // 判断文件是否存在，不存在则创建
        if (!file.exists()) {
            if (!file.createNewFile()) {
                // 新建文件失败，抛异常
                throw new IOException("创建文件失败, filepath: " + file.getAbsolutePath());
            }
        }

        FileOutputStream fileOut = null;
        FileChannel fileChannel = null;
        try {
            fileOut = new FileOutputStream(file);
            fileChannel = fileOut.getChannel();

            ReadableByteChannel readableChannel = Channels.newChannel(is);
            ByteBuffer buffer = ByteBuffer.allocate(1024 * 32);
            while (true) {
                buffer.clear();
                if (readableChannel.read(buffer) == -1) {
                    readableChannel.close();
                    break;
                }
                buffer.flip();
                fileChannel.write(buffer);
            }
        } catch (FileNotFoundException e) {
            throw new FileNotFoundException("保存文件失败, filepath: " + file.getAbsolutePath());
        } catch (IOException e) {
            throw new IOException("保存文件失败, filepath: " + file.getAbsolutePath(), e);
        } finally {
            closeIo(fileOut, is, fileChannel);
        }
    }


    @SneakyThrows
    public static void bytes2File(byte[] bytes, String filePath) {
        input2File(new ByteInputStream(bytes, bytes.length), filePath);
    }

    /**
     * 保存文件
     *
     * @param filePath
     * @param fileName
     * @param content
     * @return
     */
    public static boolean save(String filePath, String fileName, byte[] content) {
        try {
            File filedir = new File(filePath);
            if (!filedir.exists()) {
                filedir.mkdirs();
            }
            File file = new File(filedir, fileName);
            OutputStream os = new FileOutputStream(file);
            os.write(content, 0, content.length);
            os.flush();
            os.close();
        } catch (Exception e) {
            log.error("保存文件流异常，函数名称：save，fileName：{},filePath：{}，异常原因：", fileName, filePath, e);
            return false;
        }
        return true;
    }

    /**
     * 删除文件
     *
     * @param filePath
     * @param fileName
     */
    public static Boolean del(String filePath, String fileName) {
        File file = new File(filePath.concat(fileName));
        if (file.exists()) return file.delete();
        return Boolean.FALSE;
    }

    /**
     * 获取文件流
     *
     * @param filePath
     * @param fileName
     * @return
     */
    public static byte[] getFileByteArray(String filePath, String fileName) {
        byte[] buffer = null;
        try {
            File file = new File(filePath, fileName);
            FileInputStream fis = new FileInputStream(file);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] b = new byte[1024 * 4];
            int n;
            while ((n = fis.read(b)) != -1) {
                bos.write(b, 0, n);
            }
            buffer = bos.toByteArray();
            fis.close();
            bos.close();
        } catch (Exception e) {
            log.error("获取文件流异常，函数名称：getFile，fileName：{},filePath：{}，异常原因：", fileName, filePath, e);
        }
        return buffer;
    }

}
