/**
 * React Native 跳转 Native 路由类
 */
import { NativeModules } from 'react-native';

const { FunctionModule } = NativeModules;

type Callback = (result: string) => void;

interface FunctionInterface {

    /**
     * 获取 Native 端版本号
     * @param callback
     */
    getVersion(callback: Callback): void;

    /**
     * 获取 Native 端保存的H5地址
     * @param protocolType
     * @param callback
     */
    getH5Protocol(protocolType: string, callback: Callback): void;

    /**
     * 调用拨打电话
     * @param phoneNumber 电话号码
     */
    call(phoneNumber: string): void;

    /**
     * 地址数据保存
     */
    addAddressSave(name: string, phoneNum: string, area: string, detailArea: string, isChoose: boolean): void;

    /**
     * 打开手机区弹出框
     * areaCode 手机区域
     */
    openAreaPhoneDialog(areaCode: string, callback: Callback): void;

    /**
     * 打开地区选择
     */
    openAreaDialog(callback: Callback): void;

    /**
     * 账号安全页面点击绑定微信
     */
    accountSecurityBindWeChat(callback: Callback): void;

    /**
     * 账号安全页面点击绑定苹果页面（安卓不用接入）
     */
    accountSecurityBindApple(callback: Callback): void;

    /**
     * 账号安全页面点击注销账号
     */
    cancelAccount(): void;

    /**
     * 账号安全页面获取数据，返回数据格式如下：
     * "phone": String,
     * "passwordState": Bool,
     * "realNameAuthenticationState": String,例如(+86 178****223)
     * "weChat": Bool,
     * "apple": Bool
     */
    getAccountSecurityData(callback: Callback): void;

    /**
     * 从 Native 端获取参数加密
     * @param params 请求参数
     * @param environment 包环境（DEBUG， RELEASE）
     * @param bodyType 请求类型（REQUEST_BODY， URL_QUERY）
     * @param callback
     */
    salt(params: Object | string, environment: string, bodyType: string, callback: Callback): void;

    /**
     * 打开 Native 端检查更新弹窗
     * @param params
     */
    openUpdateDialog(params: string): void;

    /**
     * 获取用户 token
     * @return callback token
     */
    getUserToken(callback: Callback): void;

    /**x
     * 获取请求地址
     */
    getRequestUrlString(callback: Callback): void;

    /**
     * 获取用户信息
     * @return callback 用户信息
     */
    getUserInfo(callback: Callback): void;

    /**
     * 退出登录
     */
    logout(callback: Callback): void;

    /**
     * 存储数据到本地
     */
    setStorage(key: string, value: string): void;

    /**
     * 获取本地存储
     */
    getStorage(key: string, callback: Callback): void;

    /**
     * 获取当前环境API host地址。同步方法。
     */
    getAPIHost(): string;

    /**
     * 获取当前环境H5 API host地址。同步方法。
     */
    getWebAPIHost(): string;
    /**
     * 跳转我的卡包，支持实名认证
     */
    jumpMyCardbag(): void;
}

export default FunctionModule as FunctionInterface;
