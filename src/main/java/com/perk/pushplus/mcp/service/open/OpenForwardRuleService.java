package com.perk.pushplus.mcp.service.open;

import cn.hutool.json.JSONObject;
import com.perk.pushplus.mcp.client.OpenApiClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class OpenForwardRuleService extends OpenToolSupport {

    public OpenForwardRuleService(OpenApiClient openApiClient) {
        super(openApiClient);
    }

    @Tool(description = "POST /open/forwardRule/list - 消息规则列表(需会员才能开启)。"
            + OpenApiDocs.PAGE_REQ + OpenApiDocs.RESULT + OpenApiDocs.PAGE_RESP
            + "list项: id,tokenId(-1全部令牌/0用户令牌/>0消息令牌id),tokenName,ruleName,"
            + OpenApiDocs.FORWARD_SOURCE + ",sourceTypeName,status(1启用/0停用),sort,conditionExpr,targetCount,createTime。")
    public String openForwardRuleList(
            @ToolParam(description = "当前所在分页数，默认1", required = false) Integer current,
            @ToolParam(description = "每页大小，默认20，最大50", required = false) Integer pageSize) {
        return run(() -> openApiClient.post("/open/forwardRule/list", pageBody(current, pageSize, null)));
    }

    @Tool(description = "GET /open/forwardRule/detail - 消息规则详情(需会员才能开启)。"
            + OpenApiDocs.RESULT
            + "data含规则字段、condition(图形化条件)、variables、targets。"
            + OpenApiDocs.FORWARD_SOURCE + "。" + OpenApiDocs.FORWARD_VAR_SOURCE + "。"
            + OpenApiDocs.FORWARD_EXTRACT)
    public String openForwardRuleDetail(@ToolParam(description = "规则编号") Long ruleId) {
        return run(() -> openApiClient.get("/open/forwardRule/detail", query("ruleId", ruleId)));
    }

    @Tool(description = "POST /open/forwardRule/add - 新增消息规则(需会员才能开启)。"
            + "必填: ruleName。可选: tokenId(-1全部/0用户令牌),sourceType,status,sort,"
            + "condition(图形化条件JSON),conditionExpr,titleTemplate,contentTemplate,template,pre,"
            + "stopOnMatch,limitPeriod,limitCount,activeStartTime,activeEndTime,activeWeekdays,remark,"
            + "variables(变量JSON数组),targets(发送目标JSON数组)。"
            + OpenApiDocs.FORWARD_SOURCE + "。" + OpenApiDocs.RESULT)
    public String openForwardRuleAdd(
            @ToolParam(description = "规则名称") String ruleName,
            @ToolParam(description = "绑定令牌；-1全部令牌，0用户令牌，大于0为消息令牌id", required = false) Long tokenId,
            @ToolParam(description = OpenApiDocs.FORWARD_SOURCE, required = false) Integer sourceType,
            @ToolParam(description = "状态；1-启用，0-停用", required = false) Integer status,
            @ToolParam(description = "匹配顺序，越小越先匹配", required = false) Integer sort,
            @ToolParam(description = "图形化触发条件JSON，如 {\"logic\":\"and\",\"items\":[{\"varName\":\"alertState\",\"operator\":\"eq\",\"value\":\"ALERT\"}]}", required = false) String condition,
            @ToolParam(description = "手写触发条件表达式；仅在没有图形化条件时使用", required = false) String conditionExpr,
            @ToolParam(description = "消息标题模板；为空则用原始标题。支持{{变量名}}", required = false) String titleTemplate,
            @ToolParam(description = "消息内容模板；为空则用原始内容。支持{{变量名}}", required = false) String contentTemplate,
            @ToolParam(description = "消息模板；html/markdown/txt/json，或{{变量名}}", required = false) String template,
            @ToolParam(description = "预处理编码；支持{{变量名}}", required = false) String pre,
            @ToolParam(description = "命中后是否不再匹配后续规则；1-是，0-否", required = false) Integer stopOnMatch,
            @ToolParam(description = "频率限制周期，单位秒；0不限制", required = false) Integer limitPeriod,
            @ToolParam(description = "频率限制周期内最大触发次数；0不限制", required = false) Integer limitCount,
            @ToolParam(description = "触发时间段开始，HH:mm", required = false) String activeStartTime,
            @ToolParam(description = "触发时间段结束，HH:mm", required = false) String activeEndTime,
            @ToolParam(description = "触发星期，逗号分隔1-7，例如1,2,3,4,5", required = false) String activeWeekdays,
            @ToolParam(description = "备注", required = false) String remark,
            @ToolParam(description = "模板变量JSON数组。项含varName,sourceType,extractType,extractKey,defaultValue,sort。"
                    + OpenApiDocs.FORWARD_VAR_SOURCE + "。" + OpenApiDocs.FORWARD_EXTRACT, required = false) String variables,
            @ToolParam(description = "发送目标JSON数组。项含channel,option,messageType(one/topic/friend),topic,to,sort", required = false) String targets) {
        return run(() -> openApiClient.post("/open/forwardRule/add",
                buildSaveBody(null, ruleName, tokenId, sourceType, status, sort, condition, conditionExpr,
                        titleTemplate, contentTemplate, template, pre, stopOnMatch, limitPeriod, limitCount,
                        activeStartTime, activeEndTime, activeWeekdays, remark, variables, targets)));
    }

    @Tool(description = "POST /open/forwardRule/edit - 修改消息规则(需会员才能开启)；整体覆盖，未传的条件、预处理、模板、生效时段、备注、变量、发送目标都会被清空，先用详情接口取回完整规则再改。"
            + "必填: id,ruleName。其余同新增。" + OpenApiDocs.RESULT)
    public String openForwardRuleEdit(
            @ToolParam(description = "规则编号") Long id,
            @ToolParam(description = "规则名称") String ruleName,
            @ToolParam(description = "绑定令牌；-1全部令牌，0用户令牌，大于0为消息令牌id", required = false) Long tokenId,
            @ToolParam(description = OpenApiDocs.FORWARD_SOURCE, required = false) Integer sourceType,
            @ToolParam(description = "状态；1-启用，0-停用", required = false) Integer status,
            @ToolParam(description = "匹配顺序，越小越先匹配", required = false) Integer sort,
            @ToolParam(description = "图形化触发条件JSON", required = false) String condition,
            @ToolParam(description = "手写触发条件表达式", required = false) String conditionExpr,
            @ToolParam(description = "消息标题模板", required = false) String titleTemplate,
            @ToolParam(description = "消息内容模板", required = false) String contentTemplate,
            @ToolParam(description = "消息模板；html/markdown/txt/json", required = false) String template,
            @ToolParam(description = "预处理编码", required = false) String pre,
            @ToolParam(description = "命中后是否不再匹配后续规则；1-是，0-否", required = false) Integer stopOnMatch,
            @ToolParam(description = "频率限制周期，单位秒；0不限制", required = false) Integer limitPeriod,
            @ToolParam(description = "频率限制周期内最大触发次数；0不限制", required = false) Integer limitCount,
            @ToolParam(description = "触发时间段开始，HH:mm", required = false) String activeStartTime,
            @ToolParam(description = "触发时间段结束，HH:mm", required = false) String activeEndTime,
            @ToolParam(description = "触发星期，逗号分隔1-7", required = false) String activeWeekdays,
            @ToolParam(description = "备注", required = false) String remark,
            @ToolParam(description = "模板变量JSON数组", required = false) String variables,
            @ToolParam(description = "发送目标JSON数组", required = false) String targets) {
        return run(() -> openApiClient.post("/open/forwardRule/edit",
                buildSaveBody(id, ruleName, tokenId, sourceType, status, sort, condition, conditionExpr,
                        titleTemplate, contentTemplate, template, pre, stopOnMatch, limitPeriod, limitCount,
                        activeStartTime, activeEndTime, activeWeekdays, remark, variables, targets)));
    }

    @Tool(description = "DELETE /open/forwardRule/delete - 高风险：删除消息规则。" + OpenApiDocs.RESULT)
    public String openForwardRuleDelete(@ToolParam(description = "规则编号") Long ruleId) {
        return run(() -> openApiClient.delete("/open/forwardRule/delete", query("ruleId", ruleId)));
    }

    @Tool(description = "GET /open/forwardRule/changeStatus - 启用或停用消息规则。"
            + "status:1启用,0停用。" + OpenApiDocs.RESULT)
    public String openForwardRuleChangeStatus(
            @ToolParam(description = "规则编号") Long ruleId,
            @ToolParam(description = "状态；1-启用，0-停用") Integer status) {
        return run(() -> openApiClient.get("/open/forwardRule/changeStatus",
                query("ruleId", ruleId, "status", status)));
    }

    @Tool(description = "POST /open/forwardRule/test - 用模拟请求测试规则，不会真正发送(需会员才能开启)。"
            + OpenApiDocs.RESULT
            + "data: variables(提取到的变量),matched,conditionExpr,errorMessage,title,content,template。")
    public String openForwardRuleTest(
            @ToolParam(description = "模拟来源；1-消息接口，2-邮件", required = false) Integer sourceType,
            @ToolParam(description = "模拟请求的Content-Type", required = false) String contentType,
            @ToolParam(description = "模拟请求头JSON对象", required = false) String headers,
            @ToolParam(description = "模拟Query参数JSON对象", required = false) String query,
            @ToolParam(description = "模拟请求体；邮件来源时作为邮件正文", required = false) String body,
            @ToolParam(description = "模拟原始标题；邮件来源时作为邮件主题", required = false) String title,
            @ToolParam(description = "模拟发件人，邮件来源时使用", required = false) String mailFrom,
            @ToolParam(description = "模拟收件人，邮件来源时使用", required = false) String mailTo,
            @ToolParam(description = "模拟抄送，邮件来源时使用", required = false) String mailCc,
            @ToolParam(description = "图形化触发条件JSON", required = false) String condition,
            @ToolParam(description = "手写触发条件表达式", required = false) String conditionExpr,
            @ToolParam(description = "通知标题模板", required = false) String titleTemplate,
            @ToolParam(description = "通知正文模板", required = false) String contentTemplate,
            @ToolParam(description = "消息模板", required = false) String template,
            @ToolParam(description = "预处理编码", required = false) String pre,
            @ToolParam(description = "模板变量JSON数组", required = false) String variables) {
        JSONObject json = new JSONObject();
        putIfPresent(json, "sourceType", sourceType);
        putIfPresent(json, "contentType", contentType);
        putIfPresent(json, "headers", parseJsonOrNull(headers));
        putIfPresent(json, "query", parseJsonOrNull(query));
        putIfPresent(json, "body", body);
        putIfPresent(json, "title", title);
        putIfPresent(json, "mailFrom", mailFrom);
        putIfPresent(json, "mailTo", mailTo);
        putIfPresent(json, "mailCc", mailCc);
        putIfPresent(json, "condition", parseJsonOrNull(condition));
        putIfPresent(json, "conditionExpr", conditionExpr);
        putIfPresent(json, "titleTemplate", titleTemplate);
        putIfPresent(json, "contentTemplate", contentTemplate);
        putIfPresent(json, "template", template);
        putIfPresent(json, "pre", pre);
        putIfPresent(json, "variables", parseJsonOrNull(variables));
        return run(() -> openApiClient.post("/open/forwardRule/test", json));
    }

    @Tool(description = "GET /open/forwardRule/setting - 获取消息规则总开关。"
            + OpenApiDocs.RESULT + OpenApiDocs.FORWARD_MODE)
    public String openForwardRuleGetSetting() {
        return run(() -> openApiClient.get("/open/forwardRule/setting", null));
    }

    @Tool(description = "GET /open/forwardRule/setting - 设置消息规则总开关。"
            + "mode为1或2时需开通会员，否则返回「消息规则需开通会员后才能开启」。"
            + OpenApiDocs.FORWARD_MODE + "。" + OpenApiDocs.RESULT)
    public String openForwardRuleSaveSetting(
            @ToolParam(description = OpenApiDocs.FORWARD_MODE) Integer mode) {
        return run(() -> openApiClient.get("/open/forwardRule/setting", query("mode", mode)));
    }

    private JSONObject buildSaveBody(
            Long id, String ruleName, Long tokenId, Integer sourceType, Integer status, Integer sort,
            String condition, String conditionExpr, String titleTemplate, String contentTemplate,
            String template, String pre, Integer stopOnMatch, Integer limitPeriod, Integer limitCount,
            String activeStartTime, String activeEndTime, String activeWeekdays, String remark,
            String variables, String targets) {
        JSONObject json = new JSONObject();
        putIfPresent(json, "id", id);
        putIfPresent(json, "ruleName", ruleName);
        putIfPresent(json, "tokenId", tokenId);
        putIfPresent(json, "sourceType", sourceType);
        putIfPresent(json, "status", status);
        putIfPresent(json, "sort", sort);
        putIfPresent(json, "condition", parseJsonOrNull(condition));
        putIfPresent(json, "conditionExpr", conditionExpr);
        putIfPresent(json, "titleTemplate", titleTemplate);
        putIfPresent(json, "contentTemplate", contentTemplate);
        putIfPresent(json, "template", template);
        putIfPresent(json, "pre", pre);
        putIfPresent(json, "stopOnMatch", stopOnMatch);
        putIfPresent(json, "limitPeriod", limitPeriod);
        putIfPresent(json, "limitCount", limitCount);
        putIfPresent(json, "activeStartTime", activeStartTime);
        putIfPresent(json, "activeEndTime", activeEndTime);
        putIfPresent(json, "activeWeekdays", activeWeekdays);
        putIfPresent(json, "remark", remark);
        putIfPresent(json, "variables", parseJsonOrNull(variables));
        putIfPresent(json, "targets", parseJsonOrNull(targets));
        return json;
    }
}
