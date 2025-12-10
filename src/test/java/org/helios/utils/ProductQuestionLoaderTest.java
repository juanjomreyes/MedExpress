package org.helios.utils;

import org.helios.model.ConsultationQuestion;
import org.junit.Assert;
import org.junit.Test;

import javax.validation.ValidationException;
import java.io.File;
import java.io.IOException;
import java.util.Collection;

public class ProductQuestionLoaderTest {

    private final ProductQuestionLoader productQuestionLoader = new ProductQuestionLoader();

    @Test
    public void loadEmptyFile() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("empty.json").getFile());
        Collection<ConsultationQuestion> questions = productQuestionLoader.loadQuestions(emptyFile);
        Assert.assertTrue(questions.isEmpty());
    }

    @Test(expected = ValidationException.class)
    public void loadNoQuestionId() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("no-question-id.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadNoQuestion() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("no-question.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadNoQuestionType() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("no-question-type.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadFreeTextQuestionWithChoices() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("free-text-question-with-choices.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadFreeTextQuestionWithLowerLimit() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("free-text-question-with-lower-limit.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadFreeTextQuestionWithUpperLimit() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("free-text-question-with-upper-limit.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadQuestionWithRejectAnswerButNoMessage() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("question-with-reject-answers-but-no-message.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadQuestionWithLowerLimitButNoMessage() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("question-with-lower-limit-but-no-message.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadQuestionWithUpperLimitButNoMessage() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("question-with-upper-limit-but-no-message.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadQuestionsWithDuplicatedId() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("duplicate-question-id.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test(expected = ValidationException.class)
    public void loadQuestionsWithDuplicatedIdInSubQuestion() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("duplicate-question-id-in-sub-question.json").getFile());
        productQuestionLoader.loadQuestions(emptyFile);
    }

    @Test
    public void loadAllGenovianPearQuestions() throws IOException {
        File emptyFile = new File(ProductQuestionLoaderTest.class.getClassLoader().getResource("genovian-pear-questions.json").getFile());
        Collection<ConsultationQuestion> questions = productQuestionLoader.loadQuestions(emptyFile);
        Assert.assertEquals(9, questions.size());
    }
}
