package org.helios.controller;

import org.helios.model.ConsultationAnswersRequest;
import org.helios.model.ConsultationAnswersResponse;
import org.helios.model.ConsultationQuestion;
import org.helios.service.ConsultationService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collection;
import java.util.List;

public class ConsultationControllerTest {

    private ConsultationController consultationController;

    @Mock
    private ConsultationService consultationService;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        consultationController = new ConsultationController(consultationService);
    }

    @Test
    public void getQuestions() {
        Mockito.doReturn(List.of()).when(consultationService).getQuestionsForProduct(Mockito.anyString());

        ResponseEntity<Collection<ConsultationQuestion>> response =
                consultationController.getQuestions("genovian-pear");

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertEquals(List.of(), response.getBody());

        Mockito.verify(consultationService).getQuestionsForProduct("genovian-pear");
    }

    @Test
    public void getQuestionsForUnknownProduct() {
        Mockito.doReturn(null).when(consultationService).getQuestionsForProduct(Mockito.anyString());

        ResponseEntity<Collection<ConsultationQuestion>> response =
                consultationController.getQuestions("genovian-pear");

        Assert.assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        Mockito.verify(consultationService).getQuestionsForProduct("genovian-pear");
    }

    @Test
    public void submitAnswers() {
        ConsultationAnswersResponse serviceResponse = ConsultationAnswersResponse.builder()
                .medicationRejected(false)
                .issues(List.of())
                .reasonsForRejection(List.of())
                .build();
        Mockito.doReturn(serviceResponse).when(consultationService)
                .checkAnswersForProduct(Mockito.anyString(), Mockito.any());

        ConsultationAnswersRequest request = ConsultationAnswersRequest.builder()
                .productId("genovian-pear")
                .answers(List.of())
                .build();
        ResponseEntity<ConsultationAnswersResponse> response = consultationController.submitAnswers(request);

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assert.assertEquals(serviceResponse, response.getBody());

        Mockito.verify(consultationService).checkAnswersForProduct("genovian-pear", List.of());
    }

    @Test
    public void submitAnswersForUnknownProduct() {
        Mockito.doReturn(null).when(consultationService)
                .checkAnswersForProduct(Mockito.anyString(), Mockito.any());

        ConsultationAnswersRequest request = ConsultationAnswersRequest.builder()
                .productId("genovian-pear")
                .answers(List.of())
                .build();
        ResponseEntity<ConsultationAnswersResponse> response = consultationController.submitAnswers(request);

        Assert.assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        Mockito.verify(consultationService).checkAnswersForProduct("genovian-pear", List.of());
    }
}
