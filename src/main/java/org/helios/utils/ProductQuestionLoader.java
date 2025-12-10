package org.helios.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.helios.model.AbstractConsultationQuestion;
import org.helios.model.ConsultationQuestion;
import org.helios.model.ConsultationSubQuestion;
import org.helios.model.QuestionType;
import org.springframework.stereotype.Component;

import javax.validation.ValidationException;
import java.io.File;
import java.io.IOException;
import java.util.*;

@Component
public class ProductQuestionLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Collection<ConsultationQuestion> loadQuestions(File file) throws IOException {
        Collection<ConsultationQuestion> questions = objectMapper.readValue(
                file, new TypeReference<List<ConsultationQuestion>>(){});

        validateQuestions(questions);

        return questions;
    }

    private void validateQuestions(Collection<ConsultationQuestion> questions) {
        // We could rely on javax validation for some of the checks we do here (question not being null),
        // but not for some of the other checks (lowerLimit only provided only for question of numeric type),
        // So we just have all the validation rules here
        Set<String> questionIds = new HashSet<>();
        for (ConsultationQuestion question: questions) {
            this.validateQuestion(question);

            if (questionIds.contains(question.getQuestionId())) {
                throw new ValidationException("Same question id used in multiple questions");
            }
            questionIds.add(question.getQuestionId());
            if (question.getSubQuestions() != null) {
                for (ConsultationSubQuestion subQuestion: question.getSubQuestions()) {
                    if (questionIds.contains(subQuestion.getQuestionId())) {
                        throw new ValidationException("Same question id used in multiple questions");
                    }
                    questionIds.add(subQuestion.getQuestionId());
                }
            }
        }
    }

    private void validateQuestion(ConsultationQuestion question) {
        validateAbstractQuestion(question);
        if (question.getSubQuestions() != null) {
            question.getSubQuestions().forEach(this::validateAbstractQuestion);
        }
    }

    private void validateAbstractQuestion(AbstractConsultationQuestion question) {
        if (question.getQuestionId() == null || question.getQuestionId().isEmpty()) {
            throw new ValidationException("Question id cannot be null");
        }
        if (question.getQuestion() == null || question.getQuestion().isEmpty()) {
            throw new ValidationException("Question cannot be null");
        }
        if (question.getQuestionType() == null) {
            throw new ValidationException("Question type cannot be null");
        }
        if (!QuestionType.SELECT_SINGLE_VALUE.equals(question.getQuestionType()) &&
                !QuestionType.SELECT_MULTIPLE_VALUES.equals(question.getQuestionType())) {
            if (question.getChoices() != null && !question.getChoices().isEmpty()) {
                throw new ValidationException("Choices provided for a question with a non-select type");
            }
        }
        if (!QuestionType.INT_NUMBER.equals(question.getQuestionType())) {
            if (question.getLowerLimit() != null) {
                throw new ValidationException("Lower limit provided for a not numeric question");
            }
            if (question.getUpperLimit() != null) {
                throw new ValidationException("Upper limit provided for a not numeric question");
            }
        }
        if (question.getLowerLimit() != null) {
            if (question.getRejectionMessage() == null || question.getRejectionMessage().isEmpty()) {
                throw new ValidationException("No rejection message provided for question with lower limit to reject");
            }
        }
        if (question.getUpperLimit() != null) {
            if (question.getRejectionMessage() == null || question.getRejectionMessage().isEmpty()) {
                throw new ValidationException("No rejection message provided for question with upper limit to reject");
            }
        }
        if (question.getAnswersToReject() != null && !question.getAnswersToReject().isEmpty()) {
            if (question.getRejectionMessage() == null || question.getRejectionMessage().isEmpty()) {
                throw new ValidationException("No rejection message provided for question with answer options to reject");
            }
        }
    }

}
