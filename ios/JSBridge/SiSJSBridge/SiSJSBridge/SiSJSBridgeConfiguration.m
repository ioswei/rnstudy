//
//  SiSJSBridgeConfiguration.m
//  Pods
//
//  Created by SiSYPHE on 15/4/2019.
//

#import "SiSJSBridgeConfiguration.h"
#import "SiSJSBridgeInvocation+Private.h"

NS_ASSUME_NONNULL_BEGIN

@interface SiSJSBridgeConfiguration ()

@property (nonatomic, retain, readonly) NSMutableDictionary<NSString *, Class/*(SiSJSBridgeInvocation *)*/> *invocationClasses;

@end

@implementation SiSJSBridgeConfiguration

+ (instancetype)sharedConfiguration
{
    static SiSJSBridgeConfiguration *sharedConfiguration = nil;
    static dispatch_once_t onceToken;
    dispatch_once(&onceToken, ^{
        sharedConfiguration = [[self alloc] init];
    });
    return sharedConfiguration;
}

- (instancetype)init
{
    self = [super init];
    if (self) {
        _invocationClasses = [[NSMutableDictionary alloc] init];
    }
    return self;
}

- (void)dealloc
{
    [_invocationClasses release];
    
    [super dealloc];
}

#pragma mark -

- (BOOL)registerFunction:(NSString *)function withInvocationClass:(Class/*(SiSJSBridgeInvocation *)*/)invocationClass
{
    if (![invocationClass isSubclassOfClass:[SiSJSBridgeInvocation class]]) {
        return NO;
    }
    [self.invocationClasses setObject:invocationClass forKey:function];
    return YES;
}

- (BOOL)canInvokeFunction:(NSString *)function {
    return nil != [self invocationClassForFunction:function];
}

- (void)registerDefaultFunctionInvocationClasses {
    NSDictionary *funcInvDict = [SiSJSBridgeConfiguration defaultFunctionInvocationClasses];
    for (NSString *funcName in funcInvDict) {
        Class cls = NSClassFromString(funcInvDict[funcName]);
        if (Nil != cls) {
            [self registerFunction:funcName withInvocationClass:cls];
        }
    }
}

- (nullable Class/*(SiSJSBridgeInvocation *)*/)invocationClassForFunction:(NSString *)function
{
    return [self.invocationClasses objectForKey:function];
}

static SiSBaseCoreLogLevels gSiSJSBridgeLogLevels = SiSBaseCoreLogLevelNone;
+ (SiSBaseCoreLogLevels)logLevels
{
    return gSiSJSBridgeLogLevels;
}

+ (void)setLogLevels:(SiSBaseCoreLogLevels)logLevels
{
    gSiSJSBridgeLogLevels = logLevels;
}

+ (NSDictionary *)defaultFunctionInvocationClasses{
    
    NSDictionary *res = @{ @"getVersion": @"SiSJSBridgeInvocation_getVersion",
                           @"getBuild": @"SiSJSBridgeInvocation_getBuild",
                           @"getGUID": @"SiSJSBridgeInvocation_getGUID",
                           @"snapshot": @"SiSJSBridgeInvocation_snapshot",
                           @"setPageInfo": @"SiSJSBridgeInvocation_setPageInfo",
                           @"setCustomUserInfo": @"SiSJSBridgeInvocation_setCustomUserInfo",
                           @"getContainerStack": @"SiSJSBridgeInvocation_getContainerStack",
                           @"openContainer": @"SiSJSBridgeInvocation_openContainer",
                           @"closeContainer": @"SiSJSBridgeInvocation_closeContainer",
                           @"closeContainers": @"SiSJSBridgeInvocation_closeContainers",
                           @"setTitle": @"SiSJSBridgeInvocation_setTitle",
                           @"actionSheet": @"SiSJSBridgeInvocation_actionSheet",
                           @"alert": @"SiSJSBridgeInvocation_alert",
                           @"confirm": @"SiSJSBridgeInvocation_confirm",
                           @"setOptionMenu": @"SiSJSBridgeInvocation_setOptionMenu",
                           @"showOptionMenu": @"SiSJSBridgeInvocation_showOptionMenu",
                           @"hideOptionMenu": @"SiSJSBridgeInvocation_hideOptionMenu",
                           @"isAppInstalled": @"SiSJSBridgeInvocation_isAppInstalled",
                           @"openApp": @"SiSJSBridgeInvocation_openApp",
                           @"getNetworkType": @"SiSJSBridgeInvocation_getNetworkType",
                           @"getLocation": @"SiSJSBridgeInvocation_getLocation",
                           @"openLocation": @"SiSJSBridgeInvocation_openLocation",
                           @"getSharedStorage": @"SiSJSBridgeInvocation_getSharedStorage",
                           @"setSharedStorage": @"SiSJSBridgeInvocation_setSharedStorage",
                           @"removeSharedStorage": @"SiSJSBridgeInvocation_removeSharedStorage",
                           @"reportEvent": @"SiSJSBridgeInvocation_reportEvent",
                           @"updateShareData": @"SiSJSBridgeInvocation_updateShareData",
                           @"shareApp": @"SiSJSBridgeInvocation_shareApp",
                           @"sendShark": @"SiSJSBridgeInvocation_sendShark",
                           @"showSafeKeyboard": @"SiSJSBridgeInvocation_safeKeyboardOpen",
                           @"closeSafeKeyboard": @"SiSJSBridgeInvocation_safeKeyboardClose",
                           @"recoverSafeKeyboard": @"SiSJSBridgeInvocation_safeKeyboardRecover",
                           @"safeKeyboardWeakCheck": @"SiSJSBridgeInvocation_safeKeyboardWeakChecking",
                           @"safeKeyboardDoubleCheck": @"SiSJSBridgeInvocation_safeKeyboardDoubleChecking",
                           @"showLoading": @"SiSJSBridgeInvocation_showLoading",
                           @"hideLoading": @"SiSJSBridgeInvocation_hideLoading",
                           @"showToast": @"SiSJSBridgeInvocation_showToast",
                           @"openHBContainer":@"SiSJSBridgeInvocation_openHContainer",
                           @"openHBWContainer":@"SiSJSBridgeInvocation_openHWContainer",
    };
    return  res;
}

@end

NS_ASSUME_NONNULL_END
