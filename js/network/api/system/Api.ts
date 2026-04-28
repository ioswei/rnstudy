export const Host = {
  dev: "https://mobile.api.dev.sisyphe.tech",
  test: "https://mobile.api.test.sisyphe.tech",
  preprod: "https://mobile.api.preprod.sisyphe.tech",
  prd: "https://mobile.api.sisyphe.cn",
};

/**
 * 网络请求 path
 */
const Api = {
  /**
   * 检查更新
   */
  checkVersion:
    Host.dev +
    "/app-application-common-api-v2/anonymous/common/app-version/latest-version",

  /**
   * 积分商品列表
   */
  getIntegralProductList:
    Host.dev + "/app-application-mall-api-v2/integral/search-integral-product",

  /**
   * 我的页面统计信息
   */
  mineStatistics: "/app-application-common-api-v2/mine/statistics",

  /**
   * 我的页面-用户权益包信息
   */
  getRightsInfo: "/app-application-common-api-v2/user/get-user-rights-info",
};

export default Api;
