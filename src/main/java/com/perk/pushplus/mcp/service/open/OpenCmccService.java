package com.perk.pushplus.mcp.service.open;

import cn.hutool.json.JSONObject;
import com.perk.pushplus.mcp.client.OpenApiClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class OpenCmccService extends OpenToolSupport {

    public OpenCmccService(OpenApiClient openApiClient) {
        super(openApiClient);
    }

    @Tool(description = "POST /open/cmcc/bind - 绑定新消息ClawBot。"
            + "必填: apiKey(中国移动新消息 Channel API Key，必须以ak_或app_开头)。"
            + "需先在手机5G消息「新消息ClawBot」应用号中获取API Key。仅支持中国移动用户。"
            + "绑定成功后可用 /send 且 channel=cmcc，无需option。"
            + OpenApiDocs.RESULT)
    public String openCmccBind(@ToolParam(description = "中国移动新消息 Channel API Key，必须以ak_或app_开头") String apiKey) {
        JSONObject json = new JSONObject();
        json.set("apiKey", apiKey);
        return run(() -> openApiClient.post("/open/cmcc/bind", json));
    }

    @Tool(description = "GET /open/cmcc/info - 查询新消息ClawBot绑定状态。无参数。"
            + OpenApiDocs.RESULT
            + "data: bound(0未绑定/1已绑定), apiKeyMasked(脱敏后的API Key), createTime(绑定时间)。")
    public String openCmccInfo() {
        return run(() -> openApiClient.get("/open/cmcc/info", null));
    }

    @Tool(description = "GET /open/cmcc/unbind - 高风险：解绑新消息ClawBot。无参数。" + OpenApiDocs.RESULT)
    public String openCmccUnbind() {
        return run(() -> openApiClient.get("/open/cmcc/unbind", null));
    }

    @Tool(description = "GET /open/cmcc/test - 发送新消息ClawBot测试消息。无参数。"
            + "未绑定会返回「未绑定新消息ClawBot」。测试成功后请到手机5G消息应用号中查看。"
            + OpenApiDocs.RESULT)
    public String openCmccTest() {
        return run(() -> openApiClient.get("/open/cmcc/test", null));
    }
}
