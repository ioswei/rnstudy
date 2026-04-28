//
//  SiSJSBridge+Protected.h
//  SiSSecure
//
//  Created by SiSYPHE on 4/22/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import "SiSJSBridge.h"
//#import "SiSJSBridgeConfigs.h"
#import "SiSJSBridge+Data.h"
#import "SiSJSBridge+Entrances.h"
#import "SiSJSBridge+Observe.h"

#import "NSObject+SiSValueExtended.h"
#import "NSURL+SiSExtended.h"

#import <UIKit/UIKit.h>
#import <WebKit/WebKit.h>


NS_ASSUME_NONNULL_BEGIN

@interface SiSJSBridge ()

/**
 * 取得SiSJSBridge.js脚本的路径。
 */
+ (NSString *)filePathForSiSJSBridge;

/**
 * 当前API版本
 */
@property (nonatomic, readonly) NSString *APIVersion;
@property (nonatomic, assign, getter=isClearing)BOOL clearing;
@property (nonatomic, strong) NSMutableArray *invocations;

#pragma mark -

/**
 * 判断当前页面是否有执行当前指令的权限。
 *
 * @param webURL    当前页面的URL。
 * @param action    指令类型，如invoke、on等。
 * @param function  指令对应的命令字。
 */
- (BOOL)webURL:(NSURL *)webURL hasPermission:(NSString *)action forFunction:(NSString *)function;

@end

NS_ASSUME_NONNULL_END
