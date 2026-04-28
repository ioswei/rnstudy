//
//  SiSJSBridgeWebViewControllerProtocol.h
//  Pods
//
//  Created by SiSYPHE on 15/4/2019.
//

#import <UIKit/UIKit.h>

NS_ASSUME_NONNULL_BEGIN

@class SiSJSBridge;

@protocol SiSJSBridgeWebViewControllerProtocol <NSObject>

@property (nonatomic, retain, readonly) __kindof UIView *sis_webView; // Instance WKWebView

@property (nonatomic, retain) SiSJSBridge *sis_JSBridge;

@end

NS_ASSUME_NONNULL_END
