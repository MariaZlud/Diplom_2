package order;

import crawler.Crawler;
import crawler.StepCrawler;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;

public class CreateOrderTests {
    Order order;
    String accessToken;

    @Before
    public void setUp() {
        order = new Order(List.of("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f"));
    }

    @Test
    @DisplayName("Creating an order with a accessToken and ingredients")
    @Description("Return 200 OK and \"success\": true")
    public void createOrderAccessTokenAndIngredients() {
        Crawler crawler = StepCrawler.dataCrawler();
        StepCrawler.createUser(crawler);
        accessToken = StepCrawler.getAccessToken(crawler);
        Response response = StepOrder.createOrderWithAccessToken(accessToken, order);
        response.then().log().all().statusCode(SC_OK)
                .and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Creating an order without a accessToken and with a ingredients")
    @Description("Return 200 OK and \"success\": true")
    public void createOrderWithoutAccessToken() {
        Response response = StepOrder.createOrderWithoutAccessToken(order);
        response.then().log().all().statusCode(SC_OK)
                .and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Creating an order without a ingredients")
    @Description("Return 400 Bad Request and \"message\": \"Ingredient ids must be provided\"")
    public void createOrderWithoutIngredients() {
        order.setIngredients(null);
        Response response = StepOrder.createOrderWithoutAccessToken(order);
        response.then().log().all().statusCode(SC_BAD_REQUEST)
                .and().body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Creating an order with an incorrect hash of ingredients")
    @Description("Return 500 Internal Server Error")
    public void createOrderWithIncorrectHashIngredients() {
        order.setIngredients(List.of("654", "523"));
        Response response = StepOrder.createOrderWithoutAccessToken(order);
        response.then().log().all().statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @After
    public void delete() {
        if (accessToken != null) {
            StepCrawler.deleteUser(accessToken);
        }
    }
}
