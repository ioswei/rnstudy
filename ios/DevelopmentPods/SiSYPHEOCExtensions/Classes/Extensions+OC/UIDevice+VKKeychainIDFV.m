//
//  UIDevice+VKKeychainIDFV.m
//  VKKeychainIDFV
//
//  Created by Awhisper on 16/5/9.
//  Copyright © 2016年 baidu. All rights reserved.
//

#import "UIDevice+VKKeychainIDFV.h"

@implementation UIDevice (VKKeychainIDFV)

+ (NSString *)VKKeychainIDFV {
    return [[self currentDevice] VKKeychainIDFV];
}

- (NSString *)VKKeychainIDFV {
    NSString *idfv = [self VKgetIdfvFromKeyChain];
    if (idfv && idfv.length > 0 && [idfv isKindOfClass:[NSString class]]) {
        return idfv;
    } else {
        NSString *idfv = [[self identifierForVendor] UUIDString];
        idfv = [idfv stringByReplacingOccurrencesOfString:@"-" withString:@""];
        [self VKsaveIdfvToKeyChain:idfv];
        return idfv;
    }
}


- (void)removeVKKeychainIDFV {
    NSString *keychainKey = [[NSBundle mainBundle] bundleIdentifier];
    keychainKey = [keychainKey stringByAppendingString:@".VKIDFV"];
    [self VKdelete:keychainKey];
}

+ (void)removeVKKeychainIDFV {
    [[self currentDevice] removeVKKeychainIDFV];
}


- (void)VKsaveIdfvToKeyChain:(NSString *)idfv {
    NSString *keychainKey = [[NSBundle mainBundle] bundleIdentifier];
    keychainKey = [keychainKey stringByAppendingString:@".VKIDFV"];
    [self VKsave:keychainKey data:idfv];
}

- (NSString *)VKgetIdfvFromKeyChain {
    NSString *keychainKey = [[NSBundle mainBundle] bundleIdentifier];
    keychainKey = [keychainKey stringByAppendingString:@".VKIDFV"];
    NSString * idfv = [self load:keychainKey];
    return idfv;
}


- (NSMutableDictionary *)VKgetKeychainQuery:(NSString *)service {
    return [NSMutableDictionary dictionaryWithObjectsAndKeys:
            (__bridge_transfer id)kSecClassGenericPassword,(__bridge_transfer id)kSecClass,
            service, (__bridge_transfer id)kSecAttrService,
            service, (__bridge_transfer id)kSecAttrAccount,
            (__bridge_transfer id)kSecAttrAccessibleAfterFirstUnlock,(__bridge_transfer id)kSecAttrAccessible,
            nil];
}

- (void)VKsave:(NSString *)service data:(NSString *)data {
    //Get search dictionary
    NSMutableDictionary *keychainQuery = [self VKgetKeychainQuery:service];
    //Delete old item before add new item
    SecItemDelete((__bridge CFDictionaryRef)keychainQuery);
    //Add new object to search dictionary(Attention:the data format)
    NSData *archivedData = [NSKeyedArchiver archivedDataWithRootObject:data requiringSecureCoding:NO error:nil];
    [keychainQuery setObject:archivedData forKey:(__bridge_transfer id)kSecValueData];
    //Add item to keychain with the search dictionary
    SecItemAdd((__bridge CFDictionaryRef)keychainQuery, NULL);
}

- (NSString *)load:(NSString *)service {
    NSString *result;
    NSMutableDictionary *keychainQuery = [self VKgetKeychainQuery:service];
    //Configure the search setting
    [keychainQuery setObject:(id)kCFBooleanTrue forKey:(__bridge_transfer id)kSecReturnData];
    [keychainQuery setObject:(__bridge_transfer id)kSecMatchLimitOne forKey:(__bridge_transfer id)kSecMatchLimit];
    CFDataRef keyData = NULL;
    if (SecItemCopyMatching((__bridge CFDictionaryRef)keychainQuery, (CFTypeRef *)&keyData) == noErr) {
        @try {
            result = [NSKeyedUnarchiver unarchivedObjectOfClass:[NSString class]
                                                       fromData:(__bridge_transfer NSData *)keyData
                                                          error:nil];
        } @catch (NSException *e) {
            NSLog(@"Unarchive of %@ failed: %@", service, e);
        } @finally {
        }
    }
    return result;
}

- (void)VKdelete:(NSString *)service {
    NSMutableDictionary *keychainQuery = [self VKgetKeychainQuery:service];
    SecItemDelete((__bridge CFDictionaryRef)keychainQuery);
}
@end
