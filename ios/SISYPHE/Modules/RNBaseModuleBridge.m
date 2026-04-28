//
//  RNBaseModuleBridge.m
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/4/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#import <React/RCTBridgeModule.h>

@interface RCT_EXTERN_MODULE(RNBaseModule, NSObject)

RCT_EXTERN_METHOD(navigate:(NSString *)path query:(NSDictionary *)query)

RCT_EXTERN_METHOD(push:(NSString *)module initialProperties:(NSDictionary *)initialProperties)

RCT_EXTERN_METHOD(present:(NSString *)module initialProperties:(NSDictionary *)initialProperties)

RCT_EXTERN_METHOD(login)

RCT_EXTERN__BLOCKING_SYNCHRONOUS_METHOD(integerForKey:(NSString *) key)

RCT_EXTERN_METHOD(set:(id) value forKey: (NSString *) key)


+ (BOOL)requiresMainQueueSetup {
    return YES;
}

- (dispatch_queue_t)methodQueue {
    return dispatch_get_main_queue();
}


@end
