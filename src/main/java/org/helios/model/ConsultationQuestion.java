package org.helios.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Collection;

@Data
@SuperBuilder
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ConsultationQuestion extends AbstractConsultationQuestion {

    private boolean mandatory;
    private Collection<ConsultationSubQuestion> subQuestions;
}
