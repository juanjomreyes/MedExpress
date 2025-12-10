package org.helios.model;

import lombok.Builder;
import lombok.Value;

import javax.validation.constraints.NotNull;
import java.util.Collection;

@Value
@Builder
public class ConsultationAnswersRequest {

    @NotNull
    String productId;
    @NotNull
    Collection<ConsultationQuestionAnswer> answers;
}
