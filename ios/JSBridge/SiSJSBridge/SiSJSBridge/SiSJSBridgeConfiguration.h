//
//  SiSJSBridgeConfiguration.h
//  Pods
//
//  Created by SiSYPHE on 15/4/2019.
//

#import <Foundation/Foundation.h>
#import "SiSJSBridgeInvocation.h"
#import "SiSBaseCore.h"

NS_ASSUME_NONNULL_BEGIN

@interface SiSJSBridgeConfiguration : NSObject

+ (instancetype)sharedConfiguration;

#pragma mark - Invocation

- (BOOL)registerFunction:(NSString *)function withInvocationClass:(Class/*(SiSJSBridgeInvocation *)*/)invocationClass;

- (BOOL)canInvokeFunction:(NSString *)function;

#pragma mark - Log

@property (class, nonatomic, assign) SiSBaseCoreLogLevels logLevels;

@end

NS_ASSUME_NONNULL_END
