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

package it.cnr.iit.epas.tests.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import it.cnr.iit.epas.dao.AbsenceTypeDao;
import it.cnr.iit.epas.dao.ContractDao;
import it.cnr.iit.epas.dao.MealTicketDao;
import it.cnr.iit.epas.dao.PersonDao;
import it.cnr.iit.epas.manager.services.absences.AbsenceService;
import it.cnr.iit.epas.models.Contract;
import it.cnr.iit.epas.models.ContractMonthRecap;
import it.cnr.iit.epas.models.Person;
import it.cnr.iit.epas.models.PersonDay;
import it.cnr.iit.epas.models.absences.AbsenceType;
import it.cnr.iit.epas.models.absences.definitions.DefaultAbsenceType;
import it.cnr.iit.epas.models.enumerate.MealTicketBehaviour;
import it.cnr.iit.epas.tests.db.h2support.H2Examples;
import it.cnr.iit.epas.tests.db.h2support.base.H2AbsenceSupport;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifica le query QueryDSL che usano transform(groupBy(...)): con Hibernate 6+ richiedono
 * una versione di QueryDSL compatibile con la nuova API di ScrollableResults.
 */
@Transactional
@SpringBootTest
class QuerydslTransformTest {

  @Inject
  private H2Examples h2Examples;
  @Inject
  private H2AbsenceSupport h2AbsenceSupport;
  @Inject
  private AbsenceService absenceService;
  @Inject
  private AbsenceTypeDao absenceTypeDao;
  @Inject
  private MealTicketDao mealTicketDao;
  @Inject
  private ContractDao contractDao;
  @Inject
  private PersonDao personDao;
  @Inject
  private EntityManager entityManager;

  @Test
  void absenceTypeInPeriodGroupsAndCounts() {
    absenceService.enumInitializator();
    Person person = h2Examples.normalEmployee(LocalDate.of(2014, 3, 17), Optional.empty());

    h2AbsenceSupport.multipleAllDayInstances(person, DefaultAbsenceType.A_31,
        ImmutableSet.of(LocalDate.of(2016, 1, 4), LocalDate.of(2016, 1, 5)));
    h2AbsenceSupport.multipleAllDayInstances(person, DefaultAbsenceType.A_32,
        ImmutableSet.of(LocalDate.of(2016, 1, 7)));
    // Fuori dal periodo richiesto e di un'altra persona: non devono essere conteggiate.
    h2AbsenceSupport.multipleAllDayInstances(person, DefaultAbsenceType.A_31,
        ImmutableSet.of(LocalDate.of(2015, 12, 31), LocalDate.of(2016, 2, 1)));
    Person other = h2Examples.normalEmployee(LocalDate.of(2014, 3, 17), Optional.empty());
    h2AbsenceSupport.multipleAllDayInstances(other, DefaultAbsenceType.A_31,
        ImmutableSet.of(LocalDate.of(2016, 1, 4)));

    Map<AbsenceType, Long> result = absenceTypeDao.getAbsenceTypeInPeriod(
        person, LocalDate.of(2016, 1, 1), Optional.of(LocalDate.of(2016, 1, 31)));

    assertEquals(2, result.size());
    assertEquals(2L, countFor(result, DefaultAbsenceType.A_31));
    assertEquals(1L, countFor(result, DefaultAbsenceType.A_32));
  }

  @Test
  void mealTicketsAccruedGroupsPersonDaysByPerson() {
    Person person = h2Examples.normalEmployee(LocalDate.of(2014, 3, 17), Optional.empty());

    for (LocalDate date : ImmutableList.of(LocalDate.of(2016, 2, 1), LocalDate.of(2016, 2, 2))) {
      PersonDay personDay = h2AbsenceSupport.getPersonDay(person, date);
      personDay.setTicketAvailable(MealTicketBehaviour.allowMealTicket);
    }
    h2AbsenceSupport.getPersonDay(person, LocalDate.of(2016, 2, 3))
        .setTicketAvailable(MealTicketBehaviour.notAllowMealTicket);
    // Fuori dal periodo richiesto e di una persona non richiesta: non devono essere conteggiati.
    h2AbsenceSupport.getPersonDay(person, LocalDate.of(2016, 1, 31))
        .setTicketAvailable(MealTicketBehaviour.allowMealTicket);
    h2AbsenceSupport.getPersonDay(person, LocalDate.of(2016, 3, 1))
        .setTicketAvailable(MealTicketBehaviour.allowMealTicket);
    Person other = h2Examples.normalEmployee(LocalDate.of(2014, 3, 17), Optional.empty());
    h2AbsenceSupport.getPersonDay(other, LocalDate.of(2016, 2, 1))
        .setTicketAvailable(MealTicketBehaviour.allowMealTicket);

    Map<Person, Integer> result = mealTicketDao.getNumberOfMealTicketAccrued(
        ImmutableList.of(person), LocalDate.of(2016, 2, 1), LocalDate.of(2016, 2, 29));

    assertEquals(Map.of(person, 2), result);
  }

  /**
   * Con un fetchJoin QueryDSL 7 deduplica i risultati in un LinkedHashSet, invocando hashCode()
   * sulle entità caricate con le loro collezioni.
   */
  @Test
  void fetchJoinOnContractWithMonthRecap() {
    Person person = h2Examples.normalEmployee(LocalDate.of(2014, 3, 17), Optional.empty());
    Contract contract = person.getContracts().get(0);
    ContractMonthRecap recap = new ContractMonthRecap();
    recap.setContract(contract);
    recap.setYear(2015);
    recap.setMonth(1);
    entityManager.persist(recap);
    contract.getContractMonthRecaps().add(recap);
    entityManager.flush();
    entityManager.clear();

    Optional<Contract> byId = contractDao.byId(contract.getId());
    assertTrue(byId.isPresent());
    assertTrue(Hibernate.isInitialized(byId.get().getPerson()));
    entityManager.clear();

    Person fetched = personDao.fetchPersonForComputation(person.getId(),
        Optional.of(LocalDate.of(2015, 1, 1)), Optional.of(LocalDate.of(2015, 12, 31)));
    assertTrue(Hibernate.isInitialized(fetched.getContracts()));
    assertEquals(1, fetched.getContracts().size());
    // Verificato prima di leggerla: deve arrivare dal fetchJoin, non da un caricamento lazy.
    assertTrue(Hibernate.isInitialized(fetched.getContracts().get(0).getContractMonthRecaps()));
    // Il fetch join su bag e set duplica gli elementi della bag (comportamento già presente
    // con QueryDSL 5): qui si verifica solo che il riepilogo sia caricato.
    assertEquals(1, fetched.getContracts().get(0).getContractMonthRecaps().stream()
        .map(ContractMonthRecap::getId).distinct().count());
  }

  private static long countFor(Map<AbsenceType, Long> result, DefaultAbsenceType type) {
    return result.entrySet().stream()
        .filter(e -> e.getKey().getCode().equals(type.getCode()))
        .mapToLong(Map.Entry::getValue)
        .findFirst()
        .orElse(0L);
  }
}
