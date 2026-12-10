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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import it.cnr.iit.epas.config.OpenApiConfiguration;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * La versione nella documentazione OpenAPI è quella della build (pom.xml).
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiVersionTest {

  @Inject
  private MockMvc mockMvc;
  @Inject
  private BuildProperties buildProperties;

  @Test
  void apiDocsVersionComesFromBuildInfo() throws Exception {
    assertFalse(buildProperties.getVersion().isBlank());

    mockMvc.perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.info.version").value(buildProperties.getVersion()));
  }

  @Test
  void apiDocsVersionFallbackWithoutBuildInfo() {
    OpenAPI openApi = new OpenAPI().info(new Info());
    ObjectProvider<BuildProperties> noBuildInfo =
        new StaticListableBeanFactory().getBeanProvider(BuildProperties.class);
    new OpenApiConfiguration().versionFromBuildInfo(noBuildInfo).customise(openApi);

    assertEquals(OpenApiConfiguration.UNKNOWN_VERSION, openApi.getInfo().getVersion());
  }
}
