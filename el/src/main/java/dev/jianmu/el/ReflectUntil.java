package dev.jianmu.el;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 反射工具类，属于 el 模块。
 * <p>
 * 为表达式引擎提供反射调用能力，核心功能包括：
 * 获取对象字段值、方法调用（支持参数类型自动转换）、方法匹配（支持继承和重载）、
 * 类型兼容性判断（含自动装箱/拆箱）、基本类型与包装类型的互转，以及获取类的所有父类。
 * </p>
 *
 * @author Ethan Liu
 */
public class ReflectUntil {

    /** 类型转换优先级列表，定义了BigDecimal参数向其他数值类型转换的尝试顺序 */
    private static final List<Class<?>> convertPriority = new ArrayList<>();
    static {
        convertPriority.add(Integer.class);
        convertPriority.add(Long.class);
        convertPriority.add(Float.class);
        convertPriority.add(Double.class);
    }

    /** 基本类型到包装类型的映射表，用于自动装箱操作 */
    private static final Map<Class<?>, Class<?>> primitiveWrapperMap = new HashMap<>();

    static {
        primitiveWrapperMap.put(Boolean.TYPE, Boolean.class);
        primitiveWrapperMap.put(Byte.TYPE, Byte.class);
        primitiveWrapperMap.put(Character.TYPE, Character.class);
        primitiveWrapperMap.put(Short.TYPE, Short.class);
        primitiveWrapperMap.put(Integer.TYPE, Integer.class);
        primitiveWrapperMap.put(Long.TYPE, Long.class);
        primitiveWrapperMap.put(Double.TYPE, Double.class);
        primitiveWrapperMap.put(Float.TYPE, Float.class);
        primitiveWrapperMap.put(Void.TYPE, Void.TYPE);
    }

    /** 包装类型到基本类型的映射表，用于自动拆箱操作 */
    private static final Map<Class<?>, Class<?>> wrapperPrimitiveMap = new HashMap<>();

    static {
        for (final Map.Entry<Class<?>, Class<?>> entry : primitiveWrapperMap.entrySet()) {
            final Class<?> primitiveClass = entry.getKey();
            final Class<?> wrapperClass = entry.getValue();
            if (!primitiveClass.equals(wrapperClass)) {
                wrapperPrimitiveMap.put(wrapperClass, primitiveClass);
            }
        }
    }

