package com.juniorscenter.minikadimlar.service.dtos;

import jakarta.validation.constraints.NotNull;

public record KnowledgeApprovalRequest(
        @NotNull
        Boolean approved
) {}