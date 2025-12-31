## impack messenger for Android

[impack](https://www.m12345.com) is a messaging app with a focus on speed and security. It’s superfast, simple and free.

### 编码规范：

- 命名规范
1. Activity 命名一律使用 模块名+Activity 的方式。例如，LoginActivity、SignupActivity；
2. Fragment 命名一律使用 模块名+Fragment 的方式；
3. 自定义View：Custom(建议)+功能名+View/ViewGroup(具体的组件名称)。例如：CustomImageScroller、CustomRatingBar。
4. Widget 小组件：ScanWidget、WeatherWidget。
5. 尽量在每一个Activity或类中加入TAG,方便我们查看Activity的信息。(Tip : 使用项目中FileLog进行日志输出)
6. 项目使用的签名文件在./HMessagesPrj/config/rightkinghts_release.jks,如果需要更改,请使用新的jks文件进行替换即可(改了文件名的话,需要重新填写第7条内容);
7. 签名文件的KEY_ALIAS,KEY_PASSWORD,STORE_PASSWORD在./gradle.properties文件夹中分别对应RELEASE_KEY_ALIAS,RELEASE_STORE_PASSWORD,RELEASE_KEY_PASSWORD;
8. 更改项目ip在./HMessagesPrj/jni/tgnet/ConnectionsManager.h中修改IPSTR1,IPSTR2,IPSTR3,IPSTR4,IPSTR5,以及./HMessagesPrj/src/main/java/im/rightkinghts/tgnet/NetworkConfig.java文件中IP_DEFALUT_ONLINE,进行修改ip;




- 在代码中，如果有未完成功能使用 //TODO 注释...    标识
- 在代码中，如果有前端不能修复或者暂时不能修复的问题，使用 //FIXME 注释... 标识




- 关于打包
1、修改build.gradle的相关的相关项
```java
    release {
                //修改 debuggable -> false
                debuggable false
                //修改 jniDebuggable -> false
                jniDebuggable false
                signingConfig signingConfigs.release
                minifyEnabled true
                multiDexEnabled true
                shrinkResources false
                dependencies {
                    implementation 'com.android.support:multidex:1.0.3'
                }
                manifestPlaceholders = [applicationClassName: "MultiDexApplicationLoader",
                                        baiduMapKey         : "oYnHR3odlaw9KUleHaQP5BrTLivxSCz1",
                                        GETUI_APP_ID        : "LujdG2k49i0xMnPsZV7U20",
                                        GETUI_APP_KEY       : "ije73k49he89Unl82HSaT0",
                                        GETUI_APP_SECRET    : "iYrB5KFo29N7GpW9H2kLn4"]
                proguardFiles getDefaultProguardFile('proguard-android.txt'), 'proguard-rules.pro'


                resValue "bool", "check_updates", "true"
                resValue "bool", "voip_debug", "false"
                //修改 debug_version -> false
                resValue "bool", "debug_version", "false"
                resValue "bool", "logs_enabled", "true"
                //修改 release -> true
                resValue "bool", "release", "true"
                resValue "string", "baidu_map_key", "oYnHR3odlaw9KUleHaQP5BrTLivxSCz1"
                resValue "string", "baidu_map_code", "78:23:72:AD:36:D9:CE:E8:23:66:B0:AF:DA:90:07:EE:87:95:DF:12;im.rightkinghts.messenger"
            }
```
2、修改com.bjz.comm.net.BuildVars 里的 DEBUG_VERSION 是对小程序包是否是debug版本的标志
3、修改im.rightkinghts.messenger.BuildVars中的 BUILD_VERSION 和 BUILD_VERSION_STRING ，改变版本
4、修改App.gradle中的 versionCode 和 versionName ，改变版本


### 关于हृदयप्रिय协议的标准
- 关于IM相关协议请求的发送，待用 **ConnectionsManager.java** 类中的sendRequest系列方法
```java
int sendRequest(TLObject object, RequestDelegate completionBlock){}
int sendRequest(TLObject object, RequestDelegate completionBlock, int flags){}
int sendRequest(TLObject object, RequestDelegate completionBlock, int flags, int connetionType){}
int sendRequest(TLObject object, RequestDelegate completionBlock, QuickAckDelegate quickAckBlock, int flags){}
int sendRequest(final TLObject object, final RequestDelegate onComplete, final QuickAckDelegate onQuickAck, final WriteToSocketDelegate onWriteToSocket, final int flags, final int datacenterId, final int connetionType, final boolean immediate){}

// 返回值是请求标志id
// 使用：ConnectionsManager.getInstance(currentAccount).bindRequestToGuid(reqId, classGuid);可以将请求绑定当前页面，页面关闭时，自动取消请求
// 收起取消请求：cancelRequest(int token, boolean notifyServer)  token：表示请求标志id

```
- 关于发送的请求类TLObject
> 1、自定义一个继承TLObject的类，就是可以当作 request 通过socket发送\
> 2、TLObject 定义规则 \
> 示例：
> ResPQ_ibi#0a55a935 nonce:int128 server_nonce:int128 pq:string server_public_key_fingerprints:Vector<long> = ResPQ_ibi; \
> 该条数据表示： 定义一个TL_resPQ_Ibi（可以自定义名字） 的类 继承 TLObject\
>   #0a55a935： 表示constructor = 0x0a55a935; 
>   nonce:int128: (int128为jni层 的数据类型不用关心)  表示定义一个 int128 类型的变量 noce ... 后边类似 \
>   vector<long>: 表示一个集合或者数组 类型long，此种类型序列化或者反序列化之前一定要先写入一个表示count的值，表面后面的流要解析多少次
>
> req_pq#60469778 nonce:int128 = ResPQ_ibi;  表示 req_pq 的请求 返回类型为 ResPQ_ibi
>
> TLObject 的方法：  
> deserializeResponse（解析流程）  
> serializeToStream（将定义的数据根据定义的顺序进行序列化) \
> readParams（根据顺序反序列化）  
> 注意：一定要根据顺序进行序列化和反序列化，不同类型有不同的对应方式

