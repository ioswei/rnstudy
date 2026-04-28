//
//  SiSJSBridge.m
//  SiSSecure
//
//  Created by SiSYPHE on 4/16/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import "SiSJSBridge+Private.h"
#import "SiSJSBridgeDebug.h"
#import "SiSJSBridge+Invocation.h"

#define SiS_JSBRIDGE_URL_SCHEME @"sisyphe"

static NSUInteger gSiSJSBridgeSharedContainerId = 0;
static NSUInteger gSiSJSBridgeSharedSessionId = 0;

@interface SiSJSBridge ()

@property (nonatomic, assign) UIViewController<SiSJSBridgeWebViewControllerProtocol> *webViewController;

@end

@implementation SiSJSBridge

@synthesize containerID = _containerID;
@synthesize clearing = _clearing;
@synthesize invocations = _invocations;

+ (void)initialize{
    JSB_WARN(@"version: %@", [self sdkVersion]);
}

+ (NSString *)filePathForSiSJSBridge
{
    return SiSSiSJSBridgePath;
}

+ (NSString *)sdkVersion{
    NSString *version = [NSString stringWithFormat:@"%d.%d.%d", SiSJSBRIDGE_SDK_PVERSION, SiSJSBRIDGE_SDK_CVERSION, SiSJSBRIDGE_SDK_HVERSION];
    if (SiSJSBRIDGE_SDK_TVERSION > 0) {
        version = [version stringByAppendingFormat:@".%d", SiSJSBRIDGE_SDK_TVERSION];
    }
    return version;
}

- (instancetype)initWithWebViewController:(UIViewController<SiSJSBridgeWebViewControllerProtocol> *)webViewController
{
    self = [super init];
    if (self) {
        self.webViewController = webViewController;
        _invocations = [[NSMutableArray alloc] init];
        _containerID = ++gSiSJSBridgeSharedContainerId;
        _sessionID = 0;
        _clearing = NO;
        
        _WebViewController_showsWebTitle = YES;
        
        _cache = [[NSMutableDictionary alloc] init];
        
        [self initForObserving];
        
        JSB_INFO(@"did -init, containerID: %lu", (unsigned long)_containerID);
    }
    return self;
}

- (void)dealloc
{
    JSB_INFO(@"will -dealloc, containerID: %lu", (unsigned long)_containerID);
    
    [_cache release];
    [_invocations release];
    
    [self deallocForObserving];
    
    [super dealloc];
}

- (void)clearWebViewControllerAndCancel
{
    self.webViewController = nil;
    
    [self clearAllInvocations];
    [self cancelForObserving];
}

- (void)injectJSBridgeIntoWebView:(void (^)(BOOL))completion
{
#ifdef SiS_MESS_TEMP_LICENSE_CHECK_POINT
    SiS_MESS_TEMP_LICENSE_CHECK_POINT
#endif
    
    if (self.webViewController == nil) {
        if (completion) completion(NO);
        return;
    }
    static NSString *SiSJSBridgeContent = nil;
    if ([SiSJSBridgeContent length] == 0) {
        NSString *JSBridgePath = [SiSJSBridge filePathForSiSJSBridge];
        SiSJSBridgeContent = [[NSString alloc] initWithContentsOfFile:JSBridgePath encoding:NSUTF8StringEncoding error:NULL];
    }
    if ([SiSJSBridgeContent length] == 0) {
        if (completion) completion(NO);
        return;
    }
    [self evaluateJavaScript:SiSJSBridgeContent completionHandler:^(NSString *result, NSError *error) {
        
#ifdef SiS_MESS_TEMP_LICENSE_CHECK_POINT
        SiS_MESS_TEMP_LICENSE_CHECK_POINT
#endif
        
        if (error) { // 如出现错误后继续执行下一步evaluateJavaScript，可能会出现crash。如使用WKWebView异步注入JS时，webview已被release的情况。
            JSB_ERROR(@"did inject JSBridge in URL:📍%@, error: %@", ([self webViewURL]), error);
            if (completion) completion(NO);
            return;
        }
        JSB_INFO(@"did inject JSBridge in URL:📍%@", ([self webViewURL]));
        
        NSUInteger sessionId = _sessionID = ++gSiSJSBridgeSharedSessionId;
        NSString *init_js = [NSString stringWithFormat:
                             @"if (!sisyphe) {"
                             @" var sisyphe = new SiSJSBridgeImpl();"
                             @" sisyphe.onInit({sessionId:%lu,logType:'%@'});"
                             @"}",
                             (unsigned long)sessionId,
                             @"none" // logType
                             ];
        JSB_INFO(@"will initialize JSBridge, sessionId: %lu", (unsigned long)sessionId);
        [self evaluateJavaScript:init_js completionHandler:^(NSString *result, NSError *error) {
            if (error == nil) {
                JSB_INFO(@"did initialize JSBridge, sessionId: %lu", (unsigned long)sessionId);
            } else {
                JSB_ERROR(@"did initialize JSBridge, sessionId: %lu, error: %@", (unsigned long)sessionId, error);
            }
            if (completion) completion(error == nil);
        }];
    }];
    
    // Parameters
    if (self.WebViewController_showsWebTitle) {
        [self evaluateJavaScript:@"document.title" completionHandler:^(id  _Nullable result, NSError * _Nullable error) {
            if ([result isKindOfClass:[NSString class]]) {
                self.webViewController.title = result;
            }
        }];
    }
}

