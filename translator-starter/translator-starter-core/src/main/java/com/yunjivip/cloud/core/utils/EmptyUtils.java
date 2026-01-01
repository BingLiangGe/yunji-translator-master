package com.yunjivip.cloud.core.utils;

import cn.hutool.core.collection.IterUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 判空
 */
public class EmptyUtils {
    public static boolean isEmpty(String str) {
        if (str == null || ("".equals(str)) || ("".equals(str.trim())) || ("null".equalsIgnoreCase(str))) {
            return true;
        }
        return false;
    }

    public static boolean isEmpty(Object obj) {
        if (null == obj  || ("".equals(obj))) {
            return true;
        } else if (obj instanceof String) {
            return isEmpty(String.valueOf(obj));
        } else if (obj instanceof CharSequence) {
            return StrUtil.isEmpty((CharSequence)obj);
        } else if (obj instanceof Map) {
            return MapUtil.isEmpty((Map)obj);
        } else if (obj instanceof Iterable) {
            return IterUtil.isEmpty((Iterable)obj);
        } else if (obj instanceof Iterator) {
            return IterUtil.isEmpty((Iterator)obj);
        } else {
            return ArrayUtil.isArray(obj) ? ArrayUtil.isEmpty(obj) : false;
        }
    }

    public static boolean isNotEmpty(Object obj) {
        if (isEmpty(obj)) {
            return false;
        }
        return true;
    }

    public static boolean isEmpty(List<Object> objList) {
        if (objList == null || ("".equals(objList)) || objList.size() <= 0) {
            return true;
        }
        return false;
    }

    public static boolean isEmpty(Object[] objArr) {
        if (objArr == null || ("".equals(objArr)) || objArr.length == 0) {
            return true;
        }
        return false;
    }

    public static boolean isNotEmpty(String str) {
        if (str == null || ("".equals(str)) || ("".equals(str.trim())) || ("null".equalsIgnoreCase(str))) {
            return false;
        }
        return true;
    }

    /**
     * 判断所有对象 非空
     *
     * @param objects 多个对象  可变长字符串
     * @return 所有元素非空返回true 反之false
     */
    public static boolean allNotEmpty(Object... objects) {
        if (objects == null || objects.length == 0) {
            return false;
        }
        for (Object obj : objects) {
            if (isEmpty(obj)) {
                return false;
            }
        }
        return true;
    }

    public static boolean isNumeric1(String str) {
        Pattern pattern = Pattern.compile("[0-9]*");
        return pattern.matcher(str).matches();
    }

    /**
     * 判断空集合
     *
     * @param collection 集合对象
     * @return 判断结果
     */
    public static boolean isEmptyCollection(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * 判断空集合是否非空
     * @param collection 集合对象
     * @return 判断结果
     */
    public static boolean isNotEmptyCollection(Collection<?> collection) {
        return !EmptyUtils.isEmptyCollection(collection);
    }
}