- Application xml布局中使用注意：
> 使用MryTextView 替代 TextView\
> 使用MryImageView 替代 ImageView\
> 使用RecyclerViewList 替代 RecyclerView\
> 所有使用 做图标 左文字  ----------  右文字 右图标 统一使用 

- Application shape创建：
> 创建圆角 :
- Application selector创建：\
---
> 文字selector : fwef \
> 背景selector:
---

- Applicaton中关于主题：
---
> 标题栏颜色： Theme.key_actionBarDefault               \
> 标题栏标题： Theme.key_actionBarDefaultTitle           \
> 标题栏子标题： Theme.key_actionBarDefaultSubtitle       \
> 标题栏图标： Theme.key_actionBarDefaultIcon              \
---
> 搜索框边框： Theme.key_searchview_strokeColor            \
> 搜索框内部填充： Theme.key_searchview_solidColor          \
---
> 索引栏字体默认： Theme.key_sidebar_textDefaultColor \
> 索引栏字体选中： Theme.key_sidebar_textSelectedColor \
---
> 列表索引分割背景： Theme.key_list_decorationBackground   \
> 列表索引分字体颜色： Theme.key_list_decorationTextColor   \
---
> 以下未完成 \
> 窗体背景：     Theme.key_windowBackgroundWhite             \
> 列表背景颜色： Theme.key_list_decorationTextColor            \
> 列表索引分字体颜色： Theme.key_list_decorationTextColor         \
> 列表索引分字体颜色： Theme.key_list_decorationTextColor         \
> 列表索引分字体颜色： Theme.key_list_decorationTextColor         \
> 列表索引分字体颜色： Theme.key_list_decorationTextColor         \
> 列表索引分字体颜色： Theme.key_list_decorationTextColor         \
> 列表索引分字体颜色： Theme.key_list_decorationTextColor         \
> 列表索引分字体颜色： Theme.key_list_decorationTextColor         \
                                       
- 类注释
```java
/**
 * Copyright (C), $YEAR$
 * <p> 
 * @version: 1.0
 * @create-date:  $DATE$ $TIME$
 * @description: 
 *      $END$
 */

```

- 方法注释
```java
/**
 * @version: $DATE$ $TIME$
 * <P>
 * @description: 
 *      $END1$
 * @throws exception 
 * @param:$END2$
 * @return:$END3$
 */
```


- 属性注释[包括枚举]
```java
/**
 * 属性名，默认值  解释
 * ....
 */

```
- 代码迭代测试
```java
// modified by J $date$ $time$
// desc: $END$ 
```
