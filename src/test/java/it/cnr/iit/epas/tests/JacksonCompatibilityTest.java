/*
 * Copyright (C) 2026  Consiglio Nazionale delle Ricerche
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU Affero General Public License as
 *     published by the Free Software Foundation, either version 3 of the
 *     License, or (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU Affero General Public License for more details.
 *
 *     You should have received a copy of the GNU Affero General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package it.cnr.iit.epas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.json.JsonMapper;

/**
 * Con Spring Boot 4 il JSON delle API usa Jackson 3, configurato con le impostazioni predefinite
 * di Jackson 2 (spring.jackson.use-jackson2-defaults) per non cambiare il formato per i client.
 */
@SpringBootTest
class JacksonCompatibilityTest {

  enum Kind {
    FIRST;

    @Override
    public String toString() {
      return "first-label";
    }
  }

  static class Payload {
    public int number = 1;
    public String zeta = "z";
    public String alpha = "a";
  }

  static class Primitive {
    public int value;
  }

  @Inject
  private JsonMapper jsonMapper;

  @Test
  void enumsAreWrittenWithName() {
    assertEquals("\"FIRST\"", jsonMapper.writeValueAsString(Kind.FIRST));
  }

  @Test
  void propertiesKeepDeclarationOrder() {
    assertEquals("{\"number\":1,\"zeta\":\"z\",\"alpha\":\"a\"}",
        jsonMapper.writeValueAsString(new Payload()));
  }

  @Test
  void nullIsAcceptedForPrimitives() {
    assertEquals(0, jsonMapper.readValue("{\"value\":null}", Primitive.class).value);
  }
}
