package org.helios.model;

import lombok.Builder;
import lombok.Value;

import javax.validation.constraints.NotNull;
import java.util.Collection;

@Value
@Builder
public class ConsultationQuestionAnswer {

    @NotNull
    String questionId;
    @NotNull
    Collection<String> answers;
}
