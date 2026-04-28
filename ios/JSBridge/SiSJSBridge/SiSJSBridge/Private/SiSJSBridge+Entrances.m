//
//  SiSJSBridge+Entrances.m
//  SiSSecure
//
//  Created by SiSYPHE on 5/19/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import "SiSJSBridge+Private.h"
#import "SiSJSBridgeConfiguration.h"
#import "SiSJSBridgeInvocation+Private.h"
#import "SiSJSBridgeDebug.h"
#import "SiSJSBridge+Invocation.h"

@implementation SiSJSBridge (Entrances)

#pragma mark - Invoke

- (void)invokeWithFunction:(NSString *)function
                    params:(NSDictionary *)paramDictionary
                    pageId:(NSString *)pageId
                  invokeId:(NSString *)invokeId
        callbackCompletion:(SiSJSBridgeInvokeCallbackHandler)callbackCompletion
         completionHandler:(SiSJSBridgeInvokeCompletionHandler)completionHandler
{
    NSURL *currentURL = [self webViewURL];
    if (![self webURL:currentURL hasPermission:@"invoke" forFunction:function]) {
        // 当前页面没有执行 API 的权限
        completionHandler(nil, kSiSJSBridgeErrMsgNotAllow, nil);
        return;
    }
    
    Class invocationClass = [[SiSJSBridgeConfiguration sharedConfiguration] invocationClassForFunction:function];
    if (NULL == invocationClass) {
        completionHandler(nil, kSiSJSBridgeErrMsgFunctionNotExist, nil);
        return;
    }
    SiSJSBridgeInvocation *invocation = [self generateInvocationForFunction:function pageId:pageId invokeId:invokeId];
    if (invocation == nil) {
        // Error，不支持此 function
        completionHandler(nil, kSiSJSBridgeErrMsgFunctionNotExist, nil);
        return;
    }
    [self addJSBridgeInvocation:invocation];
    
#ifdef SiS_MESS_TEMP_LICENSE_CHECK_POINT
    SiS_MESS_TEMP_LICENSE_CHECK_POINT
#endif

    [invocation _invokeWithParameters:paramDictionary callbackHandler:callbackCompletion completionHandler:completionHandler];
}

- (/* nullable */ __kindof SiSJSBridgeInvocation *)generateInvocationForFunction:(NSString *)function pageId:(NSString *)pageId invokeId:(NSString *)invokeId
{
    Class invocationClass = [[SiSJSBridgeConfiguration sharedConfiguration] invocationClassForFunction:function];
    if (invocationClass == Nil) {
        return nil;
    }
    SiSJSBridgeInvocation *invocation = [invocationClass invocationWithJSBridge:self pageId:pageId invokeId:invokeId];
    return invocation;
}

#pragma mark - Observe (On)

- (void)observeWithEvent:(NSString *)event
{
    
}

- (void)notifyWithEvent:(NSString *)event params:(NSDictionary *)paramDictionary
{
#ifdef SiS_MESS_TEMP_LICENSE_CHECK_POINT
    SiS_MESS_TEMP_LICENSE_CHECK_POINT
#endif
    
    if (event) {
        // 方式一 (Removed)
        //  SiSJSBridge.on('eventName', function(e) {})
        /*
        NSMutableDictionary *resDictionary = [NSMutableDictionary dictionary];
        if (paramDictionary) {
            [resDictionary addEntriesFromDictionary:paramDictionary];
        }
        [resDictionary setObject:event forKey:@"eventName"];
        [resDictionary setObject:@(_sessionID) forKey:@"sessionId"];
        if ([NSJSONSerialization isValidJSONObject:resDictionary]) {
            NSData *JSONData = [NSJSONSerialization dataWithJSONObject:resDictionary options:kNilOptions error:NULL];
            if (JSONData) {
                NSString *JSONString = [[NSString alloc] initWithData:JSONData encoding:NSUTF8StringEncoding];
                NSString *callback_js = [NSString stringWithFormat:@"SiSJSBridge.onReceive(%@);", JSONString];
                [JSONString release];
                // Callback to web view
                [self evaluateJavaScript:callback_js completionHandler:nil];
                return;
            }
        }
        // 序列化失败
        NSString *callback_js = [NSString stringWithFormat:
                                 @"SiSJSBridge.onReceive({"
                                 @"\"eventName\":\"%@\","   // eventName
                                 @"\"sessionId\":\"%@\","   // sessionId
                                 @"});",
                                 event,
                                 @(_sessionID)];
        [self evaluateJavaScript:callback_js completionHandler:nil];
         */
        
        // 方式二
        //  document.addEventListener('eventName', function(e) {})
        NSMutableDictionary *resDictionary = [NSMutableDictionary dictionary];
        if (paramDictionary) {
            [resDictionary addEntriesFromDictionary:paramDictionary];
        }
        
        NSString *JSONString = nil;
        if ([NSJSONSerialization isValidJSONObject:resDictionary]) {
            NSData *JSONData = [NSJSONSerialization dataWithJSONObject:resDictionary options:kNilOptions error:NULL];
            if (JSONData) {
                JSONString = [[[NSString alloc] initWithData:JSONData encoding:NSUTF8StringEncoding] autorelease];
            }
        }
        NSString *callback_js = [NSString stringWithFormat:
                                 @"(function() { "
                                 @"var event = document.createEvent('Event'); "
                                 @"event.initEvent('%@'); "
                                 @"event.sis = %@; "
                                 @"document.dispatchEvent(event); "
                                 @"})();",
                                 event,
                                 JSONString ? : @"{}"];
        
        if (JSONString) {
            JSB_INFO(@"event will be notified, event: [%@], parameters: %@",
                    event,
                    JSONString
                    );
        } else {
            JSB_ERROR(@"event will be notified, event: [%@], errorMessage: %@",
                     event,
                     kSiSJSBridgeErrMsgSerializeFailed
                     );
        }
        
        [self evaluateJavaScript:callback_js completionHandler:^(id  _Nullable result, NSError * _Nullable error) {
            if (error) {
                JSB_ERROR(@"event was notified, event: [%@], error: %@", event, error);
            } else {
                JSB_INFO(@"event was notified, event: [%@]", event);
            }
        }];
    }
}

@end
