package crawler;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;

import static constants.ApiUrl.*;
import static constants.ApiUrl.LOGIN;
import static io.restassured.RestAssured.given;

public class StepCrawler extends DataTestCrawler{
    public static Crawler dataCrawler() {
        return new Crawler(RANDOM_EMAIL, PASSWORD, RANDOM_NAME);
    }

    @Step("Creating a user")
    public static Response createUser(Crawler crawler) {
        return given()
                .contentType(ContentType.JSON)
                .baseUri(BASE_URL)
                .body(crawler)
                .when()
                .post(CRAWLER);
    }

    @Step("Deleting a user")
    public static ValidatableResponse deleteUser(String accessToken) {
        return given()
                .contentType(ContentType.JSON)
                .baseUri(BASE_URL)
                .when()
                .header("Authorization", accessToken)
                .delete(DELETE_CRAWLER)
                .then();
    }

    @Step("User authorization")
    public static Response userLogin(Crawler crawler) {
        return given()
                .contentType(ContentType.JSON)
                .baseUri(BASE_URL)
                .body(crawler)
                .when()
                .post(LOGIN);
    }

    @Step("Getting accessToken")
    public static String getAccessToken(Crawler crawler) {
        String accessToken;
        try {
            accessToken = userLogin(crawler)
                    .then()
                    .extract()
                    .path("accessToken").toString();
        }  catch (Exception E) {
            accessToken = null;
        }
        return accessToken;
    }
}