- (void)evaluateJavaScript:(NSString *)javaScriptString completionHandler:(nullable void (^)(_Nullable id result, NSError * _Nullable error))completionHandler
{
    if ([self.webViewController.sis_webView isKindOfClass:[WKWebView class]]) {
        WKWebView *webView = self.webViewController.sis_webView;
        [webView evaluateJavaScript:javaScriptString completionHandler:completionHandler];
    } else {
        if (completionHandler) {
            completionHandler(nil, [NSError errorWithDomain:@"SiSJSBridgeErrorDomain" code:-1 userInfo:nil]);
        }
    }
}

- (nullable NSURL *)webViewURL
{
    if ([self.webViewController.sis_webView isKindOfClass:[WKWebView class]]) {
        WKWebView *webView = self.webViewController.sis_webView;
        return webView.URL;
    } else {
        return nil;
    }
}

#pragma mark - Events

- (void)notifyWithEvent:(NSString *)event parameters:(NSDictionary *)parameters
{
    [self notifyWithEvent:event params:parameters];
}

#pragma mark - Parameters

- (void)setWebViewController_defaultTitle:(NSString *)WebViewController_defaultTitle
{
    if (_WebViewController_defaultTitle == WebViewController_defaultTitle) {
        return;
    }
    
    [_WebViewController_defaultTitle release];
    _WebViewController_defaultTitle = [WebViewController_defaultTitle copy];
    
    if ([self.webViewController.title length] == 0) {
        self.webViewController.title = _WebViewController_defaultTitle;
    }
}

#pragma mark - Info

- (NSString *)APIVersion
{
    return SiSJSBridgeVersion;
}

- (BOOL)webURL:(NSURL *)webURL hasPermission:(NSString *)action forFunction:(NSString *)function
{
    return YES;
}

#pragma mark - Handling

- (BOOL)string1:(NSString *)str1 isEqualToString2:(NSString *)str2
{
    if ([str1 compare:str2 options:NSCaseInsensitiveSearch] == NSOrderedSame) {
        return YES;
    } else {
        return NO;
    }
}

- (BOOL)canHandleURL:(NSURL *)URL
{
    NSString *scheme = [URL scheme];
    if (scheme == nil) {
        return NO;
    }
    if ([self string1:scheme isEqualToString2:SiS_JSBRIDGE_URL_SCHEME]) {
        return YES;
    } else {
        return NO;
    }
}

- (void)handleURL:(NSURL *)URL
{
    NSString *scheme = [URL scheme];
    if ([self string1:scheme isEqualToString2:SiS_JSBRIDGE_URL_SCHEME]) {
        NSString *action = [URL host];
        if ([self string1:action isEqualToString2:@"invoke"]) {
            [self invokeWithURL:URL];
        } else if ([self string1:action isEqualToString2:@"on"]) {
            [self observeWithURL:URL];
        }
    }
}

