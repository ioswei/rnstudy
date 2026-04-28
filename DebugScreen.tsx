import React, {useState} from "react";
import {Alert, Image, Platform, SafeAreaView, ScrollView, StyleSheet, Text, TouchableOpacity, View,} from "react-native";
import BaseModule from "./native_modules/BaseModule";
import Route from "./native_modules/RouteModule";
import Module from "./js/components/Module";

function environmentName(environment: number): string {
  //0: test, 1: large, 2: preProd, 3: prod
  switch (environment) {
    case 0:
      return "test";
    case 1:
      return "large";
    case 2:
      return "preProd";
    case 3:
      return "prod";
    default:
      return "未知";
  }
}

const DebugScreen: React.FC = () => {
  const [update, setUpdate] = useState(0); // arbitrary state

  const loginAlert = () =>
      Alert.alert("已登录", "", [
        {text: "OK", onPress: () => console.log("OK Pressed")},
      ]);
  return (
      <SafeAreaView style={styles.container}>
        <ScrollView style={styles.scrollView}>
          <Image source={{uri: "tab_s"}} style={styles.icon}/>
          <TouchableOpacity
              onPress={() => {
                Route.navigate("routeQAboutVC", {});
              }}
          >
            <View style={styles.sectionContainer}>
              <Text style={styles.sectionTitle}>路由</Text>
              <Text style={styles.sectionDescription}>
                调用Native Router方法跳转到任意Native页面，默认为‘关于我们’。
              </Text>
            </View>
          </TouchableOpacity>
          <TouchableOpacity
              onPress={() => {
                Route.push(Module.IndexView, {});
              }}
          >
            <View style={styles.sectionContainer}>
              <Text style={styles.sectionTitle}>RN路由</Text>
              <Text style={styles.sectionDescription}>
                跳转到任意已注册的RN Module页面，默认为 React Native 官方demo。
              </Text>
            </View>
          </TouchableOpacity>
          <TouchableOpacity
              onPress={() => {
                const result = BaseModule.login();
                if (result) {
                  loginAlert();
                  console.log("已登录。");
                } else {
                  console.log("未登录状态下，调起登录页面。");
                }
              }}
          >
            <View style={styles.sectionContainer}>
              <Text style={styles.sectionTitle}>登录</Text>
              <Text style={styles.sectionDescription}>
                未登录状态下，调起登录页面。
              </Text>
            </View>
          </TouchableOpacity>
          {Platform.OS === "ios" && (
              <TouchableOpacity
                  onPress={() => {
                    const value = BaseModule.integerForKey("environment");
                    console.log("当前环境: ", environmentName(value));
                    switch (value) {
                      case 0:
                        BaseModule.set(1, "environment");
                        break;
                      case 1:
                        BaseModule.set(2, "environment");
                        break;
                      case 2:
                        BaseModule.set(3, "environment");
                        break;
                      case 3:
                        BaseModule.set(0, "environment");
                        break;
                      default:
                        BaseModule.set(0, "environment");
                        break;
                    }
                    console.log(
                        "切换环境: ",
                        environmentName(BaseModule.integerForKey("environment"))
                    );
                    setUpdate(update + 1);
                  }}
              >
                <View style={styles.sectionContainer}>
                  <Text style={styles.sectionTitle}>环境</Text>
                  <Text style={styles.sectionDescription}>
                    当前环境:{" "}
                    {environmentName(BaseModule.integerForKey("environment"))}。
                  </Text>
                </View>
              </TouchableOpacity>
          )}
          <TouchableOpacity
              onPress={() => {
                const result = BaseModule.login();
                if (result) {
                } else {
                  Route.push(Module.AccountSecurityView, {});
                }
              }}
          >
            <View style={styles.sectionContainer}>
              <Text style={styles.sectionTitle}>账号安全</Text>
              <Text style={styles.sectionDescription}>跳转到账号安全。</Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity
              onPress={() => {
                Route.push(Module.AddressManagerList, {});
              }}
          >
            <View style={styles.sectionContainer}>
              <Text style={styles.sectionTitle}>地址管理</Text>
              <Text style={styles.sectionDescription}>地址管理RN</Text>
            </View>
          </TouchableOpacity>

        <TouchableOpacity
          onPress={() => {
            Route.push(Module.PersonalInfoList, {});
          }}
        >
          <View style={styles.sectionContainer}>
            <Text style={styles.sectionTitle}>个人信息查询</Text>
            <Text style={styles.sectionDescription}>个人信息查询RN</Text>
          </View>
        </TouchableOpacity>

        <TouchableOpacity
          onPress={() => {
            Route.push(Module.PrivacySettingsView, {});
          }}
        >
          <View style={styles.sectionContainer}>
            <Text style={styles.sectionTitle}>隐私设置</Text>
            <Text style={styles.sectionDescription}>隐私设置RN</Text>
          </View>
        </TouchableOpacity>

      </ScrollView>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: "center",
    alignItems: "center",
    backgroundColor: "#f7f7f7",
  },
  icon: {
    width: 100,
    height: 100,
    alignSelf: "center",
    marginVertical: 20,
  },
  scrollView: {
    width: "100%",
  },
  sectionContainer: {
    height: 88,
    flexDirection: "row",
    padding: 24,
    backgroundColor: "white",
    marginHorizontal: 16,
    marginVertical: 10,
    borderRadius: 8,
    alignItems: "center",
  },
  sectionTitle: {
    flex: 2,
    fontWeight: "400",
    fontSize: 18,
  },
  sectionSpacer: {
    flexGrow: 0.5,
  },
  sectionDescription: {
    flex: 4,
    color: "dimgrey",
  },
});

export default DebugScreen;
