package dev.hieplp.telegram.bot.common.utils;

import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public class SpecUtils {
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public static <T> Specification<T> equal(String field, Object value) {
        return (root, query, cb) -> cb.equal(root.get(field), value);
    }

    public static <T> Specification<T> notEqual(String field, Object value) {
        return (root, query, cb) -> cb.notEqual(root.get(field), value);
    }

    public static <T> Specification<T> like(String field, Object value) {
        return (root, query, cb) -> cb.like(cb.upper(root.get(field)), "%" + value + "%");
    }

    public static <T> Specification<T> in(String field, List<?> value) {
        return (root, query, cb) -> root.get(field).in(value);
    }

    public static <T> Specification<T> in(String field, Set<?> value) {
        return (root, query, cb) -> root.get(field).in(value);
    }

    public static <T> Specification<T> notIn(String field, List<?> value) {
        return (root, query, cb) -> cb.not(root.get(field).in(value));
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public static <T> Specification<T> joinEqual(String table, String field, Object value) {
        return (root, query, cb) -> cb.equal(root.join(table).get(field), value);
    }

    public static <T> Specification<T> joinNotEqual(String table, String field, Object value) {
        return (root, query, cb) -> cb.notEqual(root.join(table).get(field), value);
    }

    public static <T> Specification<T> joinLike(String table, String field, Object value) {
        return (root, query, cb) -> cb.like(root.join(table).get(field), "%" + value + "%");
    }

    public static <T> Specification<T> joinIn(String table, String field, Collection<?> value) {
        return (root, query, cb) -> root.join(table).get(field).in(value);
    }

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

    public static <T> Specification<T> where(List<Specification<T>> list) {
        if (list.isEmpty()) {
            return null;
        }

        Specification<T> where = Specification.where(list.removeFirst());
        for (Specification<T> spec : list) {
            where = where.and(spec);
        }
        return where;
    }
}
