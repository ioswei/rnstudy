import FunctionModule from '../../../native_modules/FunctionModule.ts';
import Salt from '../Salt.ts';
import Environment from '../../components/Environment.ts';
import BodyType from '../../components/BodyType.ts';
import {Platform} from 'react-native';

const getSalt = async (params: string, bodyType: BodyType): Promise<Salt> => {
    return new Promise((resolve, _) => {
        FunctionModule.salt(params, Environment.DEBUG, bodyType, (sale) => {
            resolve(JSON.parse(sale));
        });
    });
};

const getVersion = async (): Promise<string> => {
    return new Promise((resolve, _) => {
        FunctionModule.getVersion((version) => {
            resolve(version);
        });
    });
};

const getToken = async (): Promise<string> => {
    return new Promise((resolve, _) => {
        FunctionModule.getUserToken((token) => {
            resolve(token);
        });
    });
};

interface Http {
    get(path: string, params: string): Promise<any>

    post(path: string, body: any): Promise<any>
}

/**
 * 将对象转换成 url query 字符串
 * @param params
 */
const paramsToQueryString = (params: { [key: string]: any }): string => {
    const urlSearchParams = new URLSearchParams();

    Object.keys(params).forEach(key => {
        const value = params[key];
        // 处理数组或对象类型
        if (Array.isArray(value)) {
            value.forEach(val => urlSearchParams.append(key, val));
        } else {
            urlSearchParams.append(key, value);
        }
    });

    return urlSearchParams.toString();
};

type HeadersType = {
    appId: string;
    timestamp: string;
    nonce: string;
    sign: string;
    devicePlatform: string;
    'X-API-PLATFORM': string;
    appVersion: string;
    Authorization?: string;
};

class HttpClient implements Http {

    async get<T>(path: string, params: any): Promise<T> {
        const queryString = paramsToQueryString(params);
        const salt = await getSalt(queryString, BodyType.URL_QUERY);
        const version = await getVersion();
        const token = await getToken();

        let platform: string;
        if (Platform.OS === 'ios') {
            platform = 'iOS';
        } else {
            platform = 'Android';
        }

        const headers: HeadersType = {
            appId: salt.appId,
            timestamp: salt.timestamp,
            nonce: salt.nonce,
            sign: salt.salt,
            devicePlatform: platform,
            'X-API-PLATFORM': platform,
            appVersion: version,
        };
        if (token) {
            headers.Authorization = token;
        }

        return new Promise(async (res, rej) => {
            try {
                const response = await fetch(path + '?' + queryString, {
                    method: 'GET',
                    headers: headers,
                });

                const data = await response.json();
                res(data);
            } catch (e) {
                rej(e);
            }
        });
    }

    async post<T>(path: string, body: any): Promise<T> {
        const bodyStr = JSON.stringify(body);
        const salt = await getSalt(bodyStr, BodyType.REQUEST_BODY);
        const version = await getVersion();
        const token = await getToken();

        console.log('\nbodyStr: ', bodyStr);
        console.log('\nsalt: ', salt);
        console.log('\nversion: ', version);
        console.log('\ntoken: ', token);

        let platform: string;
        if (Platform.OS === 'ios') {
            platform = 'iOS';
        } else {
            platform = 'Android';
        }

        const headers: HeadersType = {
            appId: salt.appId,
            timestamp: salt.timestamp,
            nonce: salt.nonce,
            sign: salt.salt,
            devicePlatform: platform,
            'X-API-PLATFORM': platform,
            appVersion: version,
        };
        if (token) {
            headers.Authorization = token;
        }

        return new Promise(async (res, rej) => {
            try {
                const response = await fetch(path, {
                        method: 'POST',
                        headers: headers,
                        body: bodyStr,
                    },
                );

                const data = await response.json();
                res(data);
            } catch (e) {
                rej(e);
            }
        });
    }

}

export default new HttpClient();
