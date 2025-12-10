package org.helios.controller;

import lombok.AllArgsConstructor;
import org.helios.model.ConsultationAnswersRequest;
import org.helios.model.ConsultationAnswersResponse;
import org.helios.model.ConsultationQuestion;
import org.helios.service.ConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@AllArgsConstructor(onConstructor_ = @Autowired)
public class ConsultationController {

    private final ConsultationService consultationService;

    @GetMapping("consultation-questions/{productId}")
    public ResponseEntity<Collection<ConsultationQuestion>> getQuestions(@PathVariable String productId) {
        Collection<ConsultationQuestion> questions = consultationService.getQuestionsForProduct(productId);
        if (questions != null) {
            return ResponseEntity.ok(questions);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("submit-consultation-answers")
    public ResponseEntity<ConsultationAnswersResponse> submitAnswers(@RequestBody ConsultationAnswersRequest request) {
        ConsultationAnswersResponse response =
                consultationService.checkAnswersForProduct(request.getProductId(), request.getAnswers());
        if (response != null) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }
}
