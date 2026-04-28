//
//  QAlipay.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/5.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import AlipaySDK

class QAlipay:NSObject {
    static let QScheme = "sisyphealipay"
    static let share = QAlipay()
    private var payResult:((PayResult, String)->())?

    override init() {
        super.init()
        
    }
    
    func exp_application(app:UIApplication, url:URL) {
        if url.host == "safepay" {
            AlipaySDK.defaultService()?.processOrder(withPaymentResult: url, standbyCallback: { (resp) in
                self.exp_payResult(resp: resp)
            })
        }
    }
    
    func exp_pay(info: String, callBack: @escaping (_ status:PayResult, _ message:String)->Void) {
        self.payResult = callBack
        AlipaySDK.defaultService()?.payOrder(info, dynamicLaunch: true, fromScheme: QAlipay.QScheme, callback: { (resp) in
            self.exp_payResult(resp: resp)
        })
    }
    
    func exp_payResult(resp: [AnyHashable:Any]?) {
        guard resp != nil else {
            return
        }
        var result = PayResult.failure
        var message = "支付失败"
        if let status = resp!["resultStatus"] as? String {
            switch Int(status) {
            case 9000:///成功
                result = .success
                message = "支付成功"
                break;
            case 8000:
                message = "处理中"
                break;
            case 4000:
                message = "支付失败"
                break;
            case 5000:
                message = "重复请求"
                break;
            case 6001:
                result = .cancel
                message = "支付已取消"
                break;
            case 6002:
                message = "支付失败"
                break;
            case 6004:
                message = "处理中"
                break
            default:
                message = "支付失败"
                break
            }
        }
        if let memo = resp?["memo"] as? String {
            message = memo
        }
        
        if payResult != nil {
           payResult!(result, message)
        }
        //9000    订单支付成功
        //8000    正在处理中，支付结果未知（有可能已经支付成功），请查询商户订单列表中订单的支付状态
        //4000    订单支付失败
        //5000    重复请求
        //6001    用户中途取消
        //6002    网络连接出错
        //6004    支付结果未知（有可能已经支付成功），请查询商户订单列表中订单的支付状态
        //其它    其它支付错误
    }
    
    func exp_authCode(info: String, callBack: @escaping (_ status:Bool, _ resp:[String:Any?]?)->Void) {
        AlipaySDK.defaultService()?.auth_V2(withInfo: info, fromScheme: QAlipay.QScheme, callback: { (resp) in
            let status = resp?["resultStatus"] as! Int
            var result:[String:Any?]?
            switch (status) {
                case 9000:
                    result = self.parameterWithURL(urlString: resp!["result"] as! String)
                    break;
                    
                default:
                    break;
            }
            if result?.values.count ?? 0 > 0 {
                callBack(true, result)
            } else {
                callBack(false, nil)
            }
        })
    }
    
    ///将url格式字符串转化为字典
    func parameterWithURL(urlString: String) -> [String:Any?] {
        var params = [String:Any?]()
        let url = "xxx://xxxx/xxx?\(urlString)"
        let compones = URLComponents(string: url)
        _ = compones?.queryItems?.map({ (item) -> Void in
            params[item.name] = item.value
        })
        
        return params
    }
}