    /**
     * 通过反射获取对象的指定字段值。
     *
     * @param obj       目标对象
     * @param fieldName 字段名
     * @return 字段值，若字段不存在或访问失败则返回null
     */
    public static Object getFieldValue(Object obj, String fieldName) {
        try {
            Class<?> clazz = obj.getClass();
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 通过反射调用对象的指定方法，支持参数类型自动转换。
     * <p>
     * 当参数类型不直接匹配时，会按照 Integer、Long、Float、Double 的优先级顺序，
     * 将 BigDecimal 类型的参数逐一尝试转换为对应类型，以寻找匹配的方法。
     * </p>
     *
     * @param target 目标对象
     * @param name   方法名
     * @param args   方法参数列表
     * @return 方法调用的返回值
     * @throws RuntimeException 当找不到匹配的方法时抛出
     */
    public static Object invokeMethod(final Object target, final String name, List<Object> args) {
        Class<?> clazz = target.getClass();

        // 参数类型匹配BigDecimal的情况
        Class<?>[] argTypes = ReflectUntil.getArgsType(args.toArray());
        Method method = ReflectUntil.getMatchingMethod(clazz, name, argTypes);
        if (null != method) {
            return invokeMethod(method, target, args.toArray());
        }
        // 参数类型不匹配的情况，按照convertPriority里定义的顺序进行转换
        for (final Class<?> cls : convertPriority) {
            for (int i = 0; i < args.size(); i++) {
                Object a = args.get(i);
                List<Object> newArgs = new ArrayList<>(args);
                if (a instanceof BigDecimal && cls.equals(Integer.class)) {
                    Integer newObj = ((BigDecimal) a).intValue();
                    newArgs.set(i, newObj);
                }
                if (a instanceof BigDecimal && cls.equals(Long.class)) {
                    Long newObj = ((BigDecimal) a).longValue();
                    newArgs.set(i, newObj);
                }
                if (a instanceof BigDecimal && cls.equals(Float.class)) {
                    Float newObj = ((BigDecimal) a).floatValue();
                    newArgs.set(i, newObj);
                }
                if (a instanceof BigDecimal && cls.equals(Double.class)) {
                    Double newObj = ((BigDecimal) a).doubleValue();
                    newArgs.set(i, newObj);
                }
                // 尝试用转换后的类型获取method
                argTypes = ReflectUntil.getArgsType(newArgs.toArray());
                method = ReflectUntil.getMatchingMethod(clazz, name, argTypes);
                if (null != method) {
                    return invokeMethod(method, target, newArgs.toArray());
                }
            }
        }
        throw new RuntimeException("对象: " + target + " 不支持方法： " + name);
    }

    /**
     * 通过反射调用指定方法。
     *
     * @param method 要调用的方法
     * @param target 目标对象
     * @param args   方法参数
     * @return 方法调用的返回值，若调用失败则返回null
     */
    public static Object invokeMethod(Method method, Object target, Object... args) {
        try {
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (InvocationTargetException | IllegalAccessException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 在指定类中查找与给定方法名和参数类型最匹配的方法。
     * <p>
     * 查找策略：先精确匹配参数类型，若无精确匹配则按类型距离选择最接近的兼容方法。
     * 支持在当前类及其所有父类中查找。
     * </p>
     *
     * @param clazz      目标类
     * @param name       方法名
     * @param paramTypes 参数类型数组
     * @return 匹配的方法，若未找到则返回null
     * @throws RuntimeException 当存在多个同距离的候选方法时抛出
     */
    public static Method getMatchingMethod(final Class<?> clazz, final String name,
                                           final Class<?>... paramTypes) {
        final List<Method> methods = Arrays.stream(clazz.getDeclaredMethods())
                .filter(method -> method.getName().equals(name))
                .collect(Collectors.toList());
        getAllSuperclasses(clazz).stream()
                .map(Class::getDeclaredMethods)
                .flatMap(Arrays::stream)
                .filter(method -> method.getName().equals(name))
                .forEach(methods::add);
        for (final Method method : methods) {
            if (Arrays.deepEquals(method.getParameterTypes(), paramTypes)) {
                return method;
            }
        }

        final TreeMap<Integer, List<Method>> candidates = new TreeMap<>();

        methods.stream()
                .filter(method -> isAssignable(paramTypes, method.getParameterTypes(), true))
                .forEach(method -> {
                    final int distance = distance(paramTypes, method.getParameterTypes());
                    final List<Method> candidatesAtDistance = candidates.computeIfAbsent(distance, k -> new ArrayList<>());
                    candidatesAtDistance.add(method);
                });
        if (candidates.isEmpty()) {
            return null;
        }

        final List<Method> bestCandidates = candidates.values().iterator().next();
        if (bestCandidates.size() == 1) {
            return bestCandidates.get(0);
        }
        throw new RuntimeException("类: " + clazz.getSimpleName() + " 找不到方法： " + name);
    }

    /**
     * 计算两组类型之间的类型距离，用于方法匹配时选择最接近的兼容方法。
     * <p>
     * 距离计算规则：若源类型与目标类型相同则距离为0；若需要自动装箱/拆箱才能赋值则距离加1；
     * 若需要继承关系才能赋值则距离加2。不可赋值时返回-1。
     * </p>
     *
     * @param fromClassArray 源类型数组
     * @param toClassArray   目标类型数组
     * @return 类型距离值，不可赋值时返回-1
     */
    private static int distance(final Class<?>[] fromClassArray, final Class<?>[] toClassArray) {
        int answer = 0;

        if (!isAssignable(fromClassArray, toClassArray, true)) {
            return -1;
        }
        for (int offset = 0; offset < fromClassArray.length; offset++) {
            // Note InheritanceUtils.distance() uses different scoring system.
            final Class<?> aClass = fromClassArray[offset];
            final Class<?> toClass = toClassArray[offset];
            if (aClass == null || aClass.equals(toClass)) {
                continue;
            } else if (isAssignable(aClass, toClass, true)
                    && !isAssignable(aClass, toClass, false)) {
                answer++;
            } else {
                answer = answer + 2;
            }
        }

        return answer;
    }

    /**
     * 判断一组类型是否可以赋值给另一组类型。
     *
     * @param classArray   源类型数组
     * @param toClassArray 目标类型数组
     * @param autoboxing   是否启用自动装箱/拆箱
     * @return 若所有源类型均可赋值给对应的目标类型则返回true，否则返回false
     */
    public static boolean isAssignable(Class<?>[] classArray, Class<?>[] toClassArray, final boolean autoboxing) {
        if (!(Array.getLength(classArray) == Array.getLength(toClassArray))) {
            return false;
        }
        if (classArray == null) {
            classArray = new Class[0];
        }
        if (toClassArray == null) {
            toClassArray = new Class[0];
        }
        for (int i = 0; i < classArray.length; i++) {
            if (!isAssignable(classArray[i], toClassArray[i], autoboxing)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断一个类型是否可以赋值给另一个类型。
     * <p>
     * 支持自动装箱/拆箱、基本类型的宽化转换，以及引用类型的继承关系判断。
     * </p>
     *
     * @param cls       源类型，可为null（null可赋值给非基本类型）
     * @param toClass   目标类型
     * @param autoboxing 是否启用自动装箱/拆箱
     * @return 若源类型可赋值给目标类型则返回true，否则返回false
     */
    public static boolean isAssignable(Class<?> cls, final Class<?> toClass, final boolean autoboxing) {
        if (toClass == null) {
            return false;
        }
        // have to check for null, as isAssignableFrom doesn't
        if (cls == null) {
            return !toClass.isPrimitive();
        }
        if (autoboxing) {
            // 包装类和基本类型转换判断
            if (cls.isPrimitive() && !toClass.isPrimitive()) {
                cls = primitiveToWrapper(cls);
                if (cls == null) {
                    return false;
                }
            }
            if (toClass.isPrimitive() && !cls.isPrimitive()) {
                cls = wrapperToPrimitive(cls);
                if (cls == null) {
                    return false;
                }
            }
        }
        // 类型是否相等判断
        if (cls.equals(toClass)) {
            return true;
        }
        // 如果都是原始类型，类型兼容判断
        if (cls.isPrimitive()) {
            if (!toClass.isPrimitive()) {
                return false;
            }
            if (Integer.TYPE.equals(cls)) {
                return Long.TYPE.equals(toClass)
                        || Float.TYPE.equals(toClass)
                        || Double.TYPE.equals(toClass);
            }
            if (Long.TYPE.equals(cls)) {
                return Float.TYPE.equals(toClass)
                        || Double.TYPE.equals(toClass);
            }
            if (Boolean.TYPE.equals(cls)) {
                return false;
            }
            if (Double.TYPE.equals(cls)) {
                return false;
            }
            if (Float.TYPE.equals(cls)) {
                return Double.TYPE.equals(toClass);
            }
            if (Character.TYPE.equals(cls)) {
                return Integer.TYPE.equals(toClass)
                        || Long.TYPE.equals(toClass)
                        || Float.TYPE.equals(toClass)
                        || Double.TYPE.equals(toClass);
            }
            if (Short.TYPE.equals(cls)) {
                return Integer.TYPE.equals(toClass)
                        || Long.TYPE.equals(toClass)
                        || Float.TYPE.equals(toClass)
                        || Double.TYPE.equals(toClass);
            }
            if (Byte.TYPE.equals(cls)) {
                return Short.TYPE.equals(toClass)
                        || Integer.TYPE.equals(toClass)
                        || Long.TYPE.equals(toClass)
                        || Float.TYPE.equals(toClass)
                        || Double.TYPE.equals(toClass);
            }
            // should never get here
            return false;
        }
        return toClass.isAssignableFrom(cls);
    }

    /**
     * 将基本类型转换为对应的包装类型。
     *
     * @param cls 基本类型的Class对象
     * @return 对应的包装类型Class对象，若输入不是基本类型则原样返回
     */
    public static Class<?> primitiveToWrapper(final Class<?> cls) {
        Class<?> convertedClass = cls;
        if (cls != null && cls.isPrimitive()) {
            convertedClass = primitiveWrapperMap.get(cls);
        }
        return convertedClass;
    }

    /**
     * 将包装类型转换为对应的基本类型。
     *
     * @param cls 包装类型的Class对象
     * @return 对应的基本类型Class对象，若输入不是包装类型则返回null
     */
    public static Class<?> wrapperToPrimitive(final Class<?> cls) {
        return wrapperPrimitiveMap.get(cls);
    }

    /**
     * 获取指定类的所有父类，按继承层级从直接父类到Object类排列。
     *
     * @param clazz 目标类
     * @return 父类列表，若输入为null则返回null
     */
    public static List<Class<?>> getAllSuperclasses(final Class<?> clazz) {
        if (clazz == null) {
            return null;
        }
        final List<Class<?>> classes = new ArrayList<>();
        Class<?> superclass = clazz.getSuperclass();
        while (superclass != null) {
            classes.add(superclass);
            superclass = superclass.getSuperclass();
        }
        return classes;
    }

    /**
     * 获取参数数组中各参数的运行时类型。若参数为null，则类型视为Object.class。
     *
     * @param args 参数数组
     * @return 参数类型数组
     */
    public static Class<?>[] getArgsType(Object... args) {
        Class<?>[] types = new Class[args.length];
        int i = 0;
        for (Object arg : args)
            types[i++] = (null == arg) ? Object.class : arg.getClass();
        return types;
    }
}
