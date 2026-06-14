/**
 * 动态构建OAuth2回调重定向URI
 * 根据当前页面的协议和主机名动态生成redirectUri
 * @param gitRepo 可选，Git仓库名称，用于Git仓库关联场景
 * @param gitRepoOwner 可选，Git仓库拥有者，用于Git仓库关联场景
 * @returns 返回完整的回调URL，如果传入了gitRepo和gitRepoOwner则会附带相关查询参数
 */
export function getRedirectUri(gitRepo?: string, gitRepoOwner?: string) {
  if (gitRepo && gitRepoOwner) {
    return `${location.protocol}//${location.host}/login?gitRepo=${encodeURIComponent(
      gitRepo,
    )}&gitRepoOwner=${encodeURIComponent(gitRepoOwner)}`;
  }
  return `${location.protocol}//${location.host}/login`;
}
