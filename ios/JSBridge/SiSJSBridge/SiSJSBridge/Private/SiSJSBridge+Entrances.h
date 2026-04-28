//
//  SiSJSBridge+Entrances.h
//  SiSSecure
//
//  Created by SiSYPHE on 5/19/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import "SiSJSBridge.h"

/**
 * SiSJSBridge各类接口的总入口，如Invoke，Observe (On)
 */
@interface SiSJSBridge (Entrances)

#pragma mark - Invoke

- (void)invokeWithFunction:(NSString *)function
                    params:(NSDictionary *)paramDictionary
                    pageId:(NSString *)pageId
                  invokeId:(NSString *)invokeId
        callbackCompletion:(SiSJSBridgeInvokeCallbackHandler)callbackCompletion
         completionHandler:(SiSJSBridgeInvokeCompletionHandler)completionHandler;

#pragma mark - Observe (On)

- (void)observeWithEvent:(NSString *)event;

- (void)notifyWithEvent:(NSString *)event params:(NSDictionary *)paramDictionary;

@end
