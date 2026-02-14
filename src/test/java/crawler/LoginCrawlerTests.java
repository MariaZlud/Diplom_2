package crawler;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import jdk.jfr.Description;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;

public class LoginCrawlerTests {
    Crawler crawler;
    String accessToken;

    @Before
    public void setUp() {
        crawler = StepCrawler.dataCrawler();
        StepCrawler.createUser(crawler);
        accessToken = StepCrawler.getAccessToken(crawler);
    }

    @Test
    @DisplayName("User authorization")
    @Description("Return 200 OK and \"success\": true")
    public void userLogin() {
        Response response = StepCrawler.userLogin(crawler);
        response.then().log().all().statusCode(SC_OK)
                .and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("A user logging in with an incorrect email")
    @Description("Return 401 Unauthorized and \"message\": \"email or password are incorrect\"")
    public void userLoginIncorrectEmail() {
        crawler.setEmail("user@invalid.ru");
        Response response = StepCrawler.userLogin(crawler);
        response.then().log().all().statusCode(SC_UNAUTHORIZED)
                .and().body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("A user loggin in with an incorrect password")
    @Description("Return 401 Unauthorized and \"message\": \"email or password are incorrect\"")
    public void userLoginIncorrectPassword() {
        crawler.setPassword("password1");
        Response response = StepCrawler.userLogin(crawler);
        response.then().log().all().statusCode(SC_UNAUTHORIZED)
                .and().body("message", equalTo("email or password are incorrect"));
    }

    @After
    public void delete() {
        if (accessToken != null) {
            StepCrawler.deleteUser(accessToken);
        }
    }
}
