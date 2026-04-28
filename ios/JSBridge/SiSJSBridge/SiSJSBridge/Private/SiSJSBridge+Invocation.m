//
//  SiSJSBridge+Invocation.m
//  SiSJSBridge
//
//  Created by SiSYPHE on 2021/6/23.
//

#import "SiSJSBridge+Invocation.h"
#import "SiSJSBridgeInvocation+Protected.h"
#import "SiSJSBridge+Private.h"

#import "SiSDispatch.h"

@implementation SiSJSBridge (Invocation)
- (void)addJSBridgeInvocation:(SiSJSBridgeInvocation *)invocation{
    sis_dispatch_sync_to_main_queue(^{
        if (!self.isClearing) {
            [self.invocations addObject:invocation];
        }
    });
}

- (void)removeJSBridgeInvocation:(SiSJSBridgeInvocation *)invocation {
    sis_dispatch_sync_to_main_queue(^{
        if ([self.invocations containsObject:invocation]) {
            [self.invocations removeObject:invocation];
        }
    });
}

- (void)clearAllInvocations{
    sis_dispatch_sync_to_main_queue(^{
        self.clearing = YES;
        NSArray *cancelInvocations = [self.invocations copy];
        for (SiSJSBridgeInvocation *invocation in cancelInvocations) {
            [invocation cancel];
        }
        [cancelInvocations release];
    });
}

@end
