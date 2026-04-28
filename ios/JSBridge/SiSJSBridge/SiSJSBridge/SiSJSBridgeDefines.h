//
//  SiSJSBridgeDefines.h
//  SiSSecure
//
//  Created by SiSYPHE on 2/1/2018.
//  Copyright © 2018 SiSYPHE. All rights reserved.
//

#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

// SiSJSBridge.js的文件路径
#define SiSSiSJSBridgePath [[NSBundle mainBundle] pathForResource:@"SiSJSBridge" ofType:@"js"]

// JSBridge版本号
#define SiSJSBridgeVersion @"20181107"


// Error Messages，for all platform
extern NSString *const kSiSJSBridgeErrMsgOK;                    // 指令执行成功
extern NSString *const kSiSJSBridgeErrMsgNotAllow;              // 不允许当前页面执行此条指令
extern NSString *const kSiSJSBridgeErrMsgFunctionNotExist;      // 此条指令不支持

// Error Messages, only for iOS platform
extern NSString *const kSiSJSBridgeErrMsgSelectorNotFound;      // 当前指令没有实现
extern NSString *const kSiSJSBridgeErrMsgSerializeFailed;       // JSON序列化错误

typedef void (^SiSJSBridgeInvokeCallbackHandler)(id identifier, NSDictionary * _Nullable parameters);
typedef void (^SiSJSBridgeInvokeCompletionHandler)(id _Nullable ret, NSString *errorMessage, NSDictionary * _Nullable ex);

NS_ASSUME_NONNULL_END
