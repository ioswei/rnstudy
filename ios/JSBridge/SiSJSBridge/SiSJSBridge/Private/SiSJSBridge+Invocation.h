//
//  SiSJSBridge+Invocation.h
//  SiSJSBridge
//
//  Created by SiSYPHE on 2021/6/23.
//

#import "SiSJSBridge.h"
#import "SiSJSBridgeInvocation+Private.h"

NS_ASSUME_NONNULL_BEGIN

@interface SiSJSBridge (Invocation)

- (void)addJSBridgeInvocation:(SiSJSBridgeInvocation *)invocation;
- (void)removeJSBridgeInvocation:(SiSJSBridgeInvocation *)invocation;
- (void)clearAllInvocations;

@end

NS_ASSUME_NONNULL_END
