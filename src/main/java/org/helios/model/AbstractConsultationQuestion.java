package org.helios.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Collection;

@Data
@SuperBuilder
@NoArgsConstructor
public class AbstractConsultationQuestion {

    private String questionId;
    private String question;
    private QuestionType questionType;
    private Collection<String> choices;
    private Integer lowerLimit;
    private Integer upperLimit;
    private Collection<String> answersToReject;
    private String rejectionMessage;
}
