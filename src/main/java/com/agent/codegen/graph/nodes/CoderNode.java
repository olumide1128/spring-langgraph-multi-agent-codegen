package com.agent.codegen.graph.nodes;

import com.agent.codegen.graph.MethodGraphState;
import dev.langchain4j.model.chat.ChatModel;
import org.bsc.langgraph4j.action.NodeAction;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CoderNode implements NodeAction<MethodGraphState> {

    private final ChatModel chatModel;

    public CoderNode(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public Map<String, Object> apply(MethodGraphState state) {
        int currentAttempt = state.getAttempts() + 1;

        StringBuilder prompt = new StringBuilder("""
                You are a helpful Java tutor for college students.
                Write a single, clean, well-documented Java 17 method for the following requirement.
                Include brief Javadoc comments and handle null/edge cases safely.
                Return ONLY the Java method code (no markdown fences or extra chatter).

                Requirement: %s
                """.formatted(state.getRequirement()));

        if (!state.getReviewFeedback().isEmpty()) {
            prompt.append("""

                    Your previous attempt had issues:
                    %s

                    Previous Code:
                    %s

                    Fix all issues and return the improved Java method.
                    """.formatted(state.getReviewFeedback(), state.getGeneratedCode()));
        }

        String generatedCode = chatModel.chat(prompt.toString()).trim();

        return Map.of(
                MethodGraphState.GENERATED_CODE, generatedCode,
                MethodGraphState.ATTEMPTS, currentAttempt
        );
    }
}
