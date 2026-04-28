import React from 'react';
import {Dimensions, FlatList, Image, SafeAreaView, StyleSheet, Text, TouchableOpacity, View} from 'react-native';
import {Double} from 'react-native/Libraries/Types/CodegenTypes';
import Route from '../../native_modules/RouteModule.ts';
import Module from '../components/Module.ts';

const DATA = [
    {
        title: '啦啦啦啦',
        area: '+86',
        phone: '1888324553',
        detail: '背景背景是对法律框架阿里客服离开家啊三六九等分离开家时对方',
        default: true,
    },
    {
        title: '改撒地方',
        area: '+86',
        phone: '18883145245',
        detail: '时代峰峻看啦解放啦老师开发定金',
        default: false,
    },
];

type sectionModel = {
    provinceId: string;
    addressee: string;
    lat: Double;
    address: string;
    provinceName: string;
    addressId: string;
    areaName: string;
    areaCode: string;
    defaultSelected: Boolean;
    isDefault: Boolean;
    areaId: string;
    cityId: string;
    cityName: string;
    lng: Double;
    telephone: string;
}

type Prop = {
    data: [sectionModel];
}

const AddressSection: React.FC<sectionModel> = ({
                                                    addressee,
                                                    telephone,
                                                    address,
                                                    isDefault,
                                                }) => {
    return (
        <View style={styles.section}>
            <View style={styles.sectionMain}>
                <View style={styles.sectionTitles}>
                    <Text style={[styles.sectionTitleStyle]}>{addressee}</Text>
                    <Text style={[styles.sectionTitleStyle, styles.sectionArea]}>+86</Text>
                    <Text style={[styles.sectionTitleStyle]}>{telephone}</Text>
                </View>
                <View style={{flexDirection: 'row', alignItems: 'center', flexWrap: 'wrap'}}>
                    {isDefault && (
                        <View style={styles.defaultTag}>
                            <Text style={styles.defaultTagText}>默认</Text>
                        </View>
                    )}
                    <Text style={styles.sectionDesc}>
                        {isDefault && (
                            <Text style={{color: 'transparent'}}>默认{' '.repeat(6)}</Text>
                        )}
                        {address}
                    </Text>
                </View>
            </View>
            <Image source={{uri: 'ic_more_gray'}} style={styles.sectionArrow}/>
        </View>
    );
};

const AddressManagerList: React.FC<Prop> = (props: Prop) => {

    const {width} = Dimensions.get('window');
    const listWidth = width - 20; // 屏幕宽度减去20px

    const addTouchPressed = () => {
        //跳转添加
        Route.push(Module.AddAddressView, {});
    };

    return (
        <SafeAreaView style={styles.container}>
            <FlatList
                data={props.data}
                keyExtractor={item => item.telephone}
                renderItem={({item}) => (
                    <AddressSection {...item} />
                )}
                style={{width: listWidth}}
            />
            <View style={styles.bottomButton}>
                <TouchableOpacity style={{height: '100%'}} onPress={addTouchPressed}>
                    <Text style={styles.bottomButtonText}>新增地址</Text>
                </TouchableOpacity>
            </View>
        </SafeAreaView>
    );
};

const styles = StyleSheet.create({
    container: {
        // 页面
        flex: 1,
        justifyContent: 'flex-start',
        alignItems: 'center',
        backgroundColor: '#fafafa',
    },
    section: {
        backgroundColor: '#ffffff',
        padding: 16,
        marginVertical: 8,
        justifyContent: 'space-between',
        alignItems: 'center',
        flexDirection: 'row',
    },
    sectionMain: {
        justifyContent: 'flex-start',
        alignItems: 'flex-start',
        marginRight: 20,
        flex: 1,
    },
    sectionArrow: {
        width: 14,
        height: 14,
    },
    sectionTitles: {
        justifyContent: 'space-between',
        alignItems: 'center',
        flexDirection: 'row',
        marginBottom: 10,
    },
    sectionArea: {
        marginLeft: 12,
        marginRight: 6,
    },
    sectionTitleStyle: {
        fontWeight: 500,
        fontSize: 14,
    },
    sectionDesc: {
        fontSize: 12,
        color: '#7a7a7a',
        lineHeight: 20,
    },
    defaultTag: {
        backgroundColor: '#EDF3EF',
        borderColor: '#046626',
        borderWidth: 1,
        borderRadius: 8,
        paddingHorizontal: 5,
        position: 'absolute',
        top: 2,
    },
    defaultTagText: {
        color: '#046626',
        fontSize: 12,
    },
    nav: {
        //导航

    },
    bottomButton: {
        // 底部按钮
        height: 44,
        width: '90%',
        borderRadius: 4,
        backgroundColor: '#046626',
        margin: 'auto',
    },
    bottomButtonText: {
        color: '#ffffff',
        margin: 'auto',
    },
});

export default AddressManagerList;
