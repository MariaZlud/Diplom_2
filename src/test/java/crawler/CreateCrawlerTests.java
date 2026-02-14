package crawler;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.checkerframework.checker.units.qual.C;
import org.junit.After;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;

public class CreateCrawlerTests {
    Crawler crawler = StepCrawler.dataCrawler();
    String accessToken;

    @Test
    @DisplayName("Successful user creation")
    @Description("Return 200 OK and \"success\": true")
    public void createCrawler() {
        Response response = StepCrawler.createUser(crawler);
        accessToken = StepCrawler.getAccessToken(crawler);
        response.then().log().all().statusCode(SC_OK)
                .and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Re-creating a user")
    @Description("Return 403 Forbidden and \"message\": \"User already exists\"")
    public void createCrawlerAgain() {
        StepCrawler.createUser(crawler);
        accessToken = StepCrawler.getAccessToken(crawler);
        Response response = StepCrawler.createUser(crawler);
        response.then().log().all().statusCode(SC_FORBIDDEN)
                .and().body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Creating a user without email")
    @Description("Return 403 Forbidden and \"message\": \"Email, password and name are required fields\"")
    public void createCrawlerWithoutEmail() {
        Crawler crawlerWithoutEmail = new Crawler(null, crawler.getPassword(), crawler.getName());
        Response response = StepCrawler.createUser(crawlerWithoutEmail);
        response.then().log().all().statusCode(SC_FORBIDDEN)
                .and().body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Creating a user without password")
    @Description("Return 403 Forbidden and \"message\": \"Email, password and name are required fields\"")
    public void createCrawlerWithoutPassword() {
        Crawler crawlerWithoutPassword = new Crawler(crawler.getEmail(), null, crawler.getName());
        Response response = StepCrawler.createUser(crawlerWithoutPassword);
        response.then().log().all().statusCode(SC_FORBIDDEN)
                .and().body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Creating a user without name")
    @Description("Return 403 Forbidden and \"message\": \"Email, password and name are required fields\"")
    public void createCrawlerWithoutName() {
        Crawler crawlerWithoutName = new Crawler(crawler.getEmail(), crawler.getPassword(),null);
        Response response = StepCrawler.createUser(crawlerWithoutName);
        response.then().log().all().statusCode(SC_FORBIDDEN)
                .and().body("message", equalTo("Email, password and name are required fields"));
    }

    @After
    public void delete() {
        if (accessToken != null) {
            StepCrawler.deleteUser(accessToken);
        }
    }
}
