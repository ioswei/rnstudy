import {
  StyleSheet,
  Text,
  View,
  TouchableOpacity,
  Platform,
  SafeAreaView,
  StatusBar,
  Modal,
} from "react-native";
import FunctionModule from "../../native_modules/FunctionModule.ts";
import SafeDefault from "../assets/images/settings/safe_default.svg";
import LockDefault from "../assets/images/settings/lock_default.svg";
import ChevronRightDefault from "../assets/images/settings/chevron_right_default.svg";
import SettingGenalDefault from "../assets/images/settings/setting_genal_default.svg";
import HelpLine from "../assets/images/settings/help_line.svg";
import CooperateDefault from "../assets/images/settings/cooperate_default.svg";
import InfoLine from "../assets/images/settings/info_line.svg";
import HappyDefault from "../assets/images/settings/happy_default.svg";
import Router from "../components/Router.ts";
import RouteInterface from "../../native_modules/RouteModule.ts";
import ActionBarView from "../components/ActionBarView.tsx";
import { useState } from "react";

const Settings = (props: { id?: string }) => {
  const [modalVisible, setModalVisible] = useState(false);
  const settingList = [
    {
      text: "账号安全",
      icon: <SafeDefault />,
      route: Router.accountSecurity,
      params: {
        personalHomepageUserCode: "",
        personalHomepageUserName: "",
      },
    },
    {
      text: "隐私设置",
      icon: <LockDefault />,
      route: Router.settingPrivacy,
      params: {},
    },
    {
      text: "通用设置",
      icon: <SettingGenalDefault />,
      route: Router.settingGeneral,
      params: {},

      hasDivider: true,
    },
    {
      text: "帮助与反馈",
      icon: <HelpLine />,
      route: Router.helperRouteCompose,
      params: {},
    },
    Platform.OS === "ios"
      ? {
          text: "去给好评",
          icon: <HappyDefault />,
          route: Router.rating,
          params: {},
        }
      : {},
    {
      text: "关于我们",
      icon: <InfoLine />,
      route: Router.aboutUs,
      params: {},

      hasDivider: true,
    },
    {
      text: "批量采购",
      icon: <CooperateDefault />,
      route: Platform.OS == "android" ? Router.bulkPurchaseAndroid : Router.bulkPurchase,
      params: {
        url: FunctionModule.getWebAPIHost() + "/custom.html?id=156",
      },
    },
  ];

  return (
    <View style={{ flex: 1 }}>
      <SafeAreaView style={{ flex: 1 }}>
        <ActionBarView
          title="设置"
          color="rgba(0, 0, 0, 0.9)"
          backgroundColor="#ffffff"
        ></ActionBarView>
        <View
          style={{
            flex: 1,
            backgroundColor: "#F7F7F7",
          }}
        >
          {Platform.OS === "android" && <StatusBar backgroundColor="#ffffff" barStyle={"dark-content"} />}
          <View style={styles.setting}>
            <View style={styles.cellParent}>
              {settingList
                .filter((f) => !!f.route)
                .map((item) => {
                  return (
                    <TouchableOpacity
                      key={item.text}
                      onPress={() => {
                        RouteInterface.navigate(item.route!, item.params);
                      }}
                    >
                      <View style={[styles.cell, styles.cellFlexBox]}>
                        <View style={[styles.title, styles.cellFlexBox]}>
                          {item.icon}
                          <Text style={styles.text}>{item.text}</Text>
                        </View>
                        <View style={[styles.more, styles.moreFlexBox]}>
                          <ChevronRightDefault />
                        </View>
                      </View>
                      {item?.hasDivider && (
                        <View style={[styles.divider, styles.moreFlexBox]}>
                          <View style={styles.line} />
                        </View>
                      )}
                    </TouchableOpacity>
                  );
                })}
            </View>
          </View>
          {props && !!props.id && (
            <TouchableOpacity
              onPress={() => {
                setModalVisible(true);
              }}
              style={styles.footer}
            >
              <Text style={styles.logout}>退出登录</Text>
            </TouchableOpacity>
          )}
        </View>
      </SafeAreaView>
      <Modal
        visible={modalVisible}
        animationType="fade"
        transparent={true}
        onRequestClose={() => {
          setModalVisible(!modalVisible);
        }}
        statusBarTranslucent
      >
        <View
          style={{
            flex: 1,
            backgroundColor: "rgba(0,0,0,0.5)",
            flexDirection: "column",
            alignItems: "center",
            justifyContent: "center",
            paddingHorizontal: 32,
          }}
        >
          <View style={styles.dialog}>
            <View style={styles.titleDescription}>
              <Text style={styles.modalTitle}>退出确认</Text>
              <Text style={styles.description}>确定退出登录吗？</Text>
            </View>
            <View style={styles.buttonArea}>
              <TouchableOpacity
                style={[styles.outlineButton, styles.buttonFlexBox]}
                onPress={() => {
                  setModalVisible(false);
                }}
              >
                <Text style={[styles.action, styles.actionTypo]}>取消</Text>
              </TouchableOpacity>
              <TouchableOpacity
                style={[styles.boxButton, styles.buttonFlexBox]}
                onPress={() => {
                  FunctionModule.logout(() => {
                    setModalVisible(false);
                    RouteInterface.back();
                  });
                }}
              >
                <Text style={[styles.action1, styles.actionTypo]}>确定</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </Modal>
    </View>
  );
};

