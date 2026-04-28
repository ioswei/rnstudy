//
//  SiSJSBridgeDefines.m
//  SiSSecure
//
//  Created by SiSYPHE on 2/1/2018.
//  Copyright © 2018 SiSYPHE. All rights reserved.
//

#import "SiSJSBridgeDefines.h"

NS_ASSUME_NONNULL_BEGIN

// Error Messages，for all platform
NSString *const kSiSJSBridgeErrMsgOK = @"ok";
NSString *const kSiSJSBridgeErrMsgNotAllow = @"access_control:not_allow";
NSString *const kSiSJSBridgeErrMsgFunctionNotExist = @"system:function_not_exist";

// Error Messages, only for iOS platform
NSString *const kSiSJSBridgeErrMsgSelectorNotFound = @"ios:selector_not_found";
NSString *const kSiSJSBridgeErrMsgSerializeFailed = @"ios:serialize_failed";

NS_ASSUME_NONNULL_END
