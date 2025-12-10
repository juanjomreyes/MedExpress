package org.helios.service;

import lombok.AllArgsConstructor;
import org.helios.model.*;
import org.helios.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor(onConstructor_ = @Autowired)
public class ConsultationService {

    private final ProductRepository productRepository;

    public Collection<ConsultationQuestion> getQuestionsForProduct(String productId) {
        if (!productRepository.doesProductExist(productId)) {
            return null;
        }

        return productRepository.getQuestionsForProduct(productId);
    }

    public ConsultationAnswersResponse checkAnswersForProduct(
            String productId,
            Collection<ConsultationQuestionAnswer> answers) {

        if (!productRepository.doesProductExist(productId)) {
            return null;
        }

        Map<String, Collection<String>> answersPerQuestionId = answers.stream()
                .collect(Collectors.toMap(
                        ConsultationQuestionAnswer::getQuestionId,
                        ConsultationQuestionAnswer::getAnswers));

        Collection<ConsultationQuestion> questions = productRepository.getQuestionsForProduct(productId);
        List<String> issues = new ArrayList<>();
        List<String> reasonsForRejection = new ArrayList<>();

        // First we check if all the answers given makes sense for the type of questions (single choice, numeric, etc.)
        for (ConsultationQuestion question: questions) {
            String issuesForQuestion = checkIfAnswersForQuestionAreValid(question, answersPerQuestionId);
            if (issuesForQuestion != null) {
                issues.add(issuesForQuestion);
            }
        }

        if (issues.isEmpty()) {
            // Then, if all the answers are valid, we check any reason for rejection for the given answers
            for (ConsultationQuestion question: questions) {
                String reasonForRejection = findReasonForRejection(question, answersPerQuestionId);
                if (reasonForRejection != null) {
                    reasonsForRejection.add(reasonForRejection);
                }
            }
        }

        return ConsultationAnswersResponse.builder()
                .medicationRejected(!issues.isEmpty() || !reasonsForRejection.isEmpty())
                .issues(issues)
                .reasonsForRejection(reasonsForRejection)
                .build();
    }

    private String checkIfAnswersForQuestionAreValid(
            ConsultationQuestion question,
            Map<String, Collection<String>> answersPerQuestionId) {

        // First we check if the question is mandatory
        Collection<String> answers = answersPerQuestionId.get(question.getQuestionId());
        if (answers == null || answers.isEmpty()) {
            if (question.isMandatory()) {
                return String.format("Question '%s' is mandatory and was not answered", question.getQuestion());
            }
            // No answer provided for the question, but it is not mandatory
            return null;
        }

        // Then we check if the answer given makes sense for the type of question (single choice, numeric, etc.)
        String issuesWithAnswer = checkAnswersAreCorrectForTheTypeOfQuestion(question, answers);
        if (issuesWithAnswer != null) {
            return issuesWithAnswer;
        }

        // Then, if there are subquestions to the question, we check the answers to those
        if (question.getSubQuestions() != null && !question.getSubQuestions().isEmpty()) {
            for (ConsultationSubQuestion subQuestion: question.getSubQuestions()) {
                Collection<String> subQuestionAnswers = answersPerQuestionId.get(subQuestion.getQuestionId());

                // First we check if the subquestion is mandatory, given the main question answer
                if (subQuestionAnswers == null || subQuestionAnswers.isEmpty()) {
                    if (subQuestion.getMandatoryForOptions() != null && !subQuestion.getMandatoryForOptions().isEmpty()) {
                        boolean isSubQuestionMandatory = answers.stream()
                                .anyMatch(answer -> subQuestion.getMandatoryForOptions().stream().anyMatch(a -> a.equalsIgnoreCase(answer)));
                        if (isSubQuestionMandatory) {
                            return String.format(
                                    "Sub-question '%s' is mandatory after question '%s' was answered with '%s' and was not answered",
                                    subQuestion.getQuestion(),
                                    question.getQuestion(),
                                    String.join(",", answers));
                        }
                    }
                    // No answer provided for the subquestion, but it is not mandatory
                    return null;
                }

                // Then we check if the answer given makes sense for the type of question (single choice, numeric, etc.)
                String issuesWithSubQuestionAnswer = checkAnswersAreCorrectForTheTypeOfQuestion(subQuestion, subQuestionAnswers);
                if (issuesWithSubQuestionAnswer != null) {
                    return issuesWithSubQuestionAnswer;
                }
            }
        }

        return null;
    }

