package com.perk.pushplus.mcp.service.open;

/**
 * 开放接口文档字段说明常量（对齐 https://www.pushplus.plus/doc/guide/openApi.html V1.19）
 */
final class OpenApiDocs {

    static final String RESULT =
            "统一响应: code(200成功), msg, data。";
    static final String PAGE_REQ =
            "分页: current(默认1), pageSize(默认20,最大50)。";
    static final String PAGE_RESP =
            "分页data: pageNum, pageSize, total, pages, list。";
    static final String WEBHOOK_TYPE =
            "webhookType:1企业微信机器人,2钉钉,3飞书,4Server酱,50bark,6企业微信应用,7腾讯轻联,8IFTTT,9集简云,10Gotify,11WxPusher,12自定义";
    static final String CHANNEL =
            "channel: wechat/cp/webhook/mail/sms/voice/extension/clawbot/cmcc/qq";
    static final String TOPIC_TYPE =
            "topicType:0普通群组;1积分群组;2公开群组";
    static final String FORWARD_SOURCE =
            "sourceType:0全部,1消息接口,2邮件";
    static final String FORWARD_MODE =
            "mode:0关闭(推送与原来一致),1开启且未命中仍按默认推送,2开启且未命中不推送";
    static final String FORWARD_MATCH =
            "matchResult:0条件不满足,1已转发,2频率限制,3不在触发时间段,4执行异常";
    static final String FORWARD_VAR_SOURCE =
            "变量sourceType:1请求头,2Query,3请求体,4URL路径,5主题(邮件)";
    static final String FORWARD_EXTRACT =
            "extractType:1序列化数据,2正则,3JSONPath,4原始全文";

    private OpenApiDocs() {
    }
}
