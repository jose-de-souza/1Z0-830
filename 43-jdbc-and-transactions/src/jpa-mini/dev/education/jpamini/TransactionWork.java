package dev.education.jpamini;

@FunctionalInterface
public interface TransactionWork<R> {
    R execute(Session session);
}