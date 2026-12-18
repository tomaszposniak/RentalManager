package com.tomek.rentalmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
@SpringBootTest
public class ApartmentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn200WhenGettingApartments() throws Exception {
        mockMvc.perform(get("/api/apartments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].id").value(1));

        }

    @Test
    void shouldReturnApartmentById() throws Exception {
        mockMvc.perform(get("/api/apartments/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Mieszkanie 2"));
    }

    @Test
    void shouldReturn404WhenApartmentDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/apartments/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateApartment() throws Exception {
        String json = """
        {
          "id": 10,
          "name": "Mieszkanie testowe",
          "floor": "Parter",
          "rooms": []
        }
        """;
        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/apartments/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Mieszkanie testowe"));
    }

    @Test
    void shouldReturn409WhenApartmentAlreadyExists() throws Exception {
        String json = """
        {
          "id": 1,
          "name": "Duplikat mieszkania",
          "floor": "Parter",
          "rooms": []
          }
        """;
        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldUpdateApartment() throws Exception {
        String json = """
                {
                  "name": "Mieszkanie po remoncie",
                  "floor": "Piętro"
                  }
                """;
        mockMvc.perform(put("/api/apartments/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/apartments/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mieszkanie po remoncie"))
                .andExpect(jsonPath("$.floor").value("Piętro"))
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void shouldDeleteApartment() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/apartments/4"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateRoomBeds() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isOk());
        assertRoomBedsCount(2, 3, 5);
    }
    @Test
    void shouldReturn400WhenBedsCountIsZero() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path")
                        .value("/api/apartments/2/rooms/3/beds"))
                .andExpect(jsonPath("$.timestamp")
                        .value(matchesPattern(
                                "\\d{4}-\\d{2}-\\d{2}T.*Z"
                        )))
                .andExpect(jsonPath("$.message")
                        .value("Liczba łóżek musi wynosić co najmniej 1"))
        .andExpect(result -> {
            String response = result.getResponse().getContentAsString();
            String timestamp = com.jayway.jsonpath.JsonPath
                    .read(response, "$.timestamp");
            assertDoesNotThrow(() -> Instant.parse(timestamp));
        });
        assertRoomBedsCount(2, 3, 2);


    }

    @Test
    void shouldReturn400WhenBedsCountIsNegative() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("-3"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path")
                        .value("/api/apartments/2/rooms/3/beds"))
                .andExpect(jsonPath("$.message")
                        .value("Liczba łóżek musi wynosić co najmniej 1"));
        assertRoomBedsCount(2, 3, 2);
    }
    @Test
    void shouldReturn400WhenCreatingApartmentWithZeroBeds() throws Exception {
        String json = """
            {
              "id": 20,
              "name": "Mieszkanie testowe",
              "floor": "Parter",
              "rooms": [
                {
                  "id": 30,
                  "name": "Pokój testowy",
                  "bedsCount": 0
                }
              ]
            }
            """;

        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.timestamp")
                        .value(matchesPattern(
                                "\\d{4}-\\d{2}-\\d{2}T.*Z"
                        )))
                .andExpect(result -> {
                    String response = result.getResponse().getContentAsString();

                    String timestamp = com.jayway.jsonpath.JsonPath
                            .read(response, "$.timestamp");

                    assertDoesNotThrow(() -> Instant.parse(timestamp));
                })
                .andExpect(jsonPath("$.path").value("/api/apartments"))
                .andExpect(jsonPath("$.message")
                        .value("Liczba łóżek musi wynosić co najmniej 1"));
        mockMvc.perform(get("/api/apartments/20"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenCreatingApartmentWithNegativeBeds() throws Exception {
        String json = """
            {
              "id": 21,
              "name": "Mieszkanie testowe",
              "floor": "Parter",
              "rooms": [
                {
                  "id": 31,
                  "name": "Pokój testowy",
                  "bedsCount": -3
                }
              ]
            }
            """;

        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.timestamp")
                        .value(matchesPattern(
                                "\\d{4}-\\d{2}-\\d{2}T.*Z"
                        )))
                .andExpect(result -> {
                    String response = result.getResponse().getContentAsString();

                    String timestamp = com.jayway.jsonpath.JsonPath
                            .read(response, "$.timestamp");

                    assertDoesNotThrow(() -> Instant.parse(timestamp));
                })
                .andExpect(jsonPath("$.path").value("/api/apartments"))
                .andExpect(jsonPath("$.message")
                        .value("Liczba łóżek musi wynosić co najmniej 1"));
        mockMvc.perform(get("/api/apartments/21"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistingRoom() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/9999/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isNotFound());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn404WhenUpdatingRoomInNonExistingApartment() throws Exception {
        mockMvc.perform(put("/api/apartments/9999/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isNotFound());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountIsMinusOne() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Liczba łóżek musi wynosić co najmniej 1"));
    }
    @Test
    void shouldAllowOneBed() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk());
        assertRoomBedsCount(2, 3, 1);
    }

    @Test
    void shouldAllowLargeBedsCount() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("100"))
                .andExpect(status().isOk());
        	assertRoomBedsCount(2, 3, 100);
    }

    @Test
    void shouldAllowMaxIntegerBedsCount() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.valueOf(Integer.MAX_VALUE)))
                .andExpect(status().isOk());
        assertRoomBedsCount(2, 3, Integer.MAX_VALUE);
    }

    @Test
    void shouldReturn400WhenBedsCountExceedsIntegerMax() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("2147483648"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/apartments/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms[?(@.id == 3)].bedsCount")
                        .value(org.hamcrest.Matchers.hasItem(2)));
    }

    @Test
    void shouldReturn400WhenBedsCountIsIntegerMin() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.valueOf(Integer.MIN_VALUE)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("Liczba łóżek musi wynosić co najmniej 1"));
    }

    @Test
    void shouldReturn400WhenBedsCountBelowIntegerMin() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("-2147483649"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountBodyIsEmpty() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }
    @Test
    void shouldReturn400WhenBedsCountIsNull() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("null"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenBedsCountIsText() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"abc\""))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }
    @Test
    void shouldReturn400WhenBedsCountIsDecimal() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("2.5"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }
    @Test
    void shouldReturn400WhenBedsCountIsOnePointZero() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1.0"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountIsNumericString() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"5\""))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountIsBoolean() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("true"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountJsonIsMalformed() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountIsEmptyObject() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountIsEmptyArray() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountIsArray() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[5]"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenBedsCountIsObject() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bedsCount\":5}"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }
    @Test
    void shouldReturn415WhenContentTypeIsMissing() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .content("5"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn415WhenContentTypeIsTextPlain() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("5"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }
    @Test
    void shouldReturn415WhenContentTypeIsXml() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_XML)
                        .content("<bedsCount>5</bedsCount>"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn415WhenContentTypeIsOctetStream() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .content("5"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }


    @Test
    void shouldReturn415WhenContentTypeIsFormUrlEncoded() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .content("bedsCount=5"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }


    @Test
    void shouldReturn415WhenContentTypeIsMultipart() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .content("5"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }


    @Test
    void shouldReturn415WhenContentTypeIsHtml() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.TEXT_HTML)
                        .content("<p>5</p>"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn415WhenContentTypeIsUnknown() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType("application/unknown")
                        .content("5"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn415WhenContentTypeIsCsv() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType("text/csv")
                        .content("5"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn415WhenContentTypeIsJavascript() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType("application/javascript")
                        .content("5"))
                .andExpect(status().isUnsupportedMediaType());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn404WhenApartmentIdIsNegative() throws Exception {
        mockMvc.perform(put("/api/apartments/-1/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isNotFound());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn404WhenRoomIdIsNegative() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/-1/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isNotFound());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn404WhenApartmentIdIsZero() throws Exception {
        mockMvc.perform(put("/api/apartments/0/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isNotFound());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn404WhenRoomIdIsZero() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/0/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isNotFound());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenApartmentIdIsText() throws Exception {
        mockMvc.perform(put("/api/apartments/abc/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenRoomIdIsText() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/abc/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenApartmentIdIsDecimal() throws Exception {
        mockMvc.perform(put("/api/apartments/2.5/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenRoomIdIsDecimal() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3.5/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenApartmentIdExceedsIntegerMax() throws Exception {
        mockMvc.perform(put("/api/apartments/2147483648/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldReturn400WhenRoomIdExceedsIntegerMax() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/2147483648/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isBadRequest());
        assertRoomBedsCount(2, 3, 2);
    }

    private void assertRoomBedsCount(
            int apartmentId,
            int roomId,
            int expectedBedsCount) throws Exception {

        mockMvc.perform(get("/api/apartments/" + apartmentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms[?(@.id == " + roomId + ")].bedsCount")
                        .value(org.hamcrest.Matchers.hasItem(expectedBedsCount)));
    }

    @Test
    void shouldVerifyBedsCountInAnotherApartment() throws Exception {
        assertRoomBedsCount(3, 5, 3);
    }

    @Test
    void shouldUpdateBedsInApartmentThree() throws Exception {
        mockMvc.perform(put("/api/apartments/3/rooms/5/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("6"))
                .andExpect(status().isOk());
        assertRoomBedsCount(3, 5, 6);
    }

    @Test
    void shouldNotChangeOtherRoomWhenUpdatingBeds() throws Exception {
        mockMvc.perform(put("/api/apartments/3/rooms/5/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("6"))
                .andExpect(status().isOk());
        assertRoomBedsCount(3, 5, 6);
        assertRoomBedsCount(3, 4, 4);
    }

    @Test
    void shouldNotChangeOtherApartmentWhenUpdatingBeds() throws Exception {
        mockMvc.perform(put("/api/apartments/3/rooms/5/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("6"))
                .andExpect(status().isOk());
        assertRoomBedsCount(3, 5, 6);
        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldUpdateBedsInApartmentOne() throws Exception {
        mockMvc.perform(put("/api/apartments/1/rooms/1/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("7"))
                .andExpect(status().isOk());
        assertRoomBedsCount(1, 1, 7);
    }

    @Test
    void shouldUpdateBedsInApartmentFour() throws Exception {
        mockMvc.perform(put("/api/apartments/4/rooms/6/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("8"))
                .andExpect(status().isOk());
        assertRoomBedsCount(4, 6, 8);
    }

    @Test
    void shouldReturn404WhenRoomBelongsToAnotherApartment() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/5/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("9"))
                .andExpect(status().isNotFound());
        assertRoomBedsCount(2, 3, 2);
        assertRoomBedsCount(3, 5, 3);
    }

    @Test
    void shouldReturn404WhenRoomBelongsToDifferentApartment() throws Exception {
        mockMvc.perform(put("/api/apartments/3/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("9"))
                .andExpect(status().isNotFound());
        assertRoomBedsCount(2, 3, 2);
        assertRoomBedsCount(3, 5, 3);
    }

    @Test
    void shouldUpdateTwoRoomsInSameApartment() throws Exception {
        mockMvc.perform(put("/api/apartments/3/rooms/4/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("7"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/apartments/3/rooms/5/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("8"))
                .andExpect(status().isOk());
        assertRoomBedsCount(3, 4, 7);
        assertRoomBedsCount(3, 5, 8);
    }

    @Test
    void shouldUpdateSameRoomMultipleTimes() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 5);

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("7"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 7);

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("3"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 3);
    }

    @Test
    void shouldAllowUpdatingBedsWithSameValue() throws Exception {
        assertRoomBedsCount(2, 3, 2);

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("2"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 2);
    }
    @Test
    void shouldBeIdempotentWhenUpdatingRoomBeds() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 5);

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 5);
    }

    @Test
    void shouldAllowValidUpdateAfterInvalidRequest() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("0"))
                .andExpect(status().isBadRequest());

        assertRoomBedsCount(2, 3, 2);

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 5);
    }

    @Test
    void shouldKeepValidUpdateAfterInvalidRequest() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 5);

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("0"))
                .andExpect(status().isBadRequest());

        assertRoomBedsCount(2, 3, 5);
    }

    @Test
    void shouldKeepBedsCountAfterMultipleInvalidRequests() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("2.5"))
                .andExpect(status().isBadRequest());

        assertRoomBedsCount(2, 3, 2);
    }

    @Test
    void shouldAllowValidUpdateAfterMultipleInvalidRequests() throws Exception {
        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("2.5"))
                .andExpect(status().isBadRequest());

        assertRoomBedsCount(2, 3, 2);

        mockMvc.perform(put("/api/apartments/2/rooms/3/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("6"))
                .andExpect(status().isOk());

        assertRoomBedsCount(2, 3, 6);
    }
    @Test
    void shouldReturn404WhenUpdatingRoomAfterApartmentDeletion() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api/apartments/4/rooms/6/beds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("5"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/apartments/4"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenDeletingApartmentTwice() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/apartments/4"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenUpdatingDeletedApartment() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        String json = """
            {
              "name": "Mieszkanie po zmianie",
              "floor": "Piętro"
            }
            """;

        mockMvc.perform(put("/api/apartments/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/apartments/4"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAllowRecreatingApartmentAfterDeletion() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        String json = """
            {
              "id": 4,
              "name": "Nowe mieszkanie 4",
              "floor": "Parter",
              "rooms": []
            }
            """;

        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/apartments/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nowe mieszkanie 4"))
                .andExpect(jsonPath("$.floor").value("Parter"));
    }

    @Test
    void shouldDeleteRecreatedApartment() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        String json = """
            {
              "id": 4,
              "name": "Nowe mieszkanie 4",
              "floor": "Parter",
              "rooms": []
            }
            """;

        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/apartments/4"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDecreaseApartmentCountAfterDeletion() throws Exception {
        mockMvc.perform(get("/api/apartments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));

        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/apartments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void shouldRestoreApartmentCountAfterRecreation() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/apartments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        String json = """
            {
              "id": 4,
              "name": "Odtworzone mieszkanie",
              "floor": "Parter",
              "rooms": []
            }
            """;

        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/apartments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void shouldNotChangeOtherApartmentsAfterRecreation() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        String json = """
            {
              "id": 4,
              "name": "Odtworzone mieszkanie",
              "floor": "Parter",
              "rooms": []
            }
            """;

        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        assertRoomBedsCount(2, 3, 2);
        assertRoomBedsCount(3, 5, 3);

        mockMvc.perform(get("/api/apartments/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Odtworzone mieszkanie"));
    }

    @Test
    void shouldUpdateRecreatedApartment() throws Exception {
        mockMvc.perform(delete("/api/apartments/4"))
                .andExpect(status().isNoContent());

        String createJson = """
            {
              "id": 4,
              "name": "Odtworzone mieszkanie",
              "floor": "Parter",
              "rooms": []
            }
            """;

        mockMvc.perform(post("/api/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated());

        String updateJson = """
            {
              "name": "Mieszkanie po aktualizacji",
              "floor": "Piętro"
            }
            """;

        mockMvc.perform(put("/api/apartments/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/apartments/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mieszkanie po aktualizacji"))
                .andExpect(jsonPath("$.floor").value("Piętro"));
    }








    }
