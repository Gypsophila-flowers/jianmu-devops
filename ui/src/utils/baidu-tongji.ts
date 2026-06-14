/**
 * 百度统计脚本注入
 * 当环境变量VITE_BAIDU_TONGJI_ID存在时，动态创建script标签
 * 将百度统计的hm.js脚本注入到页面head中，实现页面访问数据追踪
 */
if (import.meta.env.VITE_BAIDU_TONGJI_ID) {
  console.debug('Baidu tongji installed');
  (function () {
    const hm = document.createElement('script');
    hm.src = `https://hm.baidu.com/hm.js?${import.meta.env.VITE_BAIDU_TONGJI_ID}`;
    const s = document.getElementsByTagName('script')[0];
    // @ts-expect-error parentNode may be null
    s.parentNode.insertBefore(hm, s);
  })();
}
