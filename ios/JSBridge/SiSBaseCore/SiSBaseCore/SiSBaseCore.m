//
//  SiSBaseCore.m
//  SiSBaseCore
//
//  Created by SiSYPHE on 2022/6/15.
//

#import "SiSBaseCore.h"

#ifndef SiSBASECORE_SDK_PVERSION
#define SiSBASECORE_SDK_PVERSION 1
#endif

#ifndef SiSBASECORE_SDK_CVERSION
#define SiSBASECORE_SDK_CVERSION 0
#endif

#ifndef SiSBASECORE_SDK_HVERSION
#define SiSBASECORE_SDK_HVERSION 0
#endif

#ifndef SiSBASECORE_SDK_TVERSION
#define SiSBASECORE_SDK_TVERSION 0
#endif


@implementation SiSBaseCore

static NSString *SiS_CustomBase_Flag(SiSBaseCoreLogLevels logLevel){
    switch (logLevel) {
        case SiSBaseCoreLogLevelDebug:
            return @"▶️";
            break;
        case SiSBaseCoreLogLevelWarn:
            return @"⚠️";
            break;
        case SiSBaseCoreLogLevelError:
            return @"❌";
            break;
        default:
            return @"➖";
            break;
    }
}

#pragma mark - Setter & Getter
static SiSBaseCoreLoggerRep gSiSBaseCoreLoggerRep = NULL;
+(SiSBaseCoreLoggerRep)SiSBaseCoreLoggerRep{
    return gSiSBaseCoreLoggerRep;
}

+ (void)setSiSBaseCoreLoggerRep:(SiSBaseCoreLoggerRep)SiSBaseCoreLoggerRep {
    gSiSBaseCoreLoggerRep = SiSBaseCoreLoggerRep;
}

static SiSBaseCoreLogLevels gSiSBaseLogOptions = SiSBaseCoreLogLevelNone;
+ (void)setSiSLogOptions:(SiSBaseCoreLogLevels)SiSLogOptions{
    gSiSBaseLogOptions = SiSLogOptions;
}

+ (SiSBaseCoreLogLevels)SiSLogOptions{
    return gSiSBaseLogOptions;
}

static BOOL gAllowBaseCoreLogFilter = YES;
+(BOOL)allowBaseCoreLogFilter{
    return gAllowBaseCoreLogFilter;
}
+ (void)setAllowBaseCoreLogFilter:(BOOL)allowBaseCoreLogFilter{
    gAllowBaseCoreLogFilter = allowBaseCoreLogFilter;
}

#pragma mark - Init
+ (SiSBaseCore *)shareBaseCore{
    static SiSBaseCore *gSiSSpareBase = nil;
    static dispatch_once_t onceToken;
    dispatch_once(&onceToken, ^{
        gSiSSpareBase = [[SiSBaseCore alloc] init];
    });
    return gSiSSpareBase;
}

- (instancetype)init
{
    self = [super init];
    if (self) {
        NSString *libraryPath = NSSearchPathForDirectoriesInDomains(NSLibraryDirectory, NSUserDomainMask, YES).firstObject;
        self.workSpace = [libraryPath stringByAppendingPathComponent:@"SiS"];
        self.userDefault = [NSUserDefaults standardUserDefaults];
    }
    return self;
}

+ (void)traceWithLevel:(SiSBaseCoreLogLevels)logLevel moduleName:(const char *)moduleName fileName:(const char *)fileName lineNumber:(int)lineNumber funcName:(const char *)funcName message:(NSString *)message {
    if (NULL != gSiSBaseCoreLoggerRep) {
        (*gSiSBaseCoreLoggerRep)(logLevel, moduleName, fileName, lineNumber, funcName, message);
    }
}

+ (void)printWithLevel:(SiSBaseCoreLogLevels)logLevel moduleName:(NSString *)moduleName className:(NSString *)className message:(NSString *)message {
#if SiS_LOG_ENABLED
    if (!gAllowBaseCoreLogFilter || (logLevel & gSiSBaseLogOptions)){
        NSLog(@"%@ [%@] -> [class:%@] %@", SiS_CustomBase_Flag(logLevel), moduleName, className, message);
    }
#endif
}

@end
