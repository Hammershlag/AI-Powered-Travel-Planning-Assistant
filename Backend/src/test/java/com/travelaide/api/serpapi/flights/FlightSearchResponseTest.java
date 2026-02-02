package com.travelaide.api.serpapi.flights;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlightSearchResponseTest {

  private ObjectMapper objectMapper;

  @BeforeEach
  void setUp() {
    objectMapper = new ObjectMapper();
  }

  @Test
  void testDeserialization_ValidResponse() throws Exception {
    String sampleJson =
        """
            {
              "search_metadata": {
                "id": "693746161cff19c75b9fe4dc",
                "status": "Success",
                "google_flights_url": "https://www.google.com/travel/flights?hl=en&gl=us&curr=USD&tfs=CBwQAhoeEgoyMDI1LTEyLTIwagcIARIDV0FXcgcIARIDSkZLQgEBSAFwAZgBAg&tfu=EgIIAQ"
              },
              "best_flights": [
                {
                  "flights": [
                    {
                      "departure_airport": {
                        "name": "Warsaw Frederic Chopin",
                        "id": "WAW",
                        "time": "2025-12-20 16:50"
                      },
                      "arrival_airport": {
                        "name": "John F. Kennedy International Airport",
                        "id": "JFK",
                        "time": "2025-12-20 20:35"
                      },
                      "duration": 585,
                      "airplane": "Boeing 777",
                      "airline": "LOT",
                      "airline_logo": "https://www.gstatic.com/flights/airline_logos/70px/LO.png",
                      "travel_class": "Economy",
                      "flight_number": "LO 26",
                      "legroom": "31 in",
                      "extensions": [
                        "Average legroom (31 in)",
                        "In-seat USB outlet"
                      ]
                    }
                  ],
                  "total_duration": 585,
                  "carbon_emissions": {
                    "this_flight": 435000,
                    "typical_for_this_route": 460000,
                    "difference_percent": -5
                  },
                  "price": 979,
                  "type": "One way",
                  "airline_logo": "https://www.gstatic.com/flights/airline_logos/70px/LO.png",
                  "booking_token": "WyJDalJJWm1sM1QwVm1VUVV0VGxWQlJUbEVObWRDUnkwdExTMHRMUzB0TFMxdmEzUm9OMEZCUVVGQlIyc3pVbWhaVFZWQlZDMUJFZ1JNVHpJMkdnc0lyL3dGRUFJYUExVlRSRGdjY0svOEJRPT0iLFtbIldBVyIsIjIwMjUtMTItMjAiLCJKRksiLG51bGwsIkxPIiwiMjYiXV1d"
                },
                {
                  "flights": [
                    {
                      "departure_airport": {
                        "name": "Warsaw Frederic Chopin",
                        "id": "WAW",
                        "time": "2025-12-20 09:50"
                      },
                      "arrival_airport": {
                        "name": "Zurich Airport",
                        "id": "ZRH",
                        "time": "2025-12-20 11:55"
                      },
                      "duration": 125,
                      "airplane": "Airbus A220-300 Passenger",
                      "airline": "SWISS",
                      "airline_logo": "https://www.gstatic.com/flights/airline_logos/70px/LX.png",
                      "travel_class": "Economy",
                      "flight_number": "LX 1343"
                    },
                    {
                      "departure_airport": {
                        "name": "Zurich Airport",
                        "id": "ZRH",
                        "time": "2025-12-20 13:15"
                      },
                      "arrival_airport": {
                        "name": "John F. Kennedy International Airport",
                        "id": "JFK",
                        "time": "2025-12-20 16:40"
                      },
                      "duration": 565,
                      "airplane": "Airbus A330",
                      "airline": "SWISS",
                      "travel_class": "Economy",
                      "flight_number": "LX 14",
                      "often_delayed_by_over_30_min": false
                    }
                  ],
                  "layovers": [
                    {
                      "duration": 80,
                      "name": "Zurich Airport",
                      "id": "ZRH"
                    }
                  ],
                  "total_duration": 770,
                  "carbon_emissions": {
                    "this_flight": 416000,
                    "typical_for_this_route": 460000,
                    "difference_percent": -10
                  },
                  "price": 1018,
                  "type": "One way",
                  "booking_token": "test-token-2"
                }
              ]
            }
            """;

    FlightSearchResponse response = objectMapper.readValue(sampleJson, FlightSearchResponse.class);

    // Verify metadata
    assertNotNull(response);
    assertEquals("Success", response.getSearchMetadata().getStatus());
    assertTrue(
        response.getSearchMetadata().getGoogleFlightsUrl().contains("google.com/travel/flights"));

    // Verify best flights
    assertNotNull(response.getBestFlights());
    assertEquals(2, response.getBestFlights().size());

    // Verify first flight
    FlightSearchResponse.BestFlight firstFlight = response.getBestFlights().getFirst();
    assertEquals(979, firstFlight.getPrice());
    assertEquals("One way", firstFlight.getType());
    assertEquals(585, firstFlight.getTotalDuration());
    assertNotNull(firstFlight.getDepartureToken());
    assertEquals(1, firstFlight.getFlights().size());
    assertNull(firstFlight.getLayovers());

    // Verify flight segment details
    FlightSearchResponse.Flight segment = firstFlight.getFlights().getFirst();
    assertEquals("WAW", segment.getDepartureAirport().getId());
    assertEquals("JFK", segment.getArrivalAirport().getId());
    assertEquals("LOT", segment.getAirline());
    assertEquals("LO 26", segment.getFlightNumber());
    assertEquals("Boeing 777", segment.getAirplane());
    assertEquals("31 in", segment.getLegroom());
    assertNotNull(segment.getExtensions());
    assertEquals(2, segment.getExtensions().size());

    // Verify carbon emissions
    assertNotNull(firstFlight.getCarbonEmissions());
    assertEquals(435000, firstFlight.getCarbonEmissions().getThisFlight());
    assertEquals(460000, firstFlight.getCarbonEmissions().getTypicalForThisRoute());
    assertEquals(-5, firstFlight.getCarbonEmissions().getDifferencePercent());

    // Verify second flight with layover
    FlightSearchResponse.BestFlight secondFlight = response.getBestFlights().get(1);
    assertEquals(2, secondFlight.getFlights().size());
    assertNotNull(secondFlight.getLayovers());
    assertEquals(1, secondFlight.getLayovers().size());

    FlightSearchResponse.Layover layover = secondFlight.getLayovers().getFirst();
    assertEquals(80, layover.getDuration());
    assertEquals("Zurich Airport", layover.getName());
    assertEquals("ZRH", layover.getId());
    assertNull(layover.getOvernight());

    // Verify second flight segments
    FlightSearchResponse.Flight firstSegment = secondFlight.getFlights().getFirst();
    assertEquals("SWISS", firstSegment.getAirline());
    assertEquals("LX 1343", firstSegment.getFlightNumber());

    FlightSearchResponse.Flight secondSegment = secondFlight.getFlights().get(1);
    assertEquals("SWISS", secondSegment.getAirline());
    assertEquals("LX 14", secondSegment.getFlightNumber());
  }

  @Test
  void testDeserialization_EmptyFlights() throws Exception {
    String sampleJson =
        """
            {
              "search_metadata": {
                "status": "Success"
              },
              "best_flights": []
            }
            """;

    FlightSearchResponse response = objectMapper.readValue(sampleJson, FlightSearchResponse.class);

    assertNotNull(response);
    assertEquals("Success", response.getSearchMetadata().getStatus());
    assertNotNull(response.getBestFlights());
    assertTrue(response.getBestFlights().isEmpty());
  }

  @Test
  void testDeserialization_MissingOptionalFields() throws Exception {
    String sampleJson =
        """
            {
              "search_metadata": {
                "status": "Success"
              },
              "best_flights": [
                {
                  "flights": [
                    {
                      "departure_airport": {
                        "name": "Test Airport",
                        "id": "TST",
                        "time": "2025-12-20 10:00"
                      },
                      "arrival_airport": {
                        "name": "Dest Airport",
                        "id": "DST",
                        "time": "2025-12-20 12:00"
                      },
                      "airline": "Test Air",
                      "travel_class": "Economy",
                      "flight_number": "TS 123"
                    }
                  ],
                  "total_duration": 120,
                  "price": 500,
                  "type": "One way",
                  "carbon_emissions": {
                    "this_flight": 100000,
                    "typical_for_this_route": 110000,
                    "difference_percent": -9
                  }
                }
              ]
            }
            """;

    FlightSearchResponse response = objectMapper.readValue(sampleJson, FlightSearchResponse.class);

    assertNotNull(response);
    assertEquals(1, response.getBestFlights().size());

    FlightSearchResponse.BestFlight flight = response.getBestFlights().getFirst();
    assertNull(flight.getDepartureToken());
    assertNull(flight.getLayovers());
    assertNull(flight.getAirlineLogo());

    FlightSearchResponse.Flight segment = flight.getFlights().getFirst();
    assertNull(segment.getDuration());
    assertNull(segment.getAirplane());
    assertNull(segment.getLegroom());
    assertNull(segment.getTicketAlsoSoldBy());
  }

  @Test
  void testDeserialization_OvernightLayover() throws Exception {
    String sampleJson =
        """
            {
              "search_metadata": {
                "status": "Success"
              },
              "best_flights": [
                {
                  "flights": [
                    {
                      "departure_airport": {
                        "name": "Airport A",
                        "id": "AAA",
                        "time": "2025-12-20 13:00"
                      },
                      "arrival_airport": {
                        "name": "Airport B",
                        "id": "BBB",
                        "time": "2025-12-20 16:25"
                      },
                      "airline": "Test Air",
                      "travel_class": "Economy",
                      "flight_number": "TA 100"
                    },
                    {
                      "departure_airport": {
                        "name": "Airport B",
                        "id": "BBB",
                        "time": "2025-12-21 16:40"
                      },
                      "arrival_airport": {
                        "name": "Airport C",
                        "id": "CCC",
                        "time": "2025-12-21 20:05"
                      },
                      "airline": "Test Air",
                      "travel_class": "Economy",
                      "flight_number": "TA 200"
                    }
                  ],
                  "layovers": [
                    {
                      "duration": 1455,
                      "name": "Airport B",
                      "id": "BBB",
                      "overnight": true
                    }
                  ],
                  "total_duration": 2225,
                  "price": 860,
                  "type": "One way",
                  "carbon_emissions": {
                    "this_flight": 646000,
                    "typical_for_this_route": 460000,
                    "difference_percent": 40
                  }
                }
              ]
            }
            """;

    FlightSearchResponse response = objectMapper.readValue(sampleJson, FlightSearchResponse.class);

    assertNotNull(response);
    FlightSearchResponse.BestFlight flight = response.getBestFlights().getFirst();

    assertNotNull(flight.getLayovers());
    assertEquals(1, flight.getLayovers().size());

    FlightSearchResponse.Layover layover = flight.getLayovers().getFirst();
    assertEquals(1455, layover.getDuration());
    assertEquals("BBB", layover.getId());
    assertNotNull(layover.getOvernight());
    assertTrue(layover.getOvernight());
  }

  @Test
  void testDeserialization_MissingMetadata() throws Exception {
    String sampleJson =
        """
            {
              "best_flights": []
            }
            """;

    FlightSearchResponse response = objectMapper.readValue(sampleJson, FlightSearchResponse.class);

    assertNotNull(response);
    assertNull(response.getSearchMetadata());
    assertNotNull(response.getBestFlights());
    assertTrue(response.getBestFlights().isEmpty());
  }
}
