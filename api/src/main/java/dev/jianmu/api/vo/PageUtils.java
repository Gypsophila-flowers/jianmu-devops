package dev.jianmu.api.vo;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;

/**
 * 分页工具类
 * <p>
 * 属于api模块vo包，提供PageInfo对象之间的类型转换工具方法，
 * 用于将领域层分页对象转换为视图层分页对象，保留分页元数据但替换数据列表。
 * </p>
 *
 * @author Ethan Liu
 */
public class PageUtils {
    /**
     * 将领域层PageInfo转换为视图层PageInfo，保留分页元数据
     *
     * @param pageInfoPo 领域层分页信息
     * @param <P>        领域对象类型
     * @param <V>        视图对象类型
     * @return 视图层分页信息（不含列表数据，需手动设置）
     */
    public static <P, V> PageInfo<V> pageInfo2PageInfoVo(PageInfo<P> pageInfoPo) {
        Page<V> page = new Page<>(pageInfoPo.getPageNum(), pageInfoPo.getPageSize());
        page.setTotal(pageInfoPo.getTotal());
        return new PageInfo<>(page);
    }
}
