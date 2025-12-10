package org.helios.service;

import org.helios.model.*;
import org.helios.repository.ProductRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Collection;
import java.util.List;

public class ConsultationServiceTest {

    private ConsultationService consultationService;

    @Mock
    private ProductRepository productRepository;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        consultationService = new ConsultationService(productRepository);
    }

    @Test
    public void getQuestionsForProduct() {
        Mockito.doReturn(true).when(productRepository).doesProductExist(Mockito.anyString());
        Mockito.doReturn(List.of()).when(productRepository).getQuestionsForProduct(Mockito.anyString());

        Assert.assertEquals(List.of(), consultationService.getQuestionsForProduct("genovian-pear"));

        Mockito.verify(productRepository).doesProductExist("genovian-pear");
        Mockito.verify(productRepository).getQuestionsForProduct("genovian-pear");
    }

    @Test
    public void getQuestionsForProductUnknownProduct() {
        Mockito.doReturn(false).when(productRepository).doesProductExist(Mockito.anyString());

        Assert.assertNull(consultationService.getQuestionsForProduct("genovian-pear"));

        Mockito.verify(productRepository).doesProductExist("genovian-pear");
    }

    @Test
    public void checkAnswersForUnknownProduct() {
        Mockito.doReturn(false).when(productRepository).doesProductExist(Mockito.anyString());

        ConsultationAnswersResponse response = consultationService.checkAnswersForProduct(
                "genovian-pear", List.of());


        Assert.assertNull(response);

        Mockito.verify(productRepository).doesProductExist("genovian-pear");
    }

    @Test
    public void checkAnswersForProductWithNoQuestions() {
        Mockito.doReturn(true).when(productRepository).doesProductExist(Mockito.anyString());
        Mockito.doReturn(List.of()).when(productRepository).getQuestionsForProduct(Mockito.anyString());

        ConsultationAnswersResponse response = consultationService.checkAnswersForProduct(
                "genovian-pear", List.of());


        Assert.assertFalse(response.isMedicationRejected());
        Assert.assertTrue(response.getIssues().isEmpty());
        Assert.assertTrue(response.getReasonsForRejection().isEmpty());

        Mockito.verify(productRepository).doesProductExist("genovian-pear");
        Mockito.verify(productRepository).getQuestionsForProduct("genovian-pear");
    }

    @Test
    public void checkAnswersForProductWithIssuesInTheAnswers() {
        Collection<ConsultationQuestion> questions = buildMockQuestions();
        Mockito.doReturn(true).when(productRepository).doesProductExist(Mockito.anyString());
        Mockito.doReturn(questions).when(productRepository).getQuestionsForProduct(Mockito.anyString());

        ConsultationAnswersResponse response = consultationService.checkAnswersForProduct(
                "genovian-pear",
                List.of(
                        ConsultationQuestionAnswer.builder()
                                .questionId("1")
                                .answers(List.of())
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("2")
                                .answers(List.of("Yes", "No"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("3")
                                .answers(List.of("not a number"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("4")
                                .answers(List.of("random answer"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("5")
                                .answers(List.of("Yes"))
                                .build()));

        Assert.assertTrue(response.isMedicationRejected());
        Assert.assertFalse(response.getIssues().isEmpty());
        Assert.assertTrue(response.getReasonsForRejection().isEmpty());

        List<String> expectedIssues = List.of(
                "Question 'question1' is mandatory and was not answered",
                "Question 'question2' requires a single answer",
                "Question 'question3' requires a numeric answer",
                "Invalid answers 'random answer' given for question 'question4'",
                "Sub-question 'question5.1' is mandatory after question 'question5' was answered with 'Yes' and was not answered");
        Assert.assertEquals(5, response.getIssues().size());
        Assert.assertEquals(expectedIssues, response.getIssues());

        Mockito.verify(productRepository).doesProductExist("genovian-pear");
        Mockito.verify(productRepository).getQuestionsForProduct("genovian-pear");
    }

    @Test
    public void checkAnswersForProductWithReasonsForRejection() {
        Collection<ConsultationQuestion> questions = buildMockQuestions();
        Mockito.doReturn(true).when(productRepository).doesProductExist(Mockito.anyString());
        Mockito.doReturn(questions).when(productRepository).getQuestionsForProduct(Mockito.anyString());

        ConsultationAnswersResponse response = consultationService.checkAnswersForProduct(
                "genovian-pear",
                List.of(
                        ConsultationQuestionAnswer.builder()
                                .questionId("1")
                                .answers(List.of("any text"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("2")
                                .answers(List.of("Yes"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("3")
                                .answers(List.of("1"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("4")
                                .answers(List.of("A"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("5")
                                .answers(List.of("Yes"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("5.1")
                                .answers(List.of("any text"))
                                .build()));

        Assert.assertTrue(response.isMedicationRejected());
        Assert.assertTrue(response.getIssues().isEmpty());
        Assert.assertFalse(response.getReasonsForRejection().isEmpty());

        List<String> expectedIssues = List.of(
                "rejection message 1",
                "rejection message 2");
        Assert.assertEquals(2, response.getReasonsForRejection().size());
        Assert.assertEquals(expectedIssues, response.getReasonsForRejection());

        Mockito.verify(productRepository).doesProductExist("genovian-pear");
        Mockito.verify(productRepository).getQuestionsForProduct("genovian-pear");
    }

    @Test
    public void checkAnswersForProduct() {
        Collection<ConsultationQuestion> questions = buildMockQuestions();
        Mockito.doReturn(true).when(productRepository).doesProductExist(Mockito.anyString());
        Mockito.doReturn(questions).when(productRepository).getQuestionsForProduct(Mockito.anyString());

        ConsultationAnswersResponse response = consultationService.checkAnswersForProduct(
                "genovian-pear",
                List.of(
                        ConsultationQuestionAnswer.builder()
                                .questionId("1")
                                .answers(List.of("any text"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("2")
                                .answers(List.of("Yes"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("3")
                                .answers(List.of("15"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("4")
                                .answers(List.of("B"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("5")
                                .answers(List.of("Yes"))
                                .build(),
                        ConsultationQuestionAnswer.builder()
                                .questionId("5.1")
                                .answers(List.of("any text"))
                                .build()));

        Assert.assertFalse(response.isMedicationRejected());
        Assert.assertTrue(response.getIssues().isEmpty());
        Assert.assertTrue(response.getReasonsForRejection().isEmpty());

        Mockito.verify(productRepository).doesProductExist("genovian-pear");
        Mockito.verify(productRepository).getQuestionsForProduct("genovian-pear");
    }

    private Collection<ConsultationQuestion> buildMockQuestions() {
        return List.of(
                ConsultationQuestion.builder()
                        .questionId("1")
                        .question("question1")
                        .questionType(QuestionType.FREE_TEXT)
                        .mandatory(true)
                        .build(),
                ConsultationQuestion.builder()
                        .questionId("2")
                        .question("question2")
                        .questionType(QuestionType.SELECT_SINGLE_VALUE)
                        .choices(List.of("Yes", "No"))
                        .build(),
                ConsultationQuestion.builder()
                        .questionId("3")
                        .question("question3")
                        .questionType(QuestionType.INT_NUMBER)
                        .mandatory(true)
                        .lowerLimit(5)
                        .upperLimit(50)
                        .rejectionMessage("rejection message 1")
                        .build(),
                ConsultationQuestion.builder()
                        .questionId("4")
                        .question("question4")
                        .questionType(QuestionType.SELECT_MULTIPLE_VALUES)
                        .choices(List.of("A", "B", "C"))
                        .mandatory(true)
                        .answersToReject(List.of("A"))
                        .rejectionMessage("rejection message 2")
                        .build(),
                ConsultationQuestion.builder()
                        .questionId("5")
                        .question("question5")
                        .questionType(QuestionType.SELECT_SINGLE_VALUE)
                        .choices(List.of("Yes", "No"))
                        .subQuestions(List.of(
                                ConsultationSubQuestion.builder()
                                        .questionId("5.1")
                                        .question("question5.1")
                                        .questionType(QuestionType.FREE_TEXT)
                                        .mandatoryForOptions(List.of("Yes"))
                                        .build()))
                        .mandatory(true)
                        .build());
    }
}
