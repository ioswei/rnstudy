//
//  WKWebView+Exp.swift
//  SISYPHE
//
//  Created by blank on 2023/10/11.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import URLNavigator
import UIKit

typealias OlderClosureType = @convention(c) (Any, Selector, UnsafeRawPointer, Bool, Bool, Any?) -> Void
typealias NewerClosureType = @convention(c) (Any, Selector, UnsafeRawPointer, Bool, Bool, Bool, Any?) -> Void
private let evaluateJavaScriptPrefixString = "__register__native__api."

extension WKWebView {

    private struct WebViewAssociatedKeys {
        static var scriptMessageNames = "scriptMessageNames"
    }

    private var scriptMessageNames: [String]? {
        set {
            objc_setAssociatedObject(self, &WebViewAssociatedKeys.scriptMessageNames, newValue, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
        }
        get {
            return objc_getAssociatedObject(self, &WebViewAssociatedKeys.scriptMessageNames) as? [String]
        }
    }

    /// 这个属性UIWebview有，WKWebView要自己实现
    var keyboardDisplayRequiresUserAction: Bool? {
        get {
            return self.keyboardDisplayRequiresUserAction
        }
        set {
            setKeyboardRequiresUserInteraction(newValue ?? true)
        }
    }

    //MARK: - 加载URL

    func loadSisypheURLString(urlString: String?, _ evaluateNavigator: Bool = true) {
        guard var urlString = urlString else { return }
        if urlString.contains("?") {
            urlString += "&channel=app"
        } else {
            urlString += "?channel=app"
        }
        if let url = URL(string: urlString) {
            if evaluateNavigator {
                self.evaluateNavigator { [weak self] in
                    self?.load(URLRequest(url: url))
                }
            } else {
                load(URLRequest(url: url))
            }
        }
    }

    func evaluateNavigator(block: (() -> Void)? = nil) {
        DispatchQueue.main.async {
            self.evaluateJavaScript("navigator.userAgent") { [weak self] result, _ in
                guard var userAgent = result as? String, !userAgent.contains("app_sisyphe") else {
                    if block != nil {
                        block?()
                    }
                    return
                }
                userAgent.append(" app_sisyphe")
                self?.customUserAgent = userAgent
                UserDefaults.standard.register(defaults: ["UserAgent": userAgent])
                UserDefaults.standard.synchronize()
                if block != nil {
                    block?()
                }
            }
        }
    }
    
    //MARK: - js 移除 注册 调用
    
    /// 移除所有注册的js方法
    func ex_removeAllScriptMessageHandlers() {
//        if #available(iOS 14.0, *) {
//            scriptMessageNames?.removeAll()
//            self.configuration.userContentController.removeAllScriptMessageHandlers()
//            return
//        }
        scriptMessageNames?.forEach { self.configuration.userContentController.removeScriptMessageHandler(forName: $0) }
        scriptMessageNames?.removeAll()
    }
    
    /// 注册js方法
    /// - Parameters:
    ///   - names: 方法名数组
    ///   - handler: handler
    func ex_addScriptMessageHandlers(_ names: [String]?, _ handler: WKScriptMessageHandler) {
        guard let names = names else { return }
        if scriptMessageNames == nil {
            scriptMessageNames = []
        }
        scriptMessageNames?.append(contentsOf: names)
        names.forEach { self.configuration.userContentController.add(WeakScriptMessageDelegate(handler), name: $0) }
    }

    /// 调用JS
    /// - Parameters:
    ///   - name: 方法名
    ///   - paramsData: 需要传输的数据
    func exp_evaluateJavaScript(_ name: String, _ paramsData: [String : Any]? = nil) {
        if paramsData == nil {
            let string = "\(evaluateJavaScriptPrefixString)\(name)"
            DispatchQueue.main.async { [weak self] in
                guard let self = self else { return }
                self.evaluateJavaScript(string, completionHandler: { _, error in
//                    if let error = error {
//                        debugPrint("发生错误\(error)名称\(name)")
//                    }
                })
            }
            return
        }
        if let paramsData = paramsData, let data = try? JSONSerialization.data(withJSONObject: paramsData, options: []) {
            let jsonString = String(data: data, encoding: String.Encoding.utf8) ?? ""
            let string = "\(evaluateJavaScriptPrefixString)\(name)('\(jsonString)')"
            DispatchQueue.main.async { [weak self] in
                guard let self = self else { return }
                self.evaluateJavaScript(string, completionHandler: { _, error in
//                    if let error = error {
//                        debugPrint("发生错误\(error)名称\(name)")
//                    }
                })
            }
        }
    }
    
    /// 将Js传给本地的消息转换为字典
    /// - Parameter message: js消息
    /// - Returns: 字典
    class func handleScriptMessageToDic(_ message: WKScriptMessage) -> NSDictionary? {
        let param = (message.body as? String) ?? ""
        let paramString = param.removingPercentEncoding
        guard let jsonString = paramString else { return nil }
        return String.getDictionaryFromJSONString(jsonString: jsonString)
    }
    
    //MARK: - js 键盘

    /// 设置键盘要求用户交互
    /// - Parameter value: Bool
    func setKeyboardRequiresUserInteraction(_ value: Bool) {
        guard
            let WKContentViewClass: AnyClass = NSClassFromString("WKContentView") else {
            debugPrint("Cannot find the WKContentView class")
            return
        }

        let olderSelector: Selector = sel_getUid("_startAssistingNode:userIsInteracting:blurPreviousNode:userObject:")
        let newSelector: Selector = sel_getUid("_startAssistingNode:userIsInteracting:blurPreviousNode:changingActivityState:userObject:")
        let newerSelector: Selector = sel_getUid("_elementDidFocus:userIsInteracting:blurPreviousNode:changingActivityState:userObject:")
        let ios13Selector: Selector = sel_getUid("_elementDidFocus:userIsInteracting:blurPreviousNode:activityStateChanges:userObject:")

        if let method = class_getInstanceMethod(WKContentViewClass, olderSelector) {
            let originalImp: IMP = method_getImplementation(method)
            let original: OlderClosureType = unsafeBitCast(originalImp, to: OlderClosureType.self)
            let block: @convention(block) (Any, UnsafeRawPointer, Bool, Bool, Any?) -> Void = { me, arg0, _, arg2, arg3 in
                original(me, olderSelector, arg0, !value, arg2, arg3)
            }
            let imp: IMP = imp_implementationWithBlock(block)
            method_setImplementation(method, imp)
        }

        if let method = class_getInstanceMethod(WKContentViewClass, newSelector) {
            swizzleAutofocusMethod(method, newSelector, value)
        }

        if let method = class_getInstanceMethod(WKContentViewClass, newerSelector) {
            swizzleAutofocusMethod(method, newerSelector, value)
        }

        if let method = class_getInstanceMethod(WKContentViewClass, ios13Selector) {
            swizzleAutofocusMethod(method, ios13Selector, value)
        }
    }
    
    private func swizzleAutofocusMethod(_ method: Method, _ selector: Selector, _ value: Bool) {
        let originalImp: IMP = method_getImplementation(method)
        let original: NewerClosureType = unsafeBitCast(originalImp, to: NewerClosureType.self)
        let block: @convention(block) (Any, UnsafeRawPointer, Bool, Bool, Bool, Any?) -> Void = { me, arg0, _, arg2, arg3, arg4 in
            original(me, selector, arg0, !value, arg2, arg3, arg4)
        }
        let imp: IMP = imp_implementationWithBlock(block)
        method_setImplementation(method, imp)
    }

    /// webview输入文本时，关闭键盘顶部的工具栏
    func hack_removeInputAccessory() {
        guard let target = scrollView.subviews.first(where: {
            String(describing: type(of: $0)).hasPrefix("WKContent")
        }), let superclass = target.superclass else {
            return
        }

        let noInputAccessoryViewClassName = "\(superclass)_NoInputAccessoryView"
        var newClass: AnyClass? = NSClassFromString(noInputAccessoryViewClassName)

        if newClass == nil, let targetClass = object_getClass(target), let classNameCString = noInputAccessoryViewClassName.cString(using: .ascii) {
            newClass = objc_allocateClassPair(targetClass, classNameCString, 0)

            if let newClass = newClass {
                objc_registerClassPair(newClass)
            }
        }

        guard let noInputAccessoryClass = newClass, let originalMethod = class_getInstanceMethod(InputAccessoryHackHelper.self, #selector(getter: InputAccessoryHackHelper.inputAccessoryView)) else {
            return
        }
        class_addMethod(noInputAccessoryClass.self, #selector(getter: InputAccessoryHackHelper.inputAccessoryView), method_getImplementation(originalMethod), method_getTypeEncoding(originalMethod))
        object_setClass(target, noInputAccessoryClass)
    }
}

fileprivate final class InputAccessoryHackHelper: NSObject {
    @objc var inputAccessoryView: AnyObject? { return nil }
}
