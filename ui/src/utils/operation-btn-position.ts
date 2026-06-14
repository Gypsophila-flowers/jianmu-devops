/**
 * 操作按钮定位工具
 * 用于动态计算并适配页面中class为'right-top-btn'的按钮的水平位置
 * 使其相对于平台主内容区（#platform-main）右侧对齐
 */

/** 缓存按钮初始right值，避免重复读取样式 */
let initialRightValue: number;

/**
 * 适配按钮的水平位置
 * 根据平台主内容区的offsetLeft和按钮的初始right值，重新计算按钮的实际right定位
 * @param platformMain 平台主内容区的DOM元素
 * @param rightTopBtn 需要适配位置的按钮DOM元素
 */
function adaptPosition(platformMain: HTMLElement, rightTopBtn: HTMLElement) {
  if (!initialRightValue) {
    let temp: string;

    // @ts-expect-error currentStyle is IE-specific
    if (rightTopBtn.currentStyle) {
      // @ts-expect-error currentStyle is IE-specific
      temp = rightTopBtn.currentStyle['right'];
    } else {
      // @ts-expect-error getComputedStyle second param can be null
      temp = getComputedStyle(rightTopBtn, null)['right'];
    }
    initialRightValue = +temp.substring(0, temp.indexOf('px'));
  }

  rightTopBtn.style.right = platformMain.offsetLeft + initialRightValue + 'px';
  rightTopBtn.style.display = 'block';
}

/**
 * 定时轮询检测器
 * 每100ms检查页面中是否存在未初始化位置的right-top-btn按钮
 * 若存在且尚未设置right样式，则自动调用adaptPosition进行位置适配
 */
// 检测按钮是否存在，若存在，且未设置right时，初始化
setInterval(() => {
  const rightTopBtns = document.getElementsByClassName('right-top-btn');

  if (rightTopBtns.length === 0) {
    return;
  }

  const platformMain = document.getElementById('platform-main');

  if (!platformMain) {
    return;
  }

  for (let i = 0; i < rightTopBtns.length; i++) {
    const rightTopBtn = rightTopBtns[i] as HTMLElement;

    if (rightTopBtn.style.right) {
      continue;
    }

    adaptPosition(platformMain as HTMLElement, rightTopBtns[i] as HTMLElement);
  }
}, 100);

/**
 * 窗口resize事件监听器（IIFE自执行）
 * 在窗口尺寸变化时，重新计算所有right-top-btn按钮的位置
 * 保证在不同屏幕宽度下按钮位置始终正确
 */
(function () {
  const curOnresize = window.onresize;

  // 全局注册
  window.onresize = function (evt: UIEvent) {
    if (curOnresize) {
      // @ts-expect-error curOnresize may be a handler or null
      curOnresize(evt);
    }

    const rightTopBtns = document.getElementsByClassName('right-top-btn');

    if (rightTopBtns.length === 0) {
      return;
    }

    const platformMain = document.getElementById('platform-main');

    if (!platformMain) {
      return;
    }

    for (let i = 0; i < rightTopBtns.length; i++) {
      adaptPosition(platformMain as HTMLElement, rightTopBtns[i] as HTMLElement);
    }
  };
})();
