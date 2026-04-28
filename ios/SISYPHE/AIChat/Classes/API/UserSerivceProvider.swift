//
//  UserSerivceProvider.swift
//  AIChat
//
//  Created by blank on 2024/11/14.
//

import Foundation
import UIKit

public struct AIChatUserInfoModel: Codable {
    /**
     * 积分数
     */
    var integral: Double = 0.0
    /**
     * 优惠券张数
     */
    var coupon: Int = 0
    /**
     * 卡包余額
     */
    var balance: Double = 0.0
    /**
     * 待付款订单数
     */
    var orderWaitPay: Int = 0
    /**
     * 待发货订单数
     */
    var orderWaitDeliver: Int = 0
    /**
     *待收货订单数
     */
    
    var orderWaitReceiving: Int = 0
    /**
     * 售后订单数
     */
    var afterSaleCount: Int = 0
    /**
     * 消息数量
     */
    var msgCount: Int = 0
    
    init() {}
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let integral = try? container.decode(Double.self, forKey: .integral) {
            self.integral = integral
        }
        if let coupon = try? container.decode(Int.self, forKey: .coupon) {
            self.coupon = coupon
        }
        if let balance = try? container.decode(Double.self, forKey: .balance) {
            self.balance = balance
        }
        if let orderWaitPay = try? container.decode(Int.self, forKey: .orderWaitPay) {
            self.orderWaitPay = orderWaitPay
        }
        if let orderWaitDeliver = try? container.decode(Int.self, forKey: .orderWaitDeliver) {
            self.orderWaitDeliver = orderWaitDeliver
        }
        if let orderWaitReceiving = try? container.decode(Int.self, forKey: .orderWaitReceiving) {
            self.orderWaitReceiving = orderWaitReceiving
        }
        if let afterSaleCount = try? container.decode(Int.self, forKey: .afterSaleCount) {
            self.afterSaleCount = afterSaleCount
        }
        if let msgCount = try? container.decode(Int.self, forKey: .msgCount) {
            self.msgCount = msgCount
        }
    }
}


public struct MemberCodeModel: Identifiable {
    public var id: String {
        userCode
    }
    
    var userHeaderUrl = ""
    
    var rightsPackagesName = ""
    /*
     西西弗会员-1
     西西弗书友-2
     员工会员-3
     */
    var type = 2
    public var userCode = ""
    
    public var userQrImage: UIImage?
    public var userBarImage: UIImage?
    
    public init(userHeaderUrl: String,userCode: String, rightsPackagesName: String, type: Int, userQrImage: UIImage?, userBarImage: UIImage?) {
        self.userHeaderUrl = userHeaderUrl
        self.userCode = userCode
        self.rightsPackagesName = rightsPackagesName
        self.type = type
        self.userQrImage = userQrImage
        self.userBarImage = userBarImage
    }
}

public enum UserSerivceError: Error {
    case responseError(String)
    case notLoggedIn
}

public protocol UserSerivceProvider {
    /// 判断用户是否登录
    /// - Returns: 是否登录
    func isSignIn() -> Bool

    func serachMemberCode() async throws -> MemberCodeModel
    func fetchUserInfo() async throws -> AIChatUserInfoModel
    func fetchCouponList() async throws -> [QCouponModel]
    /// 会员码
    func navigateToMemberCode()
    
    /// 登录
    func navigateToLogOn()
    
    /// 积分详情
    func navigateToIntergralDetail()

    /// 积分商城
    func navigateToIntergralMall()
    
    /// 卡包
    func navigateToCardPackage(_ showAddCard: Bool)
    
    /// 优惠券列表
    func navigateToCouponList()
    
    func navigateToOrder(orderType: Int)
    
    func createClearQRCodeImage(text: String, color: UIColor, scale: CGFloat) -> UIImage
    func generateBarCode(messgae: String, width: CGFloat, height: CGFloat) -> UIImage?
    
}
