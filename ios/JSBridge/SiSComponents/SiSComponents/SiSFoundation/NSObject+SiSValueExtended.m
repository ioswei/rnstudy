//
//  NSObject+SiSValueExtended.m
//  SiSSecure
//
//  Created by SiSYPHE on 4/29/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import "NSObject+SiSValueExtended.h"

#pragma mark

NSNumber *SiSNumberValue(id object, NSNumber *defaultValue)
{
    if ([object isKindOfClass:[NSNumber class]]) {
        return object;
    } else {
        return defaultValue;
    }
}

NSString *SiSStringValue(id object, NSString *defaultValue)
{
    if ([object isKindOfClass:[NSString class]]) {
        return object;
    } else {
        return defaultValue;
    }
}

NSDictionary *SiSDictionaryValue(id object, NSDictionary *defaultValue)
{
    if ([object isKindOfClass:[NSDictionary class]]) {
        return object;
    } else {
        return defaultValue;
    }
}

NSArray *SiSArrayValue(id object, NSArray *defaultValue)
{
    if ([object isKindOfClass:[NSArray class]]) {
        return object;
    } else {
        return defaultValue;
    }
}

NSData *SiSDataValue(id object, NSData *defaultValue)
{
    if ([object isKindOfClass:[NSData class]]) {
        return object;
    } else {
        return defaultValue;
    }
}

#pragma mark

double SiSDoubleValue(id object, double defaultValue)
{
    if ([object respondsToSelector:@selector(doubleValue)]) {
        return [object doubleValue];
    } else {
        return defaultValue;
    }
}

float SiSFloatValue(id object, float defaultValue)
{
    if ([object respondsToSelector:@selector(floatValue)]) {
        return [object floatValue];
    } else {
        return defaultValue;
    }
}

int SiSIntValue(id object, int defaultValue)
{
    if ([object respondsToSelector:@selector(intValue)]) {
        return [object intValue];
    } else {
        return defaultValue;
    }
}

NSInteger SiSIntegerValue(id object, NSInteger defaultValue)
{
    if ([object respondsToSelector:@selector(integerValue)]) {
        return [object integerValue];
    } else {
        return defaultValue;
    }
}

long long SiSLongLongValue(id object, long long defaultValue)
{
    if ([object respondsToSelector:@selector(longLongValue)]) {
        return [object longLongValue];
    } else {
        return defaultValue;
    }
}

BOOL SiSBoolValue(id object, BOOL defaultValue)
{
    if ([object respondsToSelector:@selector(boolValue)]) {
        return [object boolValue];
    } else {
        return defaultValue;
    }
}
