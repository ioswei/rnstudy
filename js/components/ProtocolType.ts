/**
 * Native 端常用的 H5 地址枚举
 */
enum ProtocolType {
    /**
     * 用户协议
     */
    UserProtocol = 'UserProtocol',
    /**
     * 隐私政策
     */
    UserPrivacy = 'UserPrivacy',
    /**
     * 第三方共享清单
     */
    ThirdSdk = 'ThirdSdk',

    /**
     * 收集个人信息清单
     */
    PersonSdk = 'PersonSdk',

    /**
     * 注销须知
     */
    LogoutProtocol = 'LogoutProtocol',

    /**
     * 社区公约
     */
    Community = 'Community',

    /**
     * 常见问题
     */
    AskQuestion = 'AskQuestion',
}

export default ProtocolType;
