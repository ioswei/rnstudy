//
//  AIChatUserSerivceProvider.swift
//  SISYPHE
//
//  Created by blank on 2024/11/14.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUrlRoutes

class AIChatUserSerivceProvider: UserSerivceProvider {
    func isSignIn() -> Bool {
        return SiSYPHEAuth.isSignIn
    }
    
    /// 跳转到订单
    /// - Parameter orderType: 订单类型
    func navigateToOrder(orderType: Int) {
        switch orderType {
        case 0:
            routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": 1])
        case 1:
            routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": 2])
        case 2:
            routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": 3])
        case 3:
            routeToURL(SiSYPHEURLPathMap.routeAfterSaleOrderList.rawValue)
        case 4:
            routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": 0])
        default:
            break
        }
    }
    
    /// 跳转到会员码
    func navigateToMemberCode() {
        routeToURL(SiSYPHEURLPathMap.routeUserUserCode.rawValue)
    }
    
    /// 登录
    func navigateToLogOn() {
        routeToURL(SiSYPHEURLPathMap.login.rawValue)
    }
    
    /// 积分详情
    func navigateToIntergralDetail() {
        routeToURL(SiSYPHEURLPathMap.routeMyIntergralDetailVC.rawValue)
    }
    
    /// 积分首页商城
    func navigateToIntergralMall() {
        routeToURL(SiSYPHEURLPathMap.routeMyIntergralVC.rawValue)
    }
    
    /// 卡包
    func navigateToCardPackage(_ showAddCard: Bool) {
        routeToURL(SiSYPHEURLPathMap.routeMyCardPackageVC.rawValue, ["showAddCard": showAddCard])
    }

    /// 优惠券列表
    func navigateToCouponList() {
        routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
    }
    
    /// 查询会员码
    /// - Returns: 回调
    func serachMemberCode() async throws -> MemberCodeModel {
        try await withCheckedThrowingContinuation { continuation in
            if !SiSYPHEAuth.isSignIn {
                continuation.resume(throwing: UserSerivceError.notLoggedIn)
                return
            }
            var resumed = false
            QNetworking.request(UserApi.appDynamicQRCodeInfo.mapi) {
                response in
                if resumed { return }
                resumed = true
                if response.code == .success, let model = response.transform(type: QRCodeInfoModel.self) {
                    let userModel = MemberCodeModel.init(userHeaderUrl: SiSYPHEAuth.userModel?.avatarUrl ?? "", userCode: model.userCode, rightsPackagesName: model.rightsPackagesName, type: model.type, userQrImage: model.userQrImage, userBarImage: model.userBarImage)
                    continuation.resume(returning: userModel)
                } else {
                    continuation.resume(throwing: UserSerivceError.responseError(response.message ?? "未知错误"))
                }
            }
        }
    }
    
    /// 查询用户数据
    /// - Returns: 回调
    func fetchUserInfo() async throws -> AIChatUserInfoModel {
        try await withCheckedThrowingContinuation { continuation in
            if !SiSYPHEAuth.isSignIn {
                continuation.resume(throwing: UserSerivceError.notLoggedIn)
                return
            }
            QNetworking.request(AIChatApi.getUserInfo.mapi) {
                response in
                if response.code == .success, let jsonDic = response.data as? [String: Any], let responseModel = SIConversionTool<AIChatUserInfoModel>().parseDic(jsonDic) {
                    continuation.resume(returning: responseModel)
                } else {
                    continuation.resume(throwing: UserSerivceError.responseError(response.message ?? "未知错误"))
                }
            }
        }
        
    }
    
    /// 查询优惠券
    /// - Returns: 回调
    func fetchCouponList() async throws -> [QCouponModel] {
        try await withCheckedThrowingContinuation { continuation in
            if !SiSYPHEAuth.isSignIn {
                continuation.resume(throwing: UserSerivceError.notLoggedIn)
                return
            }
            var params = [String: Any]()
            // 状态: 0 已使用，1 未使用，2 已过期
            params["couponStatus"] = 1
            params["memberCode"] = SiSYPHEAuth.userModel?.userCode ?? ""
            params["pageNum"] = 1
            params["pageSize"] = 4
            params["couponDonateStatus"] = "0"
            QNetworking.request(UserApi.couponList(params: params).mapi) { (response) in
                if response.code == .success , let array = response.transform(type: QCouponModel.self, data: response.data?["records"] as? [Any]) {
                    continuation.resume(returning: array)
                } else {
                    continuation.resume(throwing: UserSerivceError.responseError(response.message ?? "未知错误"))
                }
            }
        }
    }
    
    func createClearQRCodeImage(text: String, color: UIColor, scale: CGFloat) -> UIImage {
        return UIImage.createClearQRCodeImage(text: text, color: color, scale: scale)
    }
    
    func generateBarCode(messgae: String, width: CGFloat, height: CGFloat) -> UIImage? {
        return UIImage.generateBarCode(messgae: messgae, width: width, height: height)
    }
}

