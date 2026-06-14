package dev.jianmu.application.util;

import dev.jianmu.application.exception.DslException;
import lombok.Getter;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.DuplicateKeyException;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * DSL工具类
 * <p>
 * 属于application模块util包，提供DSL文本的比较和解析工具方法。
 * 核心功能包括：比较两份DSL文本的差异、检测raw-data字段是否存在。
 * </p>
 *
 * @author Daihw
 */
public class DslUtil {
    /** YAML解析器（禁止重复键） */
    private static final Yaml yaml;

    static {
        LoaderOptions loaderOptions = new LoaderOptions();
        loaderOptions.setAllowDuplicateKeys(false);
        yaml = new Yaml(loaderOptions);
    }

    /**
     * 比较两份DSL文本的差异
     *
     * @param dslText1 第一份DSL文本
     * @param dslText2 第二份DSL文本
     * @return 差异比较结果
     * @throws DslException 当DSL解析出现重复键时抛出
     */
    public static Diff diff(String dslText1, String dslText2) {
        try {
            var o1 = yaml.load(dslText1);
            var o2 = yaml.load(dslText2);
            var diff = new Diff();
            diff.o1HasRawData = containsRawData(o1);
            diff.o2HasRawData = containsRawData(o2);
            diff.diff = compare(o1, o2);
            return diff;
        } catch (DuplicateKeyException e) {
            throw new DslException("DSL解析异常: " + e.getMessage());
        }
    }

    /**
     * 检测对象是否包含raw-data字段
     *
     * @param o 待检测对象
     * @return 是否包含raw-data字段
     */
    private static boolean containsRawData(Object o) {
        if (o == null) {
            return false;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        return ((Map<?, ?>) o).containsKey("raw-data");
    }

    /**
     * 递归比较两个对象是否相等
     * <p>
     * 支持Map、List和普通对象的比较，忽略raw-data字段
     * </p>
     *
     * @param o1 第一个对象
     * @param o2 第二个对象
     * @return 是否相等
     */
    private static boolean compare(Object o1, Object o2) {
        if (o1 == null || o2 == null) {
            return Objects.equals(o1, o2);
        }
        if (o1.getClass() != o2.getClass()) {
            // 类型不同时返回false
            return false;
        }
        if (o1 instanceof List) {
            // 比较集合是否相等
            if (((List<?>) o1).size() != ((List<?>) o2).size()) {
                return false;
            }
            for (int i = 0; i < ((List<?>) o1).size(); i++) {
                if (!compare(((List<?>) o1).get(i), ((List<?>) o2).get(i))) {
                    return false;
                }
            }
        }
        if (o1 instanceof Map) {
            var map1 = ((Map<String, ?>) o1);
            var map2 = ((Map<String, ?>) o2);
            // 不比较raw-data
            map1.remove("raw-data");
            map2.remove("raw-data");
            if (map1.size() != map2.size()) {
                return false;
            }
            for (Object key : map1.keySet()) {
                if (!compare(map1.get(key.toString()), map2.get(key.toString()))) {
                    return false;
                }
            }
        }
        return Objects.equals(o1, o2);
    }

    /**
     * DSL差异比较结果
     * <p>
     * 包含两份DSL是否有差异，以及各自是否包含raw-data字段
     * </p>
     */
    @Getter
    public static class Diff {
        /** 两份DSL是否存在差异 */
        private boolean diff;
        /** 第一份DSL是否包含raw-data */
        private boolean o1HasRawData;
        /** 第二份DSL是否包含raw-data */
        private boolean o2HasRawData;
    }
}
