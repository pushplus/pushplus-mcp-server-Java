package com.perk.pushplus.mcp.service.open;

import cn.hutool.json.JSONObject;
import com.perk.pushplus.mcp.client.OpenApiClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class OpenForwardLogService extends OpenToolSupport {

    public OpenForwardLogService(OpenApiClient openApiClient) {
        super(openApiClient);
    }

    @Tool(description = "POST /open/forwardLog/list - 消息规则触发记录列表。"
            + OpenApiDocs.PAGE_REQ + "可按ruleId、matchResult筛选。"
            + OpenApiDocs.FORWARD_MATCH + "。"
            + OpenApiDocs.RESULT + OpenApiDocs.PAGE_RESP
            + "list项: id,ruleId,ruleName,sourceType,sourceTypeName,requestIp,matchResult,matchResultName,shortCodes,errorMessage,createTime。")
    public String openForwardLogList(
            @ToolParam(description = "当前所在分页数，默认1", required = false) Integer current,
            @ToolParam(description = "每页大小，默认20，最大50", required = false) Integer pageSize,
            @ToolParam(description = "按规则编号筛选", required = false) Long ruleId,
            @ToolParam(description = OpenApiDocs.FORWARD_MATCH, required = false) Integer matchResult) {
        JSONObject params = new JSONObject();
        putIfPresent(params, "ruleId", ruleId);
        putIfPresent(params, "matchResult", matchResult);
        return run(() -> openApiClient.post("/open/forwardLog/list",
                pageBody(current, pageSize, params.isEmpty() ? null : params)));
    }

    @Tool(description = "GET /open/forwardLog/detail - 触发记录详情。"
            + OpenApiDocs.RESULT
            + "data: id,ruleId,ruleName,sourceType,sourceTypeName,requestIp,requestMethod,"
            + "requestHeaders,requestQuery,requestBody,variables,matchResult,matchResultName,shortCodes,errorMessage,createTime。"
            + OpenApiDocs.FORWARD_MATCH)
    public String openForwardLogDetail(@ToolParam(description = "记录编号") Long logId) {
        return run(() -> openApiClient.get("/open/forwardLog/detail", query("logId", logId)));
    }
}
