package com.pollen.rag.chat;

import com.pollen.rag.common.BizException;
import com.pollen.rag.common.ErrorCode;
import com.pollen.rag.prompt.PromptMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PromptService {

    private static final String DEFAULT_SYSTEM_PROMPT = """
            你是企业内部知识库助手。请严格基于【参考资料】回答问题。

            规则：
            1. 只能使用参考资料中的信息，不得使用常识补充、不得推测。
            2. 每个结论后必须标注来源编号，格式 [1]、[2]；多条来源写作 [1][2]。
            3. 若参考资料不足以回答，直接回复"根据现有资料无法确定"，并说明缺少什么信息，禁止编造。
            4. 回答使用简体中文，先给结论，再给依据；涉及流程/步骤时用有序列表。
            5. 不要复述参考资料原文超过 3 句，需用自己的话归纳。

            【知识库】{{kb_name}}

            【参考资料】
            {{context}}

            【历史对话】
            {{history}}""";

    private final PromptMapper promptMapper;

    public PromptService(PromptMapper promptMapper) {
        this.promptMapper = promptMapper;
    }

    public PromptTemplate get(String code, long kbId) {
        List<PromptTemplate> rows = promptMapper.get(code, kbId);
        return rows.stream().findFirst().orElseGet(() -> defaultTemplate(code, kbId));
    }

    public PromptTemplate findById(long id) {
        PromptTemplate tpl = promptMapper.findById(id);
        if (tpl == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Prompt 模板不存在: " + id);
        }
        return tpl;
    }

    public List<PromptTemplate> list(long kbId) {
        return promptMapper.list(kbId);
    }

    public PromptTemplate update(long id, String name, String systemPrompt, String userPrompt) {
        PromptTemplate current = findById(id);
        int nextVersion = promptMapper.nextVersion(current.code(), current.kbId());
        promptMapper.disable(current.code(), current.kbId());
        long newId = promptMapper.insertTemplate(current.code(), current.kbId(),
                name == null || name.isBlank() ? current.name() : name,
                systemPrompt, userPrompt, nextVersion);
        return findById(newId == 0 ? id : newId);
    }

    public Map<String, String> preview(long id, String context, String question, String history, String kbName) {
        PromptTemplate tpl = findById(id);
        String safeContext = context == null || context.isBlank() ? "[1] 来源：示例文档\\n这是示例参考资料。" : context;
        String safeHistory = history == null || history.isBlank() ? "（无）" : history;
        String safeQuestion = question == null || question.isBlank() ? "示例问题" : question;
        String safeKbName = kbName == null || kbName.isBlank() ? "示例知识库" : kbName;
        return Map.of(
                "system", renderSystem(tpl, safeContext, safeHistory, safeKbName, safeQuestion),
                "user", renderUser(tpl, safeQuestion)
        );
    }

    public String renderSystem(PromptTemplate template, String context, String history,
                               String kbName, String question) {
        return template.systemPrompt()
                .replace("{{context}}", context)
                .replace("{{history}}", history)
                .replace("{{kb_name}}", kbName)
                .replace("{{question}}", question)
                .replace("{{citation_rule}}", "每个结论后必须标注来源编号，如 [1][2]。");
    }

    public String renderUser(PromptTemplate template, String question) {
        return template.userPrompt().replace("{{question}}", question);
    }

    private PromptTemplate defaultTemplate(String code, long kbId) {
        return new PromptTemplate(0, code, 0, "内置默认模板",
                DEFAULT_SYSTEM_PROMPT, "{{question}}", 1, true);
    }
}
