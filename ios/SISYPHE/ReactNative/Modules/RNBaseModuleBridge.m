//
//  RNBaseModuleBridge.m
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/4/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#import <React/RCTBridgeModule.h>

@interface RCT_EXTERN_MODULE (RNBaseModule, NSObject)

RCT_EXTERN__BLOCKING_SYNCHRONOUS_METHOD(integerForKey : (NSString *)key)

RCT_EXTERN_METHOD(set : (id) value forKey : (NSString *)key)


+ (BOOL)requiresMainQueueSetup {
    return YES;
}

- (dispatch_queue_t)methodQueue {
    return dispatch_get_main_queue();
}

@end

@interface RCT_EXTERN_MODULE (Route, NSObject)


RCT_EXTERN_METHOD(navigate:(NSString *)path query:(NSDictionary *)query)

RCT_EXTERN_METHOD(push : (NSString *) module initialProperties : (NSDictionary *)initialProperties)

RCT_EXTERN_METHOD(present : (NSString *) module initialProperties : (NSDictionary *)initialProperties)

RCT_EXTERN_METHOD(back)

+ (BOOL)requiresMainQueueSetup {
    return YES;
}

- (dispatch_queue_t)methodQueue {
    return dispatch_get_main_queue();
}

@end


@interface RCT_EXTERN_MODULE (FunctionModule, NSObject)

RCT_EXTERN_METHOD(getH5Protocol:(NSString *)protocolType callback:(RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(accountSecurityBindWeChat:(RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(accountSecurityBindApple : (RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(cancelAccount)

RCT_EXTERN_METHOD(getAccountSecurityData : (RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(call:(NSString *)phoneNumber)

RCT_EXTERN_METHOD(getVersion : (RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(openAreaPhoneDialogWithAreaCode:(NSString *)areaCode :(RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(openUpdateDialog:(NSString *)params)

RCT_EXTERN_METHOD(getUserToken : (RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(getUserInfo : (RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(salt:(NSString *)params environment:(NSString *)environment bodyType:(NSString *)bodyType callback:(RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(logout: (RCTResponseSenderBlock)callback)

RCT_EXTERN_METHOD(setStorage:(NSString *)key value:(NSString *)value)

RCT_EXTERN_METHOD(getStorage:(NSString *)key callback:(RCTResponseSenderBlock)callback)

RCT_EXTERN__BLOCKING_SYNCHRONOUS_METHOD(getAPIHost)

RCT_EXTERN__BLOCKING_SYNCHRONOUS_METHOD(getWebAPIHost)

+ (BOOL)requiresMainQueueSetup {
    return YES;
}

- (dispatch_queue_t)methodQueue {
    return dispatch_get_main_queue();
}

@end


@interface RCT_EXTERN_MODULE (ReactNativeEventEmitter, NSObject)


@end
