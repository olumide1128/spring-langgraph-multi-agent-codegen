package com.agent.codegen.graph.nodes;

import com.agent.codegen.graph.MethodGraphState;
import dev.langchain4j.model.chat.ChatModel;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ReviewerNode implements NodeAction<MethodGraphState> {

    private final ChatModel chatModel;

    public ReviewerNode(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(MethodGraphState state) {
        String reviewPrompt = """
                You are a senior Java code reviewer checking code written for a college student.
                Verify that:
                1. It is valid Java 17 syntax and contains a complete Java method.
                2. It accurately fulfills this requirement: "%s"
                3. It handles obvious edge cases (like null or empty inputs) cleanly.

                Reply ONLY with 'PASS' if it meets all criteria, or 'FAIL: <concise bug list>'.

                Code to review:
                %s
                """.formatted(state.getRequirement(), state.getGeneratedCode());

        String verdict = chatModel.chat(reviewPrompt).trim();
        boolean approved = verdict.equalsIgnoreCase("PASS");

        return Map.of(
                MethodGraphState.APPROVED, approved,
                MethodGraphState.REVIEW_FEEDBACK, approved ? "" : verdict
        );
    }
}
