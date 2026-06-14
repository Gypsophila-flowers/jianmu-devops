package dev.jianmu.el;


import dev.jianmu.workflow.el.ElVariable;

/**
 * 测试用样例对象，用于验证表达式引擎对对象属性访问和方法调用的反射支持。
 * <p>
 * 实现了 {@link ElVariable} 接口，包含 name（字符串）和 age（整数）两个属性，
 * 用于在单元测试中作为变量传入求值上下文，测试通过表达式访问对象字段的能力。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-02-21 11:01
 */
public class SampleObj implements ElVariable {
    /** 对象名称 */
    private String name;
    /** 对象年龄 */
    private int age;

    /**
     * 构造方法，初始化样例对象的名称和年龄。
     *
     * @param name 名称
     * @param age  年龄
     */
    public SampleObj(String name, int age) {
        this.name = name;
        this.age = age;
    }

    /**
     * 获取对象名称。
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置对象名称。
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取对象年龄。
     * @return 年龄
     */
    public int getAge() {
        return age;
    }

    /**
     * 设置对象年龄。
     * @param age 年龄
     */
    public void setAge(int age) {
        this.age = age;
    }
}
