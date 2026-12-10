package com.agent.codegen.graph;

import org.bsc.langgraph4j.state.AgentState;
import java.util.Map;

public class MethodGraphState extends AgentState {

    public static final String REQUIREMENT = "requirement";
    public static final String SAFE_AND_IN_SCOPE = "safeAndInScope";
    public static final String REJECTION_REASON = "rejectionReason";
    public static final String GENERATED_CODE = "generatedCode";
    public static final String REVIEW_FEEDBACK = "reviewFeedback";
    public static final String APPROVED = "approved";
    public static final String ATTEMPTS = "attempts";

    public MethodGraphState(Map<String, Object> initData) {
        super(initData);
    }

    public String getRequirement() {
        return this.<String>value(REQUIREMENT).orElse("");
    }

    public boolean isSafeAndInScope() {
        return this.<Boolean>value(SAFE_AND_IN_SCOPE).orElse(false);
    }

    public String getRejectionReason() {
        return this.<String>value(REJECTION_REASON).orElse("");
    }

    public String getGeneratedCode() {
        return this.<String>value(GENERATED_CODE).orElse("");
    }

    public String getReviewFeedback() {
        return this.<String>value(REVIEW_FEEDBACK).orElse("");
    }

    public boolean isApproved() {
        return this.<Boolean>value(APPROVED).orElse(false);
    }

    public int getAttempts() {
        return this.<Integer>value(ATTEMPTS).orElse(0);
    }
}
