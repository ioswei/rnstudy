//
//  SiSJSBridgeInvocation.h
//  SiSSecure
//
//  Created by SiSYPHE on 2/1/2018.
//  Copyright © 2018 SiSYPHE. All rights reserved.
//

#import <UIKit/UIKit.h>
#import "SiSJSBridge.h"

NS_ASSUME_NONNULL_BEGIN

@interface SiSJSBridgeInvocation : NSObject

@property (nonatomic, weak, readonly) SiSJSBridge *JSBridge;

@property (nonatomic, copy, readonly) NSString *pageId;
@property (nonatomic, copy, readonly) NSString *invokeId;

- (UIViewController<SiSJSBridgeWebViewControllerProtocol> *)webViewController;

@end

NS_ASSUME_NONNULL_END
