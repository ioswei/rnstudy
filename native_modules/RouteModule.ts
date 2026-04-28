/**
 * React Native 跳转 Native 路由类
 */
import { NativeModules } from "react-native";

const { Route } = NativeModules;

interface RouteInterface {
  /**
   * ReactNative 跳转 Native 页面
   * @param path Native 路由
   * @param query
   */
  navigate(path: string, query: Object | undefined): boolean;

  /**
   * ReactNative 跳转 ReactNative 页面
   * @param module ReactNative 模块名
   * @param initialProperties
   */
  push(module: string, initialProperties?: Object | null): void;

  present(module: string, initialProperties: Object): void;

  back(): void;
}

export default Route as RouteInterface;
