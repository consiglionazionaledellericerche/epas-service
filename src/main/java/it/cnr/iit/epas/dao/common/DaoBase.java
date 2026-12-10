/*
 * Copyright (C) 2025  Consiglio Nazionale delle Ricerche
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

package it.cnr.iit.epas.dao.common;

import com.querydsl.jpa.JPQLQueryFactory;
import com.querydsl.jpa.impl.JPAQueryFactory;
import it.cnr.iit.epas.models.base.BaseEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;


/**
 * Base dao which provides the JPQLQueryFactory and the EntityManager.
 *
 * @author Marco Andreini
 */
public abstract class DaoBase<T extends BaseEntity> {

  protected final JPQLQueryFactory queryFactory;

  @PersistenceContext
  protected EntityManager em;

  public DaoBase() {
    // em è iniettato dopo il costruttore: la query factory lo legge alla prima query.
    this.queryFactory = new JPAQueryFactory(() -> em);
  }

  @Transactional
  public void persist(T object) {
    em.persist(object);
  }

  @Transactional
  public T merge(T object) {
    return em.<T>merge(object);
  }

  /**
   * Se l'oggetto è già persistent effettua la merge, altrimenti la persist.
   */
  @Transactional
  public T save(T object) {
    if (isPersistent(object)) {
      return em.<T>merge(object);
    }
    persist(object);
    return object;
  }

  @Transactional
  public void delete(T object) {
    em.remove(object);
  }

  @Transactional
  public void refresh(T object) {
    em.refresh(object);
  }

  @Transactional
  public boolean isPersistent(T object) {
    return em.contains(object);
  }

  protected JPQLQueryFactory getQueryFactory() {
    return queryFactory;
  }

  public EntityManager getEntityManager() {
    return em;
  }
}