import React, {useEffect} from 'react';
import {FlatList, SafeAreaView, StyleSheet, View} from 'react-native';
import ActionBarView from '../components/ActionBarView.tsx';
import Http from '../network/http/Http.ts';
import IntegralProductResponse from '../network/response/IntegralProductResponse.ts';
import Api from '../network/api/system/Api.ts';
import IntegralProductRequest from '../network/response/request/IntegralProductRequest.ts';
import integralProductResponse from "../network/response/IntegralProductResponse.ts";

const doGetIntegralProductResponse = async (integralProductRequest: IntegralProductRequest) =>
    Http.post<IntegralProductResponse>(Api.getIntegralProductList, integralProductRequest);

const integralProductRequest: IntegralProductRequest = {
    integralShopCategoryIds: [],
    orderBy: '',
    pageNum: 1,
    pageSize: 10,
    queryStockType: '',
};

const IntegralProductListView: React.FC = () => {
    useEffect(() => {
        const fetch = async () => {
            const integralProductResponse = await doGetIntegralProductResponse(integralProductRequest);
            console.log('data: ', integralProductResponse);
        };

        fetch();
        return () => {
        };
    }, []);

    return (
        <View style={styleSheet.root}>
            {/*<ActionBarView title={'积分商品'} color={'black'} backgroundColor={'white'}/>*/}

            <SafeAreaView>
                {/*<FlatList data={integralProductResponse} renderItem={}/>*/}
            </SafeAreaView>
        </View>
    );
};

const styleSheet = StyleSheet.create({
    root: {
        flex: 1,
        flexDirection: 'column',
        backgroundColor: 'white',
    },
    actionBar: {},
    list: {},
    listItem: {},
});

export default IntegralProductListView;
