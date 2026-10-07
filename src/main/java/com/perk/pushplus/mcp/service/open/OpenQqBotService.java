package com.perk.pushplus.mcp.service.open;

import cn.hutool.json.JSONObject;
import com.perk.pushplus.mcp.client.OpenApiClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class OpenQqBotService extends OpenToolSupport {

    private static final String BOT_APP_ID_HINT = "botAppId取自openQqBotMyBots返回的bots[].botAppId。";

    private static final String BOT_INFO_FIELDS =
            "botId,username,avatar,botAppId,shareUrl(可用于拉机器人进群),botType(1官方机器人/2自有机器人)";

    private static final String CONFIG_REQ = "sendType(1发给自己/2发到QQ群,可选,默认2), "
            + "qqGroupId(sendType=2时必填,取自groupList的id,该群需允许机器人主动消息), "
            + "botAppId(sendType=1时必填且需已绑定;sendType=2时可不填,以群所在机器人为准)。";

    public OpenQqBotService(OpenApiClient openApiClient) {
        super(openApiClient);
    }

    @Tool(description = "GET /open/qqBot/getBindLink - 获取QQ机器人绑定链接与绑定码。"
            + "url参数: refresh(可选,默认false;true会使旧绑定码失效并重新生成), "
            + "botAppId(可选,不填为分配的官方机器人;绑定自有机器人时必填)。" + BOT_APP_ID_HINT + OpenApiDocs.RESULT
            + "data: url(带参分享链接,可生成二维码,已绑定该机器人时可能为空), bindCode(绑定码,已是好友时需私聊发给机器人,认领QQ群也用此码), "
            + "expireSeconds(有效期秒数,默认300), botAppId, botName, botAvatar, botType(1官方/2自有)。")
    public String openQqBotGetBindLink(
            @ToolParam(description = "是否强制刷新绑定码，默认false", required = false) Boolean refresh,
            @ToolParam(description = "要绑定的机器人appId，不填为官方机器人", required = false) String botAppId) {
        return run(() -> openApiClient.get("/open/qqBot/getBindLink", query("refresh", refresh, "botAppId", botAppId)));
    }

    @Tool(description = "GET /open/qqBot/botInfo - 查询QQ机器人绑定状态。url参数botAppId(可选,不填为默认机器人)。"
            + BOT_APP_ID_HINT + OpenApiDocs.RESULT
            + "data: isBind(0未绑定/1已绑定), receiveStatus(1可接收/0用户已关闭单聊接收), createTime, "
            + "botInfo(" + BOT_INFO_FIELDS + ")。")
    public String openQqBotInfo(
            @ToolParam(description = "机器人appId，不填为默认机器人", required = false) String botAppId) {
        return run(() -> openApiClient.get("/open/qqBot/botInfo", query("botAppId", botAppId)));
    }

    @Tool(description = "GET /open/qqBot/unbind - 高风险：解绑QQ机器人。url参数botAppId(可选,不填解绑官方机器人)。"
            + "解绑默认机器人后会自动把其他已绑定机器人设为默认。" + OpenApiDocs.RESULT)
    public String openQqBotUnbind(
            @ToolParam(description = "要解绑的机器人appId，不填解绑官方机器人", required = false) String botAppId) {
        return run(() -> openApiClient.get("/open/qqBot/unbind", query("botAppId", botAppId)));
    }

    @Tool(description = "GET /open/qqBot/groupList - 获取机器人已加入的QQ群列表。"
            + "url参数botAppId(可选,填写时只返回该机器人所在的群,不填返回全部)。" + OpenApiDocs.RESULT
            + "data数组项: id(QQ群编号,新增群配置时作为qqGroupId), groupOpenId, groupRemark, "
            + "status(1在群/0已退群/2群消息接收关闭), groupName(接口未授权时为空), groupFingerMemo, groupClassText, "
            + "groupTags, groupMemberNum, createTime。")
    public String openQqBotGroupList(
            @ToolParam(description = "机器人appId，不填返回全部机器人的群", required = false) String botAppId) {
        return run(() -> openApiClient.get("/open/qqBot/groupList", query("botAppId", botAppId)));
    }

    @Tool(description = "POST /open/qqBot/list - QQ机器人配置列表（发到QQ群或用指定机器人发给自己）。"
            + OpenApiDocs.PAGE_REQ + OpenApiDocs.RESULT + OpenApiDocs.PAGE_RESP
            + "list项: id(配置编号), qqName, qqCode(配置编码,发送消息时作为option传入), sendType(1发给自己/2发到QQ群), "
            + "qqGroupId(sendType=2时返回), groupRemark, groupOpenId, groupName, botAppId(发送使用的机器人), botName, botAvatar, updateTime。")
    public String openQqBotList(
            @ToolParam(description = "当前所在分页数，默认1", required = false) Integer current,
            @ToolParam(description = "每页大小，默认20，最大50", required = false) Integer pageSize) {
        return run(() -> openApiClient.post("/open/qqBot/list", pageBody(current, pageSize, null)));
    }

    @Tool(description = "POST /open/qqBot/add - 新增QQ机器人配置：发到指定QQ群(sendType=2)，或用指定机器人发给自己(sendType=1)。"
            + "只用默认机器人发给自己时无需配置。"
            + "必填: qqName(最多64字符), qqCode(最多32字符,仅字母/数字/下划线/中划线,创建后不可修改)。" + CONFIG_REQ
            + "限制: 同一QQ群、同一机器人的“发给自己”均不可重复创建。" + OpenApiDocs.RESULT)
    public String openQqBotAdd(
            @ToolParam(description = "配置名称，最多64个字符") String qqName,
            @ToolParam(description = "配置编码，最多32个字符，仅支持字母、数字、下划线和中划线") String qqCode,
            @ToolParam(description = "发送类型：1发给自己，2发到QQ群；默认2", required = false) Integer sendType,
            @ToolParam(description = "QQ群编号，sendType=2时必填，取自groupList接口的id", required = false) Long qqGroupId,
            @ToolParam(description = "发送使用的机器人appId，sendType=1时必填", required = false) String botAppId) {
        JSONObject json = configBody(null, qqName, qqCode, sendType, qqGroupId, botAppId);
        return run(() -> openApiClient.post("/open/qqBot/add", json));
    }

    @Tool(description = "POST /open/qqBot/edit - 修改QQ机器人配置。配置编码(qqCode)不允许修改，但需传原值。"
            + "必填: id, qqName, qqCode。" + CONFIG_REQ + OpenApiDocs.RESULT)
    public String openQqBotEdit(
            @ToolParam(description = "配置编号") Long id,
            @ToolParam(description = "配置名称，最多64个字符") String qqName,
            @ToolParam(description = "原配置编码，不会被修改") String qqCode,
            @ToolParam(description = "发送类型：1发给自己，2发到QQ群；默认2", required = false) Integer sendType,
            @ToolParam(description = "QQ群编号，sendType=2时必填", required = false) Long qqGroupId,
            @ToolParam(description = "发送使用的机器人appId，sendType=1时必填", required = false) String botAppId) {
        JSONObject json = configBody(id, qqName, qqCode, sendType, qqGroupId, botAppId);
        return run(() -> openApiClient.post("/open/qqBot/edit", json));
    }

    @Tool(description = "DELETE /open/qqBot/delete - 高风险：删除QQ机器人配置，删除后使用该编码的option将失效。"
            + "url参数id=配置编号。" + OpenApiDocs.RESULT)
    public String openQqBotDelete(@ToolParam(description = "配置编号") Long id) {
        return run(() -> openApiClient.delete("/open/qqBot/delete", query("id", id)));
    }

    @Tool(description = "GET /open/qqBot/myBots - 我的QQ机器人列表：官方机器人与自有机器人及其绑定状态，附带接入自有机器人需要的信息。无参数。"
            + OpenApiDocs.RESULT
            + "data: bots(数组,官方在前自有在后;项含appId,botId,username,avatar,shareUrl,botType(1官方/2自有),"
            + "isBind(0/1),receiveStatus(1可接收/0已关闭单聊接收),isDefault(1默认机器人),bindTime), "
            + "customBotCount(已添加自有机器人数), customBotLimit(可添加上限,普通1个/会员5个), "
            + "webhookUrl(需在QQ开放平台配置的回调地址), serverIps(需加入QQ开放平台IP白名单的IP), events(需订阅的事件)。")
    public String openQqBotMyBots() {
        return run(() -> openApiClient.get("/open/qqBot/myBots", null));
    }

    @Tool(description = "POST /open/qqBot/customBot/preview - 用AppID与AppSecret校验自有QQ机器人并返回头像昵称，仅校验不保存。"
            + "需先在QQ开放平台把openQqBotMyBots返回的serverIps加入IP白名单。"
            + "必填: botAppId, appSecret(敏感凭证,不要在回复中回显)。" + OpenApiDocs.RESULT
            + "data: " + BOT_INFO_FIELDS + "。")
    public String openQqBotCustomBotPreview(
            @ToolParam(description = "QQ开放平台机器人AppID，最多32个字符") String botAppId,
            @ToolParam(description = "QQ开放平台机器人AppSecret，最多64个字符") String appSecret) {
        return run(() -> openApiClient.post("/open/qqBot/customBot/preview", customBotBody(botAppId, appSecret)));
    }

    @Tool(description = "POST /open/qqBot/customBot/add - 添加自有QQ机器人，凭证校验通过才保存。"
            + "限制: 普通用户最多1个,会员最多5个;官方机器人和已被其他账号添加的机器人不可添加。"
            + "添加后需用openQqBotGetBindLink(传botAppId)完成绑定。"
            + "必填: botAppId, appSecret(敏感凭证,不要在回复中回显)。" + OpenApiDocs.RESULT)
    public String openQqBotCustomBotAdd(
            @ToolParam(description = "QQ开放平台机器人AppID，最多32个字符") String botAppId,
            @ToolParam(description = "QQ开放平台机器人AppSecret，最多64个字符") String appSecret) {
        return run(() -> openApiClient.post("/open/qqBot/customBot/add", customBotBody(botAppId, appSecret)));
    }

    @Tool(description = "POST /open/qqBot/customBot/edit - 修改自有QQ机器人的AppSecret（在QQ开放平台重置后同步），新凭证校验通过才保存。"
            + "必填: botAppId(已添加的机器人AppID), appSecret(新AppSecret,不要在回复中回显)。" + OpenApiDocs.RESULT)
    public String openQqBotCustomBotEdit(
            @ToolParam(description = "已添加的自有机器人AppID") String botAppId,
            @ToolParam(description = "新的AppSecret，最多64个字符") String appSecret) {
        return run(() -> openApiClient.post("/open/qqBot/customBot/edit", customBotBody(botAppId, appSecret)));
    }

    @Tool(description = "GET /open/qqBot/customBot/refresh - 从QQ开放平台重新拉取自有机器人的头像昵称。"
            + "url参数appId(自有机器人AppID,必填)。" + OpenApiDocs.RESULT)
    public String openQqBotCustomBotRefresh(@ToolParam(description = "自有机器人AppID") String botAppId) {
        return run(() -> openApiClient.get("/open/qqBot/customBot/refresh", query("botAppId", botAppId)));
    }

    @Tool(description = "DELETE /open/qqBot/customBot/delete - 高风险：删除自有QQ机器人，"
            + "同时解除其绑定并删除其QQ群和使用该机器人的配置，相关option将失效。"
            + "url参数appId(自有机器人AppID,必填)。" + OpenApiDocs.RESULT)
    public String openQqBotCustomBotDelete(@ToolParam(description = "自有机器人AppID") String botAppId) {
        return run(() -> openApiClient.delete("/open/qqBot/customBot/delete", query("botAppId", botAppId)));
    }

    @Tool(description = "GET /open/qqBot/setDefault - 设置默认QQ机器人；发送消息channel=qq且不填option时由默认机器人发给自己。"
            + "url参数botAppId(必填,须已绑定)。" + BOT_APP_ID_HINT + OpenApiDocs.RESULT)
    public String openQqBotSetDefault(@ToolParam(description = "已绑定的机器人appId") String botAppId) {
        return run(() -> openApiClient.get("/open/qqBot/setDefault", query("botAppId", botAppId)));
    }

    private JSONObject configBody(Long id, String qqName, String qqCode, Integer sendType,
                                  Long qqGroupId, String botAppId) {
        JSONObject json = new JSONObject();
        putIfPresent(json, "id", id);
        json.set("qqName", qqName);
        json.set("qqCode", qqCode);
        json.set("sendType", sendType == null ? 2 : sendType);
        putIfPresent(json, "qqGroupId", qqGroupId);
        putIfPresent(json, "botAppId", botAppId);
        return json;
    }

    private JSONObject customBotBody(String botAppId, String appSecret) {
        JSONObject json = new JSONObject();
        json.set("botAppId", botAppId);
        json.set("appSecret", appSecret);
        return json;
    }
}
