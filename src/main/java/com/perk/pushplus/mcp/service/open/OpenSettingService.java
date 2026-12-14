package com.perk.pushplus.mcp.service.open;

import cn.hutool.json.JSONObject;
import com.perk.pushplus.mcp.client.OpenApiClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class OpenSettingService extends OpenToolSupport {

    public OpenSettingService(OpenApiClient openApiClient) {
        super(openApiClient);
    }

    @Tool(description = "GET /open/setting/getUserSettings - 获取功能设置；修改各开关前先调用以读取当前值。" + OpenApiDocs.RESULT
            + "data: defaultChannel(用户令牌默认渠道,只读,改用add/editUserDefault),defaultChannelTxt,defaultWebhook,"
            + "sendLimit(系统发送限制,只读:0无限制/1禁止发送/2限制微信/21限制单发微信/22限制群发微信),"
            + "recevieLimit(0接收全部/1不接收),sendType(打开方式0 H5/1小程序),isSend(0禁用/1启用),"
            + "showIp(0隐藏/1显示),extension(微信消息转发,按位:0关闭/1插件/2App/3插件+App)。")
    public String openSettingGetUserSettings() {
        return run(() -> openApiClient.get("/open/setting/getUserSettings", null));
    }

    @Tool(description = "POST /open/setting/changeDefaultChannel - 已废弃，请用add/editUserDefault。" + OpenApiDocs.RESULT)
    public String openSettingChangeDefaultChannel(
            @ToolParam(description = "默认渠道编码") String defaultChannel,
            @ToolParam(description = "默认webhook/渠道参数", required = false) String defaultWebhook) {
        JSONObject body = new JSONObject();
        body.set("defaultChannel", defaultChannel);
        body.set("defaultWebhook", defaultWebhook);
        return run(() -> openApiClient.post("/open/setting/changeDefaultChannel", body));
    }

    @Tool(description = "POST /open/setting/listUserDefault - 默认配置列表。"
            + OpenApiDocs.PAGE_REQ + OpenApiDocs.RESULT + OpenApiDocs.PAGE_RESP
            + "list项: id,channel(" + OpenApiDocs.CHANNEL + "),channelTxt,updateTime,name(令牌名称)。")
    public String openSettingListUserDefault(
            @ToolParam(description = "当前所在分页数，默认1", required = false) Integer current,
            @ToolParam(description = "每页大小，默认20，最大50", required = false) Integer pageSize) {
        return run(() -> openApiClient.post("/open/setting/listUserDefault", pageBody(current, pageSize, null)));
    }

    @Tool(description = "GET /open/setting/detailUserDefault - 默认配置详情。"
            + OpenApiDocs.RESULT
            + "data: id,channel,option(渠道参数),pre,updateTime,name,tokenId(消息令牌id;用户令牌为0)。")
    public String openSettingDetailUserDefault(@ToolParam(description = "默认配置编号") Long id) {
        return run(() -> openApiClient.get("/open/setting/detailUserDefault", query("id", id)));
    }

    @Tool(description = "POST /open/setting/addUserDefault - 新增默认配置。"
            + "必填: channel,option,pre,tokenId(用户令牌填0)。" + OpenApiDocs.CHANNEL + "。" + OpenApiDocs.RESULT)
    public String openSettingAddUserDefault(
            @ToolParam(description = OpenApiDocs.CHANNEL) String channel,
            @ToolParam(description = "渠道参数；webhook/cp需填具体编码") String option,
            @ToolParam(description = "预处理编码；无则空串") String pre,
            @ToolParam(description = "消息令牌id；用户令牌为0") Long tokenId) {
        JSONObject body = new JSONObject();
        body.set("channel", channel);
        body.set("option", option);
        body.set("pre", pre);
        body.set("tokenId", tokenId);
        return run(() -> openApiClient.post("/open/setting/addUserDefault", body));
    }

    @Tool(description = "POST /open/setting/editUserDefault - 修改默认配置。"
            + "必填: id,channel；可选option/pre/tokenId。整体覆盖：option/pre不传即清空，tokenId不传保持原令牌。"
            + OpenApiDocs.RESULT + "data: 如修改成功。")
    public String openSettingEditUserDefault(
            @ToolParam(description = "默认配置编号") Long id,
            @ToolParam(description = OpenApiDocs.CHANNEL) String channel,
            @ToolParam(description = "渠道参数；不传即清空", required = false) String option,
            @ToolParam(description = "预处理编码；不传即清空", required = false) String pre,
            @ToolParam(description = "消息令牌id；用户令牌为0；不传保持原令牌", required = false) Long tokenId) {
        JSONObject body = new JSONObject();
        body.set("id", id);
        body.set("channel", channel);
        body.set("option", option);
        body.set("pre", pre);
        body.set("tokenId", tokenId);
        return run(() -> openApiClient.post("/open/setting/editUserDefault", body));
    }

    @Tool(description = "DELETE /open/setting/deleteUserDefault - 高风险：删除默认配置。"
            + OpenApiDocs.RESULT + "data: 如默认配置删除成功。")
    public String openSettingDeleteUserDefault(@ToolParam(description = "默认配置编号") Long id) {
        return run(() -> openApiClient.delete("/open/setting/deleteUserDefault", query("id", id)));
    }

    @Tool(description = "GET /open/setting/changeRecevieLimit - 修改接收消息限制。recevieLimit:0接收全部/1不接收。"
            + OpenApiDocs.RESULT)
    public String openSettingChangeReceiveLimit(
            @ToolParam(description = "0-接收全部，1-不接收消息") Integer recevieLimit) {
        return run(() -> openApiClient.get("/open/setting/changeRecevieLimit", query("recevieLimit", recevieLimit)));
    }

    @Tool(description = "GET /open/setting/changeIsSend - 开启/关闭发送。isSend:0禁用/1启用。" + OpenApiDocs.RESULT)
    public String openSettingChangeIsSend(@ToolParam(description = "0-禁用，1-启用") Integer isSend) {
        return run(() -> openApiClient.get("/open/setting/changeIsSend", query("isSend", isSend)));
    }

    @Tool(description = "GET /open/setting/changeOpenMessageType - 修改打开消息方式。openMessageType:0 H5/1小程序。"
            + OpenApiDocs.RESULT)
    public String openSettingChangeOpenMessageType(
            @ToolParam(description = "0:H5，1:小程序") Integer openMessageType) {
        return run(() -> openApiClient.get("/open/setting/changeOpenMessageType",
                query("openMessageType", openMessageType)));
    }

    @Tool(description = "GET /open/setting/extension - 微信渠道消息转发(同步浏览器插件/App)。forward按位:0关闭/1插件/2App/3插件+App。"
            + OpenApiDocs.RESULT)
    public String openSettingExtension(@ToolParam(description = "按位组合：0关闭，1浏览器插件，2App，3插件+App") Integer forward) {
        return run(() -> openApiClient.get("/open/setting/extension", query("forward", forward)));
    }

    @Tool(description = "GET /open/setting/showIp - 修改消息详情中是否显示发送方IP。showIp:0隐藏/1显示。"
            + OpenApiDocs.RESULT)
    public String openSettingShowIp(@ToolParam(description = "0:隐藏，1:显示") Integer showIp) {
        return run(() -> openApiClient.get("/open/setting/showIp", query("showIp", showIp)));
    }
}
