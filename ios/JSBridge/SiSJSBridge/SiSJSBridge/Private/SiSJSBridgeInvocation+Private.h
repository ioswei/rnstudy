//
//  SiSJSBridgeInvocation+Private.h
//  SiSSecure
//
//  Created by SiSYPHE on 2/1/2018.
//  Copyright © 2018 SiSYPHE. All rights reserved.
//

#import "SiSJSBridgeInvocation.h"

NS_ASSUME_NONNULL_BEGIN

@interface SiSJSBridgeInvocation ()

+ (instancetype)invocationWithJSBridge:(SiSJSBridge *)JSBridge pageId:(NSString *)pageId invokeId:(NSString *)invokeId;

@property (nonatomic, copy, nullable) SiSJSBridgeInvokeCallbackHandler callbackHandler;
@property (nonatomic, copy, nullable) SiSJSBridgeInvokeCompletionHandler completionHandler;

- (void)_invokeWithParameters:(nullable NSDictionary *)parameters callbackHandler:(SiSJSBridgeInvokeCallbackHandler)callbackHandler completionHandler:(SiSJSBridgeInvokeCompletionHandler)completionHandler;

@end

NS_ASSUME_NONNULL_END