const styles = StyleSheet.create({
  cellFlexBox: {
    gap: 8,
    alignItems: "center",
    flexDirection: "row",
  },
  moreFlexBox: {
    alignItems: "center",
  },
  text: {
    fontSize: 14,
    lineHeight: 20,
    color: "rgba(0, 0, 0, 0.9)",
    textAlign: "center",
  },
  title: {
    flex: 1,
  },
  more: {
    flexDirection: "row",
    alignItems: "center",
  },
  cell: {
    height: 44,
  },
  line: {
    borderStyle: "solid",
    borderColor: "#F0F0F0",
    borderTopWidth: 0.5,
    height: 1,
    alignSelf: "stretch",
  },
  divider: {
    justifyContent: "center",
    marginVertical: 12,
  },
  setting: {
    backgroundColor: "#F7F7F7",
    paddingHorizontal: 12,
    paddingVertical: 12,
  },
  cellParent: {
    flexDirection: "column",
    justifyContent: "flex-start",
    paddingVertical: 12,
    paddingHorizontal: 16,
    borderRadius: 4,
    backgroundColor: "#FFFFFF",
  },
  footer: {
    position: "absolute",
    bottom: 35,
    flexDirection: "row",
    justifyContent: "center",
    alignItems: "center",
    paddingHorizontal: 12,
  },
  logout: {
    borderRadius: 4,
    borderWidth: 1,
    borderColor: "#046626",
    color: "#046626",
    fontSize: 16,
    fontWeight: "500",
    lineHeight: 22,
    paddingVertical: 9,
    width: "100%",
    textAlign: "center",
  },

  buttonFlexBox: {
    paddingVertical: 0,
    paddingHorizontal: 24,
    justifyContent: "center",
    alignItems: "center",
    overflow: "hidden",
    height: 40,
    borderRadius: 4,
    flexDirection: "row",
    flex: 1,
  },
  actionTypo: {
    textAlign: "center",
    fontSize: 16,
    lineHeight: 22,
    fontFamily: "PingFang SC",
    fontWeight: "500",
  },
  modalTitle: {
    fontSize: 18,
    lineHeight: 26,
    textAlign: "left",
    fontFamily: "PingFang SC",
    fontWeight: "500",
    color: "rgba(0, 0, 0, 0.9)",
    alignSelf: "stretch",
  },
  description: {
    fontSize: 14,
    lineHeight: 22,
    textAlign: "left",
    color: "rgba(0, 0, 0, 0.9)",
    fontFamily: "PingFang SC",
    alignSelf: "stretch",
  },
  titleDescription: {
    gap: 4,
    alignSelf: "stretch",
  },
  action: {
    color: "rgba(0, 0, 0, 0.9)",
    textAlign: "center",
    fontSize: 16,
  },
  outlineButton: {
    borderStyle: "solid",
    borderColor: "#f0f0f0",
    borderWidth: 1,
  },
  action1: {
    color: "#fff",
  },
  boxButton: {
    backgroundColor: "#046626",
  },
  buttonArea: {
    gap: 12,
    flexDirection: "row",
    alignSelf: "stretch",
  },
  dialog: {
    borderRadius: 8,
    backgroundColor: "#fff",
    width: "100%",
    padding: 24,
    gap: 24,
  },
});

export default Settings;
