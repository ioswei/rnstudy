
// 【统一的调用方式】：TMFJSBridge.invoke(funcName, param, callback);与微信的调用方式对齐
// 接口都是异步的，通过回调函数返回执行结果
// @param funcName 要调的函数名，必填
// @param param object类型的参数，不需要参数时传入null，必填
// @param callback 回调函数， 不需要回调时传入null或不传，选填


// 【回调函数】function(res)中，res的err_msg字段用来判断是否调用成功，成功时err_msg=="ok"
// res.err_msg的值
// system:function_not_exist
// ok
// [fail message]

// 【返回值】只有一个时，通过res的ret字段获取，可以是各种类型
// 多个返回值时，扩展其他字段，使用时根据具体业务再定

/*	使用示例
    TMFJSBridge.invoke("shareTimeline", {
        appid: "wx06e3073fd4d17e3b",
        img_url:"http://s10.sinaimg.cn/orignal/001nH0jNgy6OEyrVMBb69",
        img_width: "240",
        img_height: "240",
        link: "http://www.sina.com",
        desc: "这是描述",
        title: "这是标题"
    }, function(res) {
        log("err_msg: " + res.err_msg + " ret: " + res.ret);
    });
*/


function TMFJSBridgeImpl() {

    // session id，在网页和客户端之间通信时，作为网页的唯一标识，客户端onPageFinished/didFinishLoad的时候生成
    var gSessionId = "";
    // invokeId计数器，回调时用来标识哪个函数
    var gInvokeId = 0;
    // callbackId计数器，用来标识回调给哪个回调函数
    var gCallbackId = 0;
    // callbackId和对应的回调函数的映射
    /*
     *  { <invokeId>: {
     *      completion: callback,
     *      parameters: { <callbackId>: callback, }
     *  } }
     */
    var gCallbackMap = new TMFMap(); // 
    // 事件名和对应的回调函数的映射
    var gEventMap = new TMFMap();
    // 日志开关
    var gLogType = "console"; // alert console none

    function setSessionId(sessionId) {
        gSessionId = sessionId;
    }
    
    function setLogType(logType) {
        gLogType = logType;
    }
    
    /**
     * js与客户端共用的数据空间
     */
    this.data = {};

	/**
	 * js调用客户端api的统一入口
	 * funcName 要调用的客户端函数名
	 * paramObj 调用参数，object类型，不需要参数时传入null或不传，如果有callback参数则此参数至少要传一个null
	 * callback 回调函数，不需要回调时传入null或不传
	 */
	this.invoke = function(funcName, paramObj, callback) {
		try {
			// _log("invoke: " + funcName);
		
			// 函数名合法性检查
			if (!funcName || typeof funcName != "string" || funcName == "") {
				throw new Error("'funcName' must be a non empty string: " + funcName);
			}
            
            // 生成invokeId并调用客户端函数
            var invokeId = ++gInvokeId;
            callbacks = {
                completion: null,
                parameters: {}
            };

			// 参数检查并转换为string
			var paramStr = null;
			if (paramObj) {
				if (typeof paramStr == "object") {
					paramStr = JSON.stringify(paramObj, function(key, value) {
                        if (value && typeof value == 'function') {
                            var callbackId = ++gCallbackId;
                            callbacks.parameters[callbackId] = value;
                            return callbackId;
                        } else {
                            return value;
                        }
                    });
					// _log("JSON.stringify(paramObj): " + paramStr);
				} else {
					throw new Error("unsupported param type for 'paramObj': " + paramObj);
				}
			}
			
			// 回调函数类型检查
			if (!callback) {
				// 没定义当成不需要回调
				// throw new Error("callback is unDefined or null: " + callback);
				_log("Warning: callback is undefined or null: " + callback);
			} else if (typeof callback != "function") {
				// 有定义又不是函数类型，类型错误
				throw new Error("'callback' must be a function: " + callback);
			} else {
                callbacks.completion = callback;
            }
			
			gCallbackMap.put(invokeId, callbacks);

			// 调用客户端函数
			sendMessageToWebView(genInvokeInfoStr(invokeId, funcName, paramStr));
        } catch (err) {
			_log("invoke err: " + err.message);
			throw err;
		}
		
	};

    /**
     * 客户端回调给js的统一入口
     * param 客户端给回的参数，需要转换成JSON对象
     */
    this.onCallback = function onCallback(param) {
        try {
            var res = null;
            if (typeof param == "string") {
                res = JSON.parse(param);
            } else {
                res = param;
            }
            // sessionId校验
            if (res.sessionId != null && res.sessionId != gSessionId) {
                return;
            }

            // js调客户端时传入的回调函数id
            var invokeId = res.invokeId;
            var callbacks = gCallbackMap.get(invokeId);
            // 当前回调的回调id，若为空则表示completion
            var callbackId = res.callbackId;
            // _log("onCallback: " + callbackId + " " + paramStr);
            if (callbackId != null) {
                // params里的自定义callback
                var callback = callbacks.parameters[callbackId];
                if (callback != null) {
                    callback(res);
                }
            } else {
                // 完成callback
                var callback = callbacks.completion;
                if (callback != null) {
                    // 当完成callback被调用时，整个JS API生命周期结束，根据invokeId移除所有回调函数
                    //gCallbackMap.remove(invokeId);
                    callback(res);
                }
            }
        } catch (err) {
            _log("onCallback err: " + err.message);
        }
    };

	/**
	 * js向客户端注册事件监听的统一入口
	 * eventName 事件名
	 * callback 回调函数
	 */
	this.on = function(eventName, callback) {
		try {
			// 函数名合法性检查
			if (!eventName || typeof eventName != "string" || eventName == "") {
				throw new Error("'eventName' must be a non empty string: " + eventName);
			}
		
			// 回调函数类型检查
			if (!callback) {
				throw new Error("'callback' is unDefined or null: " + callback);
			} else if (typeof callback != "function") {
				// 有定义又不是函数类型，类型错误
				throw new Error("'callback' must be a function: " + callback);
			}
			
			var listenerList = gEventMap.get(eventName);
			var isNew = false;
			if (listenerList == null) {
				listenerList = new Array();
				gEventMap.put(eventName, listenerList);
				isNew = true;
			}
			listenerList.push(callback);
			if (isNew) {
				// 向客户端注册事件
				sendMessageToWebView(genOnInfoStr(eventName));
			}
		} catch (err) {
			_log("on err: " + err.message);
			throw err;
		}
	};

    /**
     * 客户端发布事件接收处理
     * param 客户端给回的参数，需要转换成JSON对象
     */
    this.onReceive = function(param) {
        try {
            var res = null;
            if (typeof param == "string") {
                res = JSON.parse(param);
            } else {
                res = param;
            }
            // sessionId校验
            if (res.sessionId != null && res.sessionId != gSessionId) {
                return;
            }

            // js向客户端注册事件时传入的事件名
            var eventName = res.eventName;
            // _log("onReceive: " + paramStr + " " + paramStr);
            var listenerList = gEventMap.get(eventName);
            if (listenerList != null) {
                var len = listenerList.length;
                for (var i = 0; i < len; i++) {
                    listenerList[i](res);
                }
            }
        } catch (err) {
            _log("onReceive err: " + err.message);
        }
    };

	function sendMessageToWebView(message) {
		setTimeout(function() {
			// 创建iframe，通过修改iframe.src来给iOS的UIWebView传递消息
			// 每次都创建一个新的iframe，完事后移走
			// 如果修改同一个iframe.src或修改window.location，连续执行多次修改，只有首次成功，后面的会失效
			var iframe = document.createElement("iframe");
			document.body.appendChild(iframe);
			iframe.style.width = "0px";
			iframe.style.height = "0px";
			iframe.style.visibility = "hidden";
			iframe.setAttribute("src", message);
			setTimeout(function() {
				document.body.removeChild(iframe);
			}, 0);
			
            //window.location = message;
        }, 0);
	}

	/**
	 * 将调用接口的操作拼成字符串，客户端将解析到是一个调用接口的操作
	 */
	function genInvokeInfoStr(invokeId, funcName, paramStr) {
		var invokeInfoStr = "TMFJSBridge://invoke/" + funcName + "/?"
            + "ssid=" + gSessionId + "&cbid=" + invokeId + "&param=" + encodeURIComponent(paramStr);
		return invokeInfoStr;
	}
	
	/**
	 * 将注册事件的操作拼成字符串，客户端将解析到是一个注册事件的操作
	 */
	function genOnInfoStr(eventName) {
		var onInfoObj = {
			"sessionId" : gSessionId, 
			"eventName" : eventName
		};
		var onInfoStr = "TMFJSBridge://on/" + eventName + "/?"
            + "ssid=" + gSessionId;
		return onInfoStr;
	}

    this._hasInit = false;
    /**
     * 处理客户端事件：js库初始化完毕
     * param 客户端给回的参数，需要转换成JSON对象
     */
    this.onInit = function(param) {
        try {
            // 设日志开关、sessionId
            if (param) {
                var res = null;
                if (typeof param == "string") {
                    res = JSON.parse(param);
                } else {
                    res = param;
                }
                if (res.logType) {
                    setLogType(res.logType);
                }
                if (res.sessionId != null) {
                    setSessionId(res.sessionId);
                }
            }
        } catch (err) {
            _log("onInit1 err: " + err.message);
        }

        try {
            // 避免客户端多次发起init事件，造成网页端多次收到
            if (window.TMFJSBridge._hasInit == false) {
                window.TMFJSBridge._hasInit = true;

                // 发出ready事件
                // _log("dispatchEvent: TMFJSBridgeReady");
                var readyEvent = document.createEvent('Events');
                readyEvent.initEvent('TMFJSBridgeReady');
                document.dispatchEvent(readyEvent);
            } else {
                _log("hasInit, no need to init again");
            }
        } catch (err) {
            _log("onInit2 err: " + err.message);
        }
    };

    function _log(msg) {
        if ("none" == gLogType) {
            return;
        } else if ("alert" == gLogType) { // 弹框
            alert("[alert log] " + msg);
        } else if ("console" == gLogType) { // logcat
            try {
                console.log("[console log] " + msg);
            } catch(err) {
                // ignore
            }
        } else {
            // do nothing
        }
    }
}

/**
 * 实现MAP的功能
 *
 * 例子：
 * var map = new TMFMap();
 *
 * map.put("key", "value");
 * var val = map.get("key")
 * ……
 *
 */
function TMFMap() {
	this.map    =  new Object();
	this.length = 0;
    
	this.size = function() {
		return this.length;
	}  
    
	this.put = function(key, value){
		if( !this.map['_' + key]) {
			++this.length;
		}  
       
		this.map['_' + key] = value;
	}  
    
	this.remove = function(key){
		if(this.map['_' + key]) {
			--this.length;  
			return delete this.map['_' + key]; 
		} else {  
			return false;  
		}  
	}  
    
	this.containsKey = function(key){
		return this.map['_' + key] ? true : false;
	}
    
	this.get = function(key){     
		return this.map['_' + key] ? this.map['_' + key] : null;  
	}  
  
  
	this.toString = function() {
		var str = '';
    
		for(var each in this.map) {
			str += '\n' + each + '-' + this.map[each];
		}
    
		return str;
	}
}
