package app.core.application.persistence;

import app.core.application.QueryFilter;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@Dependent
public class PersistenceRepository<T> implements IPersistence<T> {

    @Inject
    EntityManager entityManager;

    @Override
    @Transactional
    public void create(T entity) {
        entityManager.persist(entity);
    }

    @Override
    @Transactional
    public void update(T entity) {
        entityManager.merge(entity);
    }

    @Override
    @Transactional
    public void delete(T entity) {
        entityManager.merge(entity);
    }

    @Override
    @Transactional
    public void remove(T entity) {
        entityManager.remove(entityManager.contains(entity) ? entity : entityManager.merge(entity));
    }

    @Override
    @Transactional
    public void restore(T entity) {
        entityManager.merge(entity);
    }


    protected <T> List<T> listByQueryFilter(QueryFilter queryFilter, Class<T> dtoClass) {

        Query query = entityManager.createNativeQuery(queryFilter.getSql().toString(), dtoClass);
        queryFilter.getParams().forEach(query::setParameter);
        return (List<T>) query.getResultList();
    }

    protected Integer countByQueryFilter(QueryFilter queryFilter) {

        Query query = entityManager.createNativeQuery(queryFilter.getCountSql().toString());
        queryFilter.getParams().forEach(query::setParameter);
        return ((Number) query.getSingleResult()).intValue();
    }

    protected <T> T findFirstResult(QueryFilter queryFilter, Class<T> dtoClass) {

        Query query = entityManager.createNativeQuery(queryFilter.getSql().toString(), dtoClass);
        queryFilter.getParams().forEach(query::setParameter);
        query.setMaxResults(1);
        return (T) query.getSingleResult();
    }

    @Transactional
    protected Integer updateByQueryFilter(QueryFilter queryFilter) {

        Query query = entityManager.createNativeQuery(queryFilter.getSql().toString());
        queryFilter.getParams().forEach(query::setParameter);
        return query.executeUpdate();
    }

    public Optional<T> findLast(Class<T> entityClass, String orderByField) {
        String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e ORDER BY e." + orderByField + " DESC";

        TypedQuery<T> query = entityManager.createQuery(jpql, entityClass);
        query.setMaxResults(1);

        List<T> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

}
