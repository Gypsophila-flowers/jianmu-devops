// @ts-expect-error good-listener has no type definitions
import _listen from 'good-listener';
import AnsiUp from 'ansi_up';

/** 日志组件最大显示行数，超出部分通过下载查看 */
export const MAX_SIZE = 3000;

/** 下载日志内容的函数类型 */
export type DownloadFnType = () => Promise<string>;
/** 日志内容回调函数类型，用于通知组件更新视图 */
export type CallBackFnType = (data: string[], startLine?: number) => void;
/** 检查是否启用自动滚动的函数类型 */
export type CheckAutoScrollFnType = () => boolean;
/** 处理自动滚动的函数类型 */
export type HandleAutoScrollFnType = (scrollFlag: boolean) => void;

/**
 * 日志查看器类
 * 支持两种日志加载模式：
 * 1. SSE模式：通过Server-Sent Events实时流式加载日志
 * 2. 静态模式：直接显示已有的日志文本
 * 提供自动滚动、行号计算、日志下载和复制等功能
 */
export default class LogViewer {
  /** 日志容器DOM元素 */
  private readonly el: HTMLElement;
  /** 日志文件名（用于下载） */
  private readonly filename: string;
  /** 日志内容或SSE URL */
  private readonly value: string;
  /** 是否使用SSE模式 */
  private readonly isSse: boolean;
  /** 下载完整日志的函数 */
  private readonly downloadFn?: DownloadFnType;
  /** 虚拟隐藏div，用于计算行号宽度 */
  private readonly virtualNoDiv: HTMLDivElement;
  /** 当前渲染的日志行号 */
  private line: number;
  /** 已接收的日志行号列表（SSE模式） */
  private readonly lines: number[];
  /** SSE连接对象 */
  private readonly eventSource: any;
  /** 日志内容更新回调 */
  private readonly callbackFn: CallBackFnType;
  /** 检查是否自动滚动的函数 */
  private readonly checkAutoScrollFn: CheckAutoScrollFnType;
  /** DOM变动观察器，用于自动滚动 */
  private readonly mutationObserver: MutationObserver;
  /** 处理自动滚动的函数 */
  private readonly handleAutoScrollFn: HandleAutoScrollFnType;
  /** 滚动事件监听器 */
  private readonly listenScroll: any;
  /** 日志推送定时器（SSE模式） */
  private readonly logInterval: any;
  /** 累积的日志数据（SSE模式） */
  private allData: string[];

  /**
   * 构造日志查看器实例
   * @param el 日志容器DOM元素
   * @param filename 日志文件名
   * @param value 日志文本内容（静态模式）
   * @param url SSE日志URL（SSE模式）
   * @param downloadFn 下载完整日志的函数
   * @param callbackFn 日志内容更新回调函数
   * @param checkAutoScrollFn 检查是否启用自动滚动的函数
   * @param handleAutoScrollFn 处理自动滚动的函数
   */
  constructor(
    el: HTMLElement,
    filename: string,
    value: string,
    url: string,
    downloadFn: DownloadFnType | undefined,
    callbackFn: CallBackFnType,
    checkAutoScrollFn: CheckAutoScrollFnType,
    handleAutoScrollFn: HandleAutoScrollFnType,
  ) {
    this.el = el;
    this.filename = filename;
    this.value = url || value;
    this.isSse = !!url;
    this.downloadFn = downloadFn;

    this.virtualNoDiv = document.createElement('div');
    this.virtualNoDiv.style.position = 'fixed';
    this.virtualNoDiv.style.left = '-1000px';
    this.virtualNoDiv.style.top = '-1000px';
    this.virtualNoDiv.style.margin = '0px';
    this.virtualNoDiv.style.padding = '0px';
    this.virtualNoDiv.style.borderWidth = '0px';
    this.virtualNoDiv.style.height = '0px';
    this.virtualNoDiv.style.visibility = 'hidden';

    this.line = 0;
    this.lines = [];
    this.callbackFn = callbackFn;
    this.checkAutoScrollFn = checkAutoScrollFn;

    // 监听元素变化滚动
    this.mutationObserver = new MutationObserver(() => {
      if (!this.checkAutoScrollFn()) {
        return;
      }
      const contentEl = this.el.lastElementChild as HTMLElement;
      contentEl.scrollTop = contentEl.scrollHeight;
    });
    this.mutationObserver.observe(this.el, {
      // 子节点变动(新增、删除、更改)
      childList: true,
      // 属性变动
      attributes: true,
      // 节点内容或节点文本变动
      characterData: true,
      // 是否将观察器应用于该节点的所有后代节点
      subtree: true,
    });

    this.handleAutoScrollFn = handleAutoScrollFn;

    this.listenScroll = _listen(this.el.lastElementChild, 'scroll', () => {
      this.handleAutoScrollFn(
        this.el.lastElementChild!.scrollHeight - this.el.lastElementChild!.scrollTop <=
          this.el.lastElementChild!.clientHeight,
      );
    });

    if (this.isSse) {
      // sse
      this.eventSource = new EventSource(this.value + MAX_SIZE, { withCredentials: true });
      this.logInterval = setInterval(() => {
        this.callbackFn(this.allData, this.line);
        this.allData = [];
      }, 500);
    }

    this.allData = [];
  }

  /**
   * 检查url或value
   * @param url
   * @param value
   */
  checkValue(url: string, value: string): boolean {
    if (this.isSse) {
      return this.value === url;
    } else {
      return this.value === value;
    }
  }

  /**
   * 销毁
   */
  destroy(): void {
    this.mutationObserver.disconnect();
    if (this.isSse) {
      this.eventSource.close();
      clearInterval(this.logInterval);
    }
    this.listenScroll.destroy();
  }

  /**
   * 监听变化调用日志
   * @param data
   */
  listen(data: string[]): void {
    this.el.lastElementChild?.appendChild(this.virtualNoDiv);
    if (this.isSse) {
      this.eventSource.onmessage = async (e: any) => {
        this.lines.push(Number(e.lastEventId));
        this.allData.push(e.data && new AnsiUp().ansi_to_html(e.data));
        if (this.line === 0) {
          this.line = this.lines[0];
        }
      };
      this.eventSource.onerror = (e: any) => {
        if (e.currentTarget.readyState === 0) {
          console.log('服务端已断开连接，禁止尝试重连');
          this.eventSource.close();
          return;
        }
        console.error(e);
      };
      return;
    }
    data = this.value.split(/\r?\n/);
    this.callbackFn(data);
  }

  /**
   * 计算line宽度
   * @param logLines
   */
  calculateTempNoWidth(logLines: number): number {
    this.virtualNoDiv.innerHTML = logLines + '';

    return this.virtualNoDiv.clientWidth + 25;
  }

  /**
   * 下载
   */
  async downLoad(): Promise<void> {
    try {
      const log = this.downloadFn && this.isSse ? await this.downloadFn() : this.value;
      const blob = new Blob([log]);
      const url = window.URL.createObjectURL(blob);

      const a = document.createElement('a');
      a.href = url;
      a.download = this.filename;
      a.click();

      // 释放url
      window.URL.revokeObjectURL(url);
    } catch (err) {
      console.warn(err.message);
    }
  }

  /**
   * 复制
   * @param data
   * @param moreLog
   */
  copy(data: string[], moreLog: boolean): string[] | string {
    if (moreLog) {
      return data.join('\n');
    }
    if (this.isSse || this.downloadFn) {
      return data.join('\n');
    }
    return this.value;
  }
}
