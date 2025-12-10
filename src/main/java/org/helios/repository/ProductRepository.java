package org.helios.repository;

import org.helios.model.ConsultationQuestion;
import org.helios.utils.ProductQuestionLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

@Component
public class ProductRepository {

    private static final String GENOVIAN_PEAR_PRODUCT_ID = "genovian-pear";
    private static final String GENOVIAN_PEAR_QUESTIONS_FILE_NAME = "genovian-pear-questions.json";

    private static final Set<String> PRODUCT_IDS = Set.of(GENOVIAN_PEAR_PRODUCT_ID);

    private final Map<String, Collection<ConsultationQuestion>> questionsPerProduct;

    public ProductRepository(@Autowired ProductQuestionLoader productQuestionLoader) throws IOException {
        File genovianPearQuestionsFile = new File(
                ProductRepository.class.getClassLoader().getResource(GENOVIAN_PEAR_QUESTIONS_FILE_NAME).getFile());
        Collection<ConsultationQuestion> genovianPearQuestions = productQuestionLoader.loadQuestions(genovianPearQuestionsFile);

        questionsPerProduct = Map.of(GENOVIAN_PEAR_PRODUCT_ID, genovianPearQuestions);
    }

    public boolean doesProductExist(String productId) {
        return PRODUCT_IDS.contains(productId);
    }

    public Collection<ConsultationQuestion> getQuestionsForProduct(String productId) {
        return questionsPerProduct.get(productId);
    }
}
