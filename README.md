## 新的翻译支持项目
> 目前最新版的翻译项目, 核心代码在 translator-ws-gateway 模块

### 项目模块说明

#### translator-admin
> DB相关的操作模块，不对外提供接口。只提供内部的RPC服务

#### translator-api
> 对外提供API的接口服务

#### translator-auth
> 鉴权服务，提供离线证书颁发以及在线的鉴权服务

#### translator-gateway
> 服务网关，业务鉴权以及国际化处理

#### translator-starter
> 组件模块，集成不同操作的父模块。

##### translator-starter-core
> 核心模块，提供了一些工具类以及常量等

##### translator-starter-dubbo
> 提供dubbo RPC 服务的接口等

##### translator-starter-mongo
> 提供 MongoDB支持

##### translator-starter-mybatis
> 提供数据操作支持

##### translator-starter-oss
> 提供OSS支持

##### translator-starter-redis
> 提供Redis缓存操作支持

##### translator-starter-trans-provider
> 提供翻译第三方API支持

##### translator-starter-web
> 提供SpringMVC 相关支持

##### translator-starter-webflux
> 提供 webflux 支持

##### translator-starter-websocket
> 提供 WebSocket支持

#### translator-ws-gateway
> 提供翻译服务支持

### ASR
>**ASR 语音识别，目前所用平台：网优、google、微软、百度、新译、有道。**
优先使用的是网优，其次根据不同channel 的语言支持以及优先级进行选举, 详情请看：com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorElection
具体实现见代码
#### 网优
> 网优实现相关代码在 **translator-ws-gateway** 模块中 com.yunjivip.cloud.ws.gateway.wangyou 包下。

##### WangYouPool 网优连接池
> 采用队列的形式实现的简易连接池，用于管理网优连接的生命周期。包含了一个 初始化创建的核心连接 corePool, 
> 还有就是当corePool中的连接不够用时的扩展池 extPool。

##### WangYouSubscriber 网优订阅器
> 用于订阅网优响应的识别结果，以及一些连接的回收以及TTS等相关的处理

##### WangYouSubscriberFactory 网优订阅工厂
> 用于网优连接以及订阅器的关系绑定

##### WangYouTokenLuaService 网优Token的Redis Lua的轮询操作
> 用于轮询以及替换旧的 Redis中的网优 token

##### WangYouWebSocketListener 网优Ws连接侦听
> 会将结果推送给 WangYouSubscriber 订阅器

#### google
> google 实现相关代码在 **translator-starter** 下的 **translator-starter-trans-provider** 模块中 com.yunjivip.cloud.stater.provider.google 包下
>**由于google相关翻译都有对应的SDK依赖，所以这里不做描述。详情请自行查阅google官方文档**


#### 微软
> Microsoft 实现相关代码在 **translator-starter** 下的 **translator-starter-trans-provider** 模块中 com.yunjivip.cloud.stater.provider.microsoft 包下
> **由于Microsoft相关翻译都有对应的SDK依赖，所以这里不做描述。详情请自行查阅Microsoft官方文档**

#### 百度
> 百度实现相关代码在 **translator-starter** 下的 **translator-starter-trans-provider** 模块中 com.yunjivip.cloud.stater.provider.baidu 包下

#### 新译
> 新译实现相关代码在 **translator-starter** 下的 **translator-starter-trans-provider** 模块中 com.yunjivip.cloud.stater.provider.newtrax 包下

#### 有道
> 有道实现相关代码在 **translator-starter** 下的 **translator-starter-trans-provider** 模块中 com.yunjivip.cloud.stater.provider.youdao 包下


### TT
>**TT 文本翻译, 目前所用平台：小牛、百度、新译、微软、google、有道.**
> 目前大部分翻译走的小牛，由于某些语言的准确度不高，会根据配置走对应的通道。配置表参见：**trans_region_config**
---
目前TT都是跟ASR、TT处于同一个模块下的同一个类中


### TTS
>**TTS 语音合成, 目前所用平台：网优、google、微软、baidu、有道**
---
同TT

### 查词、分词
>**采用图灵的查词分词** 相关代码在 **translator-ws-gateway** 下的 **com.yunjivip.cloud.ws.gateway.turing** 包下
