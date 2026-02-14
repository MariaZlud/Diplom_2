package order;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static constants.ApiUrl.BASE_URL;
import static constants.ApiUrl.ORDER;
import static io.restassured.RestAssured.given;

public class StepOrder {

    @Step("Creating an order with authorization")
    public static Response createOrderWithAccessToken(String accessToken, Order order) {
        return given()
                .contentType(ContentType.JSON)
                .baseUri(BASE_URL)
                .header("authorization", accessToken)
                .body(order)
                .when()
                .post(ORDER);
    }

    @Step("Creating an order without authorization")
    public static Response createOrderWithoutAccessToken(Order order) {
        return given()
                .contentType(ContentType.JSON)
                .baseUri(BASE_URL)
                .body(order)
                .when()
                .post(ORDER);
    }
}
