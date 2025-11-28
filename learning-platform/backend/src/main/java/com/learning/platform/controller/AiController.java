package com.learning.platform.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {

    /**
     * 学习智能助手统一入口。
     * 当前实现仅返回示例占位回复，便于前端打通流程。
     * 后续你可以在这里接入阿里云百炼 / 通义千问的 HTTP 调用，
     * 并将大模型返回的内容放到 reply 字段中。
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, Object> body) {
        Object msgObj = body.get("message");
        String message = msgObj == null ? "" : msgObj.toString();

        // 前端会传递完整对话历史 history，当前在本地根据问题做简单规则回复
        Object historyObj = body.get("history");

        String reply;
        if (message.isEmpty()) {
            reply = "你好，我是学习智能助手。请先输入你的学习问题，例如：如何规划这门课的学习？";
        } else {
            String lower = message.toLowerCase();

            if (message.contains("考试")) {
                reply = "关于考试复习，可以按以下步骤来：\n1）先弄清楚考试范围和题型结构；\n2）根据重难点列出知识点清单；\n3）先过一遍课堂笔记和教材，再用真题/模拟题查漏补缺；\n4）最后一周以做题+错题回顾为主，不再大面积新增内容。";
            } else if (message.contains("作业") || message.contains("作业") || lower.contains("homework")) {
                reply = "在完成作业时，建议：\n1）先自己独立思考并尝试完成；\n2）遇到不会的题，先回看相关知识点和课堂示例；\n3）对照参考答案时，不只是看结果，而是理解每一步推理；\n4）把错题和模糊的地方记录下来，作为下次复习清单。";
            } else if (message.contains("规划") || message.contains("计划") || lower.contains("plan")) {
                reply = "学习规划可以从三个维度来拆分：\n1）时间维度：给每天/每周设定固定学习时段；\n2）内容维度：按章节或知识模块列出要完成的任务；\n3）反馈维度：每周做一次小总结，记录完成情况和下周需要改进的地方。";
            } else if (message.contains("视频") || message.contains("课程") || lower.contains("video")) {
                reply = "在看课程视频时，可以尝试：\n1）先快速浏览目录，带着问题去看；\n2）一倍速精听重点部分，遇到难点可以适当减速和暂停做笔记；\n3）看完后，用 3~5 句话自己复述本节内容，检验是否真正理解；\n4）配合课后练习或课内示例，加深记忆。";
            } else if (message.contains("练习") || message.contains("刷题") || lower.contains("practice")) {
                reply = "针对练习/刷题，可以这样安排：\n1）先做基础题，确保概念和公式都熟悉；\n2）再做综合题，训练分析和建模能力；\n3）每道错题都要标记，并写出错因（概念不清？粗心？审题问题？）；\n4）隔一段时间重新做一遍错题，直到能独立完成为止。";
            } else {
                reply = "我已经收到你的问题：" + message + "。目前系统还没有接入在线大模型，我会给出一些通用的学习建议：\n1）先梳理与你问题相关的知识点目录；\n2）针对每个知识点找 1~2 个例题或应用场景；\n3）尝试自己讲一遍解决思路，如果讲不清楚，就回到教材/课堂笔记再看一遍；\n4）可以把你的具体课程名称、章节和困惑点描述得更详细一些，我能给出更有针对性的建议。";
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("reply", reply);
        return ResponseEntity.ok(result);
    }
}
