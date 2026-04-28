/**
 * This exposes the native CalendarModule module as a JS module. This has a
 * function 'createCalendarEvent' which takes the following parameters:
 *
 * 1. String name: A string representing the name of the event
 * 2. String location: A string representing the location of the event
 */
import { NativeModules } from 'react-native';

type Callback = (result: string) => void;

const { RNBaseModule } = NativeModules;

interface BaseInterface {

    integerForKey(key: string): number;

    set(value: any, forKey: string): void;

    // 注销账号
    cancelAccount(): null;

    getVersion(): string;

    /**
     * 通用偏好存储
     * @param key
     * @param value
     */
    save(key: string, value: any): void;

    /**
     * 通用偏好获取
     * @param key
     * @param callback
     */
    get(key: string, callback: Callback): void;
}

export default RNBaseModule as BaseInterface;
