package ru.lovity.bot.model;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ru.lovity.bot.database.HibernateUtil;
import ru.lovity.bot.entity.Profile;

import java.util.LinkedHashMap;
import java.util.Map;

public class JsonWriter {

    public void save(Map<String, String> answers, String path) {

        String id = answers.get("id");

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "У анкеты отсутствует id"
            );
        }

        Map<String, String> profileData =
                new LinkedHashMap<>(answers);

        Profile profile = new Profile(id, profileData);

        try (Session session =
                     HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                session.merge(profile);
                transaction.commit();

            } catch (RuntimeException exception) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw exception;
            }
        }
    }
}