//
//  SiSJSBridge.h
//  SiSSecure
//
//  Created by SiSYPHE on 4/16/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import <UIKit/UIKit.h>
#import "SiSJSBridgeDefines.h"
#import "SiSJSBridgeWebViewControllerProtocol.h"

NS_ASSUME_NONNULL_BEGIN

/**
 * 让Web页面与客户端进行交互、通讯的桥梁。
 *
 * Web页面通过加载SiSJSBridge.js脚本(-injectJSBridgeIntoWebView)，
 * 可以通过指定的SiSJSBridge方法与命令字，
 * 在客户端执行命令，监听客户端事件，等等。
 *
 * SiSJSBridge负责处理客户端与Web页面间交互、通讯的消息。
 */
@interface SiSJSBridge : NSObject
{
    NSUInteger _containerID; // 当前Web容器的containerID
    NSUInteger _sessionID; // 当前页面的sessionID
}

/**
 * 使用一个SiSWebViewController实例初始化一个SiSJSBridge实例。
 */
- (instancetype)initWithWebViewController:(UIViewController<SiSJSBridgeWebViewControllerProtocol> *)webViewController;

- (instancetype)init NS_UNAVAILABLE;

#pragma mark -

@property (nonatomic, assign, readonly) UIViewController<SiSJSBridgeWebViewControllerProtocol> *webViewController;
- (void)clearWebViewControllerAndCancel;

#pragma mark - Inject and Handle (in WebView)

/**
 * 向WebView注入SiSJSBridge.js。
 */
- (void)injectJSBridgeIntoWebView:(nullable void(^)(BOOL success))completion;

/**
 * 判断URL是否可以被处理。
 *
 * 在调用 -handleURL: 前，应当先进行判断。
 */
- (BOOL)canHandleURL:(NSURL *)URL;
/**
 * 解析并处理URL。若URL能被处理，则执行URL包含的指令。
 */
- (void)handleURL:(NSURL *)URL;

#pragma mark - Events

/**
 * 向Web页面发送JSBridge事件。
 */
- (void)notifyWithEvent:(NSString *)event parameters:(nullable NSDictionary *)parameters;

#pragma mark - WebView Helper

- (void)evaluateJavaScript:(NSString *)javaScript completionHandler:(nullable void (^)(_Nullable id result, NSError * _Nullable error))completionHandler;

- (nullable NSURL *)webViewURL;

#pragma mark - Parameters

@property (nonatomic, assign, readonly) NSUInteger containerID;

@property (nonatomic, copy, nullable) NSString *WebViewController_defaultTitle;
@property (nonatomic, assign) BOOL WebViewController_showsWebTitle;

#pragma mark - Cache

@property (nonatomic, retain, readonly) NSMutableDictionary<NSString *, id> *cache;


#pragma mark - Version
+ (NSString *)sdkVersion;
@end

NS_ASSUME_NONNULL_END
