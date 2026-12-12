package com.perk.pushplus.mcp.service.open;

import cn.hutool.json.JSONObject;
import com.perk.pushplus.mcp.client.OpenApiClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class OpenFriendService extends OpenToolSupport {

    public OpenFriendService(OpenApiClient openApiClient) {
        super(openApiClient);
    }

    @Tool(description = "GET /open/friend/getQrCode - 获取个人二维码。"
            + "appId可选; content自定义回调参数; second默认604800最长30天; scanCount:1-999或-1无限。"
            + OpenApiDocs.RESULT + "data: qrCodeImgUrl。")
    public String openFriendGetQrCode(
            @ToolParam(description = "微信公众号Id", required = false) String appId,
            @ToolParam(description = "自定义参数，扫描后回调", required = false) String content,
            @ToolParam(description = "有效期秒；默认604800，最长30天", required = false) Integer second,
            @ToolParam(description = "可扫码次数；1-999，-1无限", required = false) Integer scanCount) {
        return run(() -> openApiClient.get("/open/friend/getQrCode",
                query("appId", appId, "content", content, "second", second, "scanCount", scanCount)));
    }

    @Tool(description = "POST /open/friend/list - 好友列表。"
            + OpenApiDocs.PAGE_REQ + OpenApiDocs.RESULT + OpenApiDocs.PAGE_RESP
            + "list项: id(好友编号),friendId,token(好友令牌),headImgUrl,nickName,"
            + "emailStatus,havePhone,isFollow,remark,createTime,"
            + "appId(好友关系所属的微信服务号appId,同一好友扫了不同服务号的个人二维码会有多条),appName(微信服务号名称)。")
    public String openFriendList(
            @ToolParam(description = "当前所在分页数，默认1", required = false) Integer current,
            @ToolParam(description = "每页大小，默认20，最大50", required = false) Integer pageSize) {
        return run(() -> openApiClient.post("/open/friend/list", pageBody(current, pageSize, null)));
    }

    @Tool(description = "GET /open/friend/deleteFriend - 高风险：删除好友。url参数friendId为好友列表friendId字段。"
            + OpenApiDocs.RESULT)
    public String openFriendDelete(
            @ToolParam(description = "好友id（列表friendId字段）") Long friendId,
            @ToolParam(description = "微信公众号Id", required = false) String appId) {
        return run(() -> openApiClient.get("/open/friend/deleteFriend",
                query("friendId", friendId, "appId", appId)));
    }

    @Tool(description = "POST /open/friend/editRemark - 修改好友备注。id=列表id字段，remark必填。"
            + OpenApiDocs.RESULT)
    public String openFriendEditRemark(
            @ToolParam(description = "好友编号（列表id字段）") Long id,
            @ToolParam(description = "好友备注") String remark) {
        JSONObject body = new JSONObject();
        body.set("id", id);
        body.set("remark", remark);
        return run(() -> openApiClient.post("/open/friend/editRemark", body));
    }

    @Tool(description = "POST /open/friend/addBlacklist - 高风险：将好友加入黑名单。"
            + "黑名单按微信服务号区分：传appId只解除双方在该服务号下的好友关系，对方无法再通过该服务号添加你，其他服务号不受影响；"
            + "不传appId会拉黑该好友在所有服务号下的关系。不能将自己加入黑名单，仅可将已有好友加入。"
            + "url参数friendId为好友列表friendId字段，appId取好友列表同一条记录的appId字段（为空时传空字符串）。"
            + OpenApiDocs.RESULT)
    public String openFriendAddBlacklist(
            @ToolParam(description = "好友id（列表friendId字段）") Long friendId,
            @ToolParam(description = "微信服务号appId（好友列表同一条记录的appId字段，为空时传空字符串）；不传则拉黑所有服务号",
                    required = false) String appId) {
        if ("".equals(appId)) {
            // buildUrl 会丢掉空字符串的参数，appId 为空时直接拼在路径上，否则会变成拉黑所有服务号
            return run(() -> openApiClient.post("/open/friend/addBlacklist?friendId=" + friendId + "&appId=", null));
        }
        return run(() -> openApiClient.post("/open/friend/addBlacklist",
                query("friendId", friendId, "appId", appId), null));
    }

    @Tool(description = "POST /open/friend/blacklistList - 好友黑名单列表。按微信服务号区分，同一好友在多个服务号下被拉黑时有多条。"
            + OpenApiDocs.PAGE_REQ + OpenApiDocs.RESULT + OpenApiDocs.PAGE_RESP
            + "list项: id(黑名单记录ID,解除时使用),friendId,appId(在哪个微信服务号下拉黑的,早期没记录服务号的为空字符串),"
            + "appName(微信服务号名称),nickName,headImgUrl,createTime。")
    public String openFriendBlacklistList(
            @ToolParam(description = "当前所在分页数，默认1", required = false) Integer current,
            @ToolParam(description = "每页大小，默认20，最大50", required = false) Integer pageSize) {
        return run(() -> openApiClient.post("/open/friend/blacklistList", pageBody(current, pageSize, null)));
    }

    @Tool(description = "POST /open/friend/removeBlacklist - 高风险：解除好友黑名单。"
            + "只解除该记录对应微信服务号下的拉黑；解除后不会自动恢复好友关系，需重新扫码添加。url参数id为黑名单列表id字段。"
            + OpenApiDocs.RESULT)
    public String openFriendRemoveBlacklist(
            @ToolParam(description = "黑名单记录ID（列表id字段）") Long id) {
        return run(() -> openApiClient.post("/open/friend/removeBlacklist",
                query("id", id), null));
    }
}
