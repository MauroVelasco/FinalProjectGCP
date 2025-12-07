package com.gcp.test;

import com.gcp.model.Note;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.GregorianCalendar;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
class ExampleResourceTest {

    /*@Test
    void testCreateNotes() {
        Note note = new Note("music","2025 music", GregorianCalendar.getInstance().getTime());

        // 2. Send POST request to your endpoint
        // Since we are using the Emulator, this writes to Docker, not Real GCP
        given()
                .contentType("application/json")
                .body(note)
                .when()
                .post("/notes")
                .then()
                .statusCode(201);
    }*/

}