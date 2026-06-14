import { useI18n } from 'vue-i18n';
import { globalT } from '@/locales';

/**
 * 国际化组合式函数
 * 封装vue-i18n的useI18n，提供语言切换和翻译能力
 * @returns 返回包含翻译函数t、当前语言locale、语言切换方法handleLocaleChange的对象
 */
export function useLocale() {
  const { locale, t } = useI18n();

  /**
   * 切换当前语言
   * 同时将语言选择持久化到localStorage中
   * @param lang 目标语言标识（如 'zh'、'en'）
   */
  const handleLocaleChange = (lang: string) => {
    locale.value = lang;
    localStorage.setItem('JianmuLang', lang);
  };

  return {
    t,
    locale,
    handleLocaleChange,
  };
}
export { globalT };
