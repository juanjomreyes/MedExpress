package org.helios.repository;

import org.helios.utils.ProductQuestionLoader;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.List;

public class ProductRepositoryTest {

    private ProductRepository productRepository;

    @Mock
    private ProductQuestionLoader productQuestionLoader;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        Mockito.doReturn(List.of()).when(productQuestionLoader).loadQuestions(Mockito.any());

        productRepository = new ProductRepository(productQuestionLoader);
    }

    @Test
    public void doesProductExist() {
        Assert.assertTrue(productRepository.doesProductExist("genovian-pear"));
    }

    @Test
    public void doesProductExistWithUnknownProduct() {
        Assert.assertFalse(productRepository.doesProductExist("other-pear"));
    }

    @Test
    public void getQuestionsForProduct() {
        Assert.assertEquals(List.of(), productRepository.getQuestionsForProduct("genovian-pear"));
    }
}
