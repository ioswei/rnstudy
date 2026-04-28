//
//  SiSJSBridgeInvocation.m
//  SiSSecure
//
//  Created by SiSYPHE on 2/1/2018.
//  Copyright © 2018 SiSYPHE. All rights reserved.
//

#import "SiSJSBridgeInvocation+Private.h"
#import "SiSJSBridgeInvocation+Protected.h"
#import "SiSJSBridge+Invocation.h"
#import "SiSJSBridgeDebug.h"

#import "SiSDispatch.h"

NS_ASSUME_NONNULL_BEGIN

@interface SiSJSBridgeInvocation ()
{
    BOOL _invoking;
}
@end

@implementation SiSJSBridgeInvocation

- (instancetype)init
{
    self = [super init];
    if (self) {
//        NSLog(@"【SiSJSBridgeInvocation】【init】%@ %p", NSStringFromClass([self class]), self);
        _invoking = NO;
    }
    return self;
}

- (void)dealloc
{
//    NSLog(@"【SiSJSBridgeInvocation】【dealloc】%@ %p", NSStringFromClass([self class]), self);
    [_pageId release];
    [_invokeId release];
    
    Block_release(_callbackHandler);
    Block_release(_completionHandler);
    
    [super dealloc];
}

#pragma mark - Private Methods

+ (instancetype)invocationWithJSBridge:(SiSJSBridge *)JSBridge pageId:(NSString *)pageId invokeId:(NSString *)invokeId
{
    SiSJSBridgeInvocation *invocation = [[[self alloc] init] autorelease];
    invocation->_JSBridge = JSBridge;
    invocation->_pageId = [pageId copy];
    invocation->_invokeId = [invokeId copy];
    return invocation;
}

- (void)_invokeWithParameters:(nullable NSDictionary *)parameters callbackHandler:(SiSJSBridgeInvokeCallbackHandler)callbackHandler completionHandler:(SiSJSBridgeInvokeCompletionHandler)completionHandler
{
    sis_dispatch_to_main_queue(^{
        if (_invoking == YES) {
            return;
        }
        _invoking = YES;
        JSB_DEBUG(@"invoke, parameters: %@", parameters);
        self.callbackHandler = callbackHandler;
        self.completionHandler = completionHandler;
        [self invokeWithParameters:parameters];
        
#ifdef SiS_MESS_TEMP_LICENSE_CHECK_POINT
        SiS_MESS_TEMP_LICENSE_CHECK_POINT
#endif
    });
}

- (void)_completeWithReturnValue:(id)returnValue extendedValue:(nullable NSDictionary *)extendedValue completed:(BOOL)completed
{
    sis_dispatch_to_main_queue(^{
        JSB_DEBUG(@"complete, ret: %@, values: %@", returnValue, extendedValue);
        if (self.completionHandler) {
            self.completionHandler(returnValue, kSiSJSBridgeErrMsgOK, extendedValue);
            self.completionHandler = nil;
        }
        if (completed) {
            [self complete];
        }
    });
}

- (void)clear{
    _invoking = NO;
    self.callbackHandler = nil;
    self.completionHandler = nil;
    [self.JSBridge removeJSBridgeInvocation:self];
    _JSBridge = nil;
}

- (void)complete
{
    sis_dispatch_to_main_queue(^{
        if (_invoking == NO) {
            return;
        }
        JSB_INFO(@"complete");
        [self clear];
    });
}

- (void)cancel
{
    sis_dispatch_to_main_queue(^{
        if (_invoking == NO) {
            return;
        }
        JSB_INFO(@"cancel");
        [self clear];
    });
}

#pragma mark - Protected Methods

- (void)invokeWithParameters:(nullable NSDictionary *)parameters
{
    // @override
    self.completionHandler(nil, kSiSJSBridgeErrMsgSelectorNotFound, nil);
}

- (void)callbackWithIdentifier:(id)identifier values:(nullable NSDictionary *)values
{
    sis_dispatch_to_main_queue(^{
        if (_invoking == NO) {
            return;
        }
        JSB_INFO(@"callback, callbackId: %@, values: %@", identifier, values);
        if (self.callbackHandler) {
            self.callbackHandler(identifier, values);
        }
    });
}

- (void)finishWithValues:(nullable NSDictionary *)values completed:(BOOL)completed
{
    [self _completeWithReturnValue:@(0) extendedValue:values completed:completed];
}

- (void)failWithValues:(nullable NSDictionary *)values completed:(BOOL)completed
{
    [self _completeWithReturnValue:@(2) extendedValue:values completed:completed];
}

#pragma clang diagnostic push
#pragma clang diagnostic ignored "-Wdeprecated-implementations"
- (void)completeWithReturnValue:(id)returnValue extendedValue:(nullable NSDictionary *)extendedValue
#pragma clang diagnostic pop
{
    [self _completeWithReturnValue:returnValue extendedValue:extendedValue completed:YES];
}

#pragma mark - webViewController
- (UIViewController<SiSJSBridgeWebViewControllerProtocol> *)webViewController {
    return self.JSBridge.webViewController;
}

@end

NS_ASSUME_NONNULL_END