    private String findReasonForRejection(
            ConsultationQuestion question,
            Map<String, Collection<String>> answersPerQuestionId) {

        Collection<String> answers = answersPerQuestionId.get(question.getQuestionId());

        if (answers != null && !answers.isEmpty()) {
            // First we check any reason for rejection for the given answer
            String reasonsForRejection = checkReasonsForRejection(question, answers);
            if (reasonsForRejection != null) {
                return reasonsForRejection;
            }

            // Then, if there are subquestions to the question, we check the answers to those
            if (question.getSubQuestions() != null && !question.getSubQuestions().isEmpty()) {
                for (ConsultationSubQuestion subQuestion : question.getSubQuestions()) {
                    Collection<String> subQuestionAnswers = answersPerQuestionId.get(subQuestion.getQuestionId());

                    if (subQuestionAnswers != null && !subQuestionAnswers.isEmpty()) {
                        // We check any reason for rejection for the given answer on the subquestion
                        String reasonsForRejectionOnSubQuestion = checkReasonsForRejection(subQuestion, subQuestionAnswers);
                        if (reasonsForRejectionOnSubQuestion != null) {
                            return reasonsForRejectionOnSubQuestion;
                        }
                    }
                }
            }
        }

        return null;
    }

    private String checkAnswersAreCorrectForTheTypeOfQuestion(
            AbstractConsultationQuestion question,
            Collection<String> answers) {

        if (answers.size() > 1 && !QuestionType.SELECT_MULTIPLE_VALUES.equals(question.getQuestionType())) {
            return String.format("Question '%s' requires a single answer", question.getQuestion());
        }

        if (QuestionType.INT_NUMBER.equals(question.getQuestionType())) {
            try {
                Integer.parseInt(answers.iterator().next());
            } catch (NumberFormatException e) {
                return String.format("Question '%s' requires a numeric answer", question.getQuestion());
            }
        }

        if (QuestionType.SELECT_SINGLE_VALUE.equals(question.getQuestionType()) ||
                QuestionType.SELECT_MULTIPLE_VALUES.equals(question.getQuestionType())) {
            Collection<String> invalidAnswers;
            if (question.getChoices() == null || question.getChoices().isEmpty()) {
                invalidAnswers = answers;
            } else {
                invalidAnswers = answers.stream()
                        // We iterate through all the choices and use noneMatch instead of !contains
                        // to compare ignore the case of the answers and choices
                        .filter(answer -> question.getChoices().stream().noneMatch(c -> c.equalsIgnoreCase(answer)))
                        .collect(Collectors.toList());
            }
            if (!invalidAnswers.isEmpty()) {
                return String.format(
                        "Invalid answers '%s' given for question '%s'",
                        String.join(",", invalidAnswers),
                        question.getQuestion());
            }
        }

        return null;
    }

    private String checkReasonsForRejection(
            AbstractConsultationQuestion question,
            Collection<String> answers) {

        if (QuestionType.INT_NUMBER.equals(question.getQuestionType())) {
            int answerNumber = Integer.parseInt(answers.iterator().next());
            if (question.getLowerLimit() != null && answerNumber < question.getLowerLimit()) {
                return question.getRejectionMessage();
            }
            if (question.getUpperLimit() != null && answerNumber > question.getUpperLimit()) {
                return question.getRejectionMessage();
            }
        }

        if (question.getAnswersToReject() != null && !question.getAnswersToReject().isEmpty()) {
            Collection<String> answersCausingReject = answers.stream()
                    // We iterate through all the choices and use anyMatch instead of contains
                    // to compare ignore the case of the answers and choices
                    .filter(answer -> question.getAnswersToReject().stream().anyMatch(a -> a.equalsIgnoreCase(answer)))
                    .collect(Collectors.toList());
            if (!answersCausingReject.isEmpty()) {
                return question.getRejectionMessage();
            }
        }

        return null;
    }
}
