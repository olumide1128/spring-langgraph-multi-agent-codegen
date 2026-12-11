package com.agent.codegen.graph;

import com.agent.codegen.dto.MethodResponse;
import com.agent.codegen.exception.GuardrailViolationException;
import com.agent.codegen.exception.LlmGenerationException;
import com.agent.codegen.graph.nodes.CoderNode;
import com.agent.codegen.graph.nodes.GuardrailNode;
import com.agent.codegen.graph.nodes.ReviewerNode;
import dev.langchain4j.model.chat.ChatModel;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.StateGraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

@Service
public class MethodWorkflowService {

    private static final Logger log = LoggerFactory.getLogger(MethodWorkflowService.class);
    private static final int MAX_ATTEMPTS = 3;
    private final CompiledGraph<MethodGraphState> compiledGraph;

    public MethodWorkflowService(
            GuardrailNode guardrailNode,
            CoderNode coderNode,
            ReviewerNode reviewerNode) throws Exception {

        StateGraph<MethodGraphState> graph = new StateGraph<>(MethodGraphState::new)
                .addNode("guardrail", node_async(guardrailNode))
                .addNode("coder", node_async(coderNode))
                .addNode("reviewer", node_async(reviewerNode))

                // Entry point -> Guardrail
                .addEdge(START, "guardrail")

                // Conditional routing after Guardrail
                .addConditionalEdges(
                        "guardrail",
                        edge_async(state -> state.isSafeAndInScope() ? "proceed" : "reject"),
                        Map.of(
                                "proceed", "coder",
                                "reject", END
                        )
                )

                // Coder -> Reviewer
                .addEdge("coder", "reviewer")

                // Self-correction loop after Reviewer
                .addConditionalEdges(
                        "reviewer",
                        edge_async(state -> {
                            if (state.isApproved() || state.getAttempts() >= MAX_ATTEMPTS) {
                                return "finish";
                            }
                            return "retry";
                        }),
                        Map.of(
                                "finish", END,
                                "retry", "coder"
                        )
                );

        this.compiledGraph = graph.compile();
    }

    public MethodResponse generateMethod(String requirement) {
        MethodGraphState finalState;
        try {
            finalState = compiledGraph
                    .invoke(Map.of(MethodGraphState.REQUIREMENT, requirement))
                    .orElseThrow(() -> new IllegalStateException("Workflow failed to produce a final state."));
        } catch (Exception ex) {
            log.error("LangGraph workflow execution failed", ex);
            throw new LlmGenerationException("Failed to generate Java method from upstream LLM provider.", ex);
        }

        if (!finalState.isSafeAndInScope()) {
            log.info("Guardrail violation detected: {}", finalState.getRejectionReason());
            throw new GuardrailViolationException(finalState.getRejectionReason());
        }

        log.info("Method generation completed in {} attempt(s) [approved={}]",
                finalState.getAttempts(), finalState.isApproved());

        return new MethodResponse(finalState.getGeneratedCode());
    }
}
