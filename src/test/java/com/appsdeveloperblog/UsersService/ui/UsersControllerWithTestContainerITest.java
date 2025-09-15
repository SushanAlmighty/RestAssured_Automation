package com.appsdeveloperblog.UsersService.ui;

import com.appsdeveloperblog.UsersService.ui.model.User;
import com.appsdeveloperblog.UsersService.ui.model.UserRest;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.http.Header;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import net.bytebuddy.asm.Advice;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.naming.spi.ResolveResult;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.head;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Testcontainers
@ActiveProfiles("test")
public class UsersControllerWithTestContainerITest {


    @Container
    @ServiceConnection
    private static MySQLContainer<?> mysqlContainer = new MySQLContainer<>("mysql:9.2.0");

    @LocalServerPort
    private int port;

    private final String TEST_EMAIL = "test@test.com";
    private final String TEST_PASSWORD = "123456789";
    private String userId;
    private String token;

    private final RequestLoggingFilter requestLoggingFilter =
//            new RequestLoggingFilter(LogDetail.HEADERS);
//            RequestLoggingFilter.with(LogDetail.HEADERS, LogDetail.BODY);
            new RequestLoggingFilter();

    private final ResponseLoggingFilter responseLoggingFilter = new ResponseLoggingFilter();

    @BeforeAll
    void setup(){
        RestAssured.baseURI = "http://localhost";
        RestAssured.port=port;
        RestAssured.filters(requestLoggingFilter, responseLoggingFilter);
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
//                .addFilter(new RequestLoggingFilter())
//                .addFilter(new ResponseLoggingFilter())
                .build();
        RestAssured.responseSpecification = new ResponseSpecBuilder()
//                .expectStatusCode(anyOf(is(200), is(201), is(204)))
                .expectResponseTime(lessThan(2000L))
//                .expectBody("id", notNullValue())
                .build();
    }

    @Test
    @Order(1)
    void testContainerIsRunning() {
        assertTrue(mysqlContainer.isRunning());
    }

    @Test
    @Order(2)
    void testCreateUser_whenValidDetailsProvided_returnsCreatedUser(){
        // Arrange

//        Headers headers = new Headers(
//                new Header("Content-Type", "application/json"),
//                new Header("Accept", "application/json")
//        );

        User newUser = new User("Sushan", "Kuchroo", TEST_EMAIL, TEST_PASSWORD);
        // OR
//        Map<String, Object> newUser = new HashMap<>();
//        newUser.put("firstName", "Sushan");
//        newUser.put("lastName", "Kuchroo");
//        newUser.put("email", "sushankuchroo@gmail.com");
//        newUser.put("Password", "12345678");

        // Act
//        given()
//                .header("Content-Type", "application/json")
//                .header("Accept", "application/json")
        // OR
//
//        given()
//                .contentType(ContentType.JSON)
//                .accept(ContentType.JSON)
        // OR

//        UserRest createdUser =
        // OR
//        Response response =
                given()
//                        .log()
//                        .headers() // OR
//                        .uri() // OR
//                        .parameters() // OR
//                        .body() // OR
//                        .all()
//                        .headers(headers)
                        .body(newUser)
                .when()
                        .post("/users")
                .then()
//                        .as(UserRest.class); // OR
//                        .extract()
//                        .response(); // OR
//                        .log()
//                        .all()
                        .statusCode(201)
                        .body("id", notNullValue())
                        .body("firstName", equalTo(newUser.getFirstName()))
                        .body("lastName", equalTo(newUser.getLastName()))
                        .body("email", equalTo(newUser.getEmail()));

//        UserRest createdUser = response.as(UserRest.class);

        // Assert

//        assertEquals(newUser.getFirstName(), createdUser.getFirstName());
//        assertEquals(newUser.getLastName(), createdUser.getLastName());
//        assertEquals(newUser.getEmail(), createdUser.getEmail());
//        assertNotNull(createdUser.getId());

        // OR

//        assertEquals(201, response.statusCode());
//        assertEquals(newUser.getFirstName(), response.jsonPath().getString("firstName"));
//        assertEquals(newUser.getLastName(), response.jsonPath().getString("lastName"));
//        assertEquals(newUser.getEmail(), response.jsonPath().getString("email"));
//        assertNotNull(response.jsonPath().getString("id"));

    }

    @Test
    @Order(3)
    void testLogin_whenValidCredentialsProvided_returnTokenAndUserIdHeaders(){

        // Arrange
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", TEST_EMAIL);
        credentials.put("password", TEST_PASSWORD);
        // Act
        Response response =
                given()
                        .body(credentials)
                .when()
                        .post("/login");

        userId = response.header("userId");
        token = response.header("token");
        // Assert

        assertEquals(HttpStatus.OK.value(), response.statusCode());
        assertNotNull(userId);
        assertNotNull(token);
    }

    @Test
    @Order(4)
    void testGetUser_withValidAuthenticationToken_returnsUserDetails(){

        given() // Arrange
                .pathParam("userId", this.userId)
                .header("Authorization", "Bearer " + this.token) // OR
//                .auth().oauth2(this.token)
        .when() // Act
                .get("/users/{userId}")
        .then() // Assert
                .statusCode(HttpStatus.OK.value())
                .body("id", equalTo(this.userId))
                .body("email", equalTo(TEST_EMAIL))
                .body("firstName", notNullValue())
                .body("lastName", notNullValue());
    }

    @Test
    @Order(5)
    void testGetUser_withMissingAuthHeader_returnsForbiddenStatusCode(){

        given() // Arrange
                .pathParam("userId", this.userId)
        .when() // Act
                .get("/users/{userId}")
        .then() // Assert
                .statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    @Order(6)
    void testGetUsers_withValidTokenAndQueryParameters_returnsPaginatedUsersList(){
        given()
                .header("Authorization", "Bearer " + this.token)
                .queryParam("page", 1)
                .queryParam("limit", 10)
        .when()
                .get("/users")
        .then()
                .statusCode(HttpStatus.OK.value())
                .body("size()", equalTo(1));
    }



}