- (void)invokeWithURL:(NSURL *)URL
{
    // 解析invoke的URL
    NSArray *pathComponents = [URL pathComponents];
    NSString *function = nil;
    for (NSString *component in pathComponents) {
        if ([component length] > 0 && ![component isEqualToString:@"/"]) {
            function = component;
            break;
        }
    }
    if (function) {
        NSDictionary *queryDictionary = [URL sisQueryDictionary];
        NSString *sessionId = [queryDictionary objectForKey:@"ssid"];
        NSString *invokeId = [queryDictionary objectForKey:@"cbid"];
        NSString *paramString = [queryDictionary objectForKey:@"param"];
        NSDictionary *paramDictionary = nil;
        if (paramString) {
            
            [paramString stringByRemovingPercentEncoding];
#pragma clang diagnostic push
#pragma clang diagnostic ignored "-Wdeprecated-declarations"
            paramString = [paramString stringByReplacingPercentEscapesUsingEncoding:NSUTF8StringEncoding];
#pragma clang diagnostic pop
            NSData *paramData = [paramString dataUsingEncoding:NSUTF8StringEncoding];
            if (paramData) {
                paramDictionary = [NSJSONSerialization JSONObjectWithData:paramData options:kNilOptions error:NULL];
            }
        }
        
        JSB_INFO(@"(S:%@, I:%@) invoke will start, function: [%@]", sessionId, invokeId, function);
        // 调用本地接口
        [self invokeWithFunction:function params:paramDictionary pageId:sessionId invokeId:invokeId callbackCompletion:^(id  _Nonnull identifier, NSDictionary * _Nullable parameters) {
            // 过程中的自定义回调
            // 将回调到SiSJSBridge
            
            // 拼接回调需要的JavaScript执行代码
            NSMutableDictionary *resDictionary = [NSMutableDictionary dictionary];
            if (parameters) {
                [resDictionary addEntriesFromDictionary:parameters];
            }
            if (identifier) {
                [resDictionary setObject:identifier forKey:@"callbackId"];
            }
            if (sessionId) {
                [resDictionary setObject:sessionId forKey:@"sessionId"];
            }
            if (invokeId) {
                [resDictionary setObject:invokeId forKey:@"invokeId"];
            }
            
            // 序列化
            NSString *JSONString = nil;
            do {
                if ([NSJSONSerialization isValidJSONObject:resDictionary] == NO) {
                    break;
                }
                NSData *JSONData = [NSJSONSerialization dataWithJSONObject:resDictionary options:kNilOptions error:NULL];
                if (JSONData == nil) {
                    break;
                }
                JSONString = [[[NSString alloc] initWithData:JSONData encoding:NSUTF8StringEncoding] autorelease];
            } while (0);
            
            NSString *callback_js = nil;
            if (JSONString) {
                // 序列化成功
                callback_js = [NSString stringWithFormat:@"sisyphe.onCallback(%@);", JSONString];
                
                JSB_INFO(@"(S:%@, I:%@) invoke will callback, function: [%@], callbackId: %@, values: %@",
                        sessionId, invokeId,
                        function,
                        identifier, JSONString
                        );
            } else {
                // 序列化失败
                NSString *errorMessage = kSiSJSBridgeErrMsgSerializeFailed;
                callback_js = [NSString stringWithFormat:
                               @"sisyphe.onCallback({"
                               @"\"errMsg\":\"%@\","        // errMsg
                               @"\"sessionId\":\"%@\","     // sessionId
                               @"\"callbackId\":\"%@\","    // callbackId
                               @"\"invokeId\":\"%@\","      // invokeId
                               @"});",
                               errorMessage,
                               sessionId,
                               identifier,
                               invokeId];
                
                JSB_ERROR(@"(S:%@, I:%@) invoke will callback, function: [%@], callbackId: %@, errorMessage: %@",
                         sessionId, invokeId,
                         function,
                         identifier, errorMessage
                         );
            }
            
            // Callback to WebView
            [self evaluateJavaScript:callback_js completionHandler:^(id  _Nullable result, NSError * _Nullable error) {
                if (error) {
                    JSB_ERROR(@"(S:%@, I:%@) invoke did callback, function: [%@], callbackId: %@, error: %@",
                             sessionId, invokeId,
                             function, identifier,
                             error
                             );
                } else {
                    JSB_INFO(@"(S:%@, I:%@) invoke did callback, function: [%@], callbackId: %@",
                            sessionId, invokeId,
                            function, identifier
                            );
                }
            }];
        } completionHandler:^(id  _Nullable ret, NSString * _Nonnull errorMessage, NSDictionary * _Nullable ex) {
            // 本地接口执行完毕
            // 将回调到SiSJSBridge
            
            // 拼接回调需要的JavaScript执行代码
            NSMutableDictionary *resDictionary = [NSMutableDictionary dictionary];
            if (ret) {
                [resDictionary setObject:ret forKey:@"ret"];
            }
            if (errorMessage) {
                [resDictionary setObject:errorMessage forKey:@"errMsg"];
            }
            if (ex) {
                [resDictionary addEntriesFromDictionary:ex];
            }
            if (sessionId) {
                [resDictionary setObject:sessionId forKey:@"sessionId"];
            }
            if (invokeId) {
                [resDictionary setObject:invokeId forKey:@"invokeId"];
            }
            
            // 序列化
            NSString *JSONString = nil;
            do {
                if ([NSJSONSerialization isValidJSONObject:resDictionary] == NO) {
                    break;
                }
                NSData *JSONData = [NSJSONSerialization dataWithJSONObject:resDictionary options:kNilOptions error:NULL];
                if (JSONData == nil) {
                    break;
                }
                JSONString = [[[NSString alloc] initWithData:JSONData encoding:NSUTF8StringEncoding] autorelease];
            } while (0);
            
            NSString *callback_js = nil;
            if (JSONString) {
                // 序列化成功
                callback_js = [NSString stringWithFormat:@"sisyphe.onCallback(%@);", JSONString];
                
                if (![ret isKindOfClass:[NSNumber class]]) {
                    JSB_WARN(@"(S:%@, I:%@) invoke will complete, but .ret is not a number, function: [%@], ret: %@, errorMessage: %@, values: %@",
                            sessionId, invokeId,
                            function,
                            ret, errorMessage, JSONString
                            );
                } else if ([ret integerValue] != 0) {
                    JSB_ERROR(@"(S:%@, I:%@) invoke will complete, function: [%@], ret: %@, errorMessage: %@, values: %@",
                             sessionId, invokeId,
                             function,
                             ret, errorMessage, JSONString
                             );
                } else {
                    JSB_INFO(@"(S:%@, I:%@) invoke will complete, function: [%@], ret: %@, errorMessage: %@",
                            sessionId, invokeId,
                            function,
                            ret, errorMessage
                            );
                }
            } else {
                // 序列化失败
                errorMessage = kSiSJSBridgeErrMsgSerializeFailed;
                callback_js = [NSString stringWithFormat:
                               @"sisyphe.onCallback({"
                               @"\"errMsg\":\"%@\","        // errMsg
                               @"\"sessionId\":\"%@\","     // sessionId
                               @"\"invokeId\":\"%@\","      // invokeId
                               @"});",
                               errorMessage,
                               sessionId,
                               invokeId];
                
                JSB_ERROR(@"(S:%@, I:%@) invoke will complete, function: [%@], ret: %@, errorMessage: %@",
                         sessionId, invokeId,
                         function,
                         ret, errorMessage
                         );
            }
            
            // Callback to WebView
            [self evaluateJavaScript:callback_js completionHandler:^(id  _Nullable result, NSError * _Nullable error) {
                if (error) {
                    JSB_ERROR(@"(S:%@, I:%@) invoke did complete, function: [%@], error: %@",
                             sessionId, invokeId,
                             function,
                             error
                             );
                } else {
                    JSB_INFO(@"(S:%@, I:%@) invoke did complete, function: [%@]",
                            sessionId, invokeId,
                            function
                            );
                }
            }];
            [self reportInvokingWithURL:URL errorMessage:errorMessage];
        }];
    }
}

- (void)reportInvokingWithURL:(NSURL *)URL errorMessage:(NSString *)errorMessage
{
    /*
    NSURL *webURL = self.webViewController.webView.request.URL;
    NSArray *info = @[ webURL.absoluteString ? : @"",
                       URL.absoluteString ? : @"",
                       errorMessage ? : @"" ];
    SiSAddExtendedFeature(EMID_Secure_IOS_JSBridge_Invoke, info);
     */
}

- (void)observeWithURL:(NSURL *)URL
{
    // 解析invoke的URL
    NSArray *pathComponents = [URL pathComponents];
    NSString *event = nil;
    for (NSString *component in pathComponents) {
        if ([component length] > 0 && ![component isEqualToString:@"/"]) {
            event = component;
            break;
        }
    }
    if (event) {
        //NSDictionary *queryDictionary = [URL sisQueryDictionary];
        //NSString *sessionId = [queryDictionary objectForKey:@"ssid"];
        
        // Logs
        /*
         NSLog(@"====================");
         NSLog(@"on, eventName: %@", event);
         NSLog(@"sessionId: %@", sessionId);
         */
        
        // 调用本地接口
        [self observeWithEvent:event];
    }
}

@end
