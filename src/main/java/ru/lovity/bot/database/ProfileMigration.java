package ru.lovity.bot.database;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import ru.lovity.bot.entity.Profile;

import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class ProfileMigration {

    private static final Gson GSON = new Gson();

    private static final Type PROFILE_TYPE =
            new TypeToken<Map<String, String>>() {}.getType();

    private ProfileMigration() {
    }

    public static void importIfDatabaseEmpty(String jsonPath) {

        Path path = Path.of(jsonPath);

        if (!Files.exists(path)) {
            return;
        }

        SessionFactory factory =
                HibernateUtil.getSessionFactory();

        try (Session session = factory.openSession()) {

            Long count = session.createQuery(
                    "select count(p) from Profile p",
                    Long.class
            ).getSingleResult();

            if (count > 0) {
                return;
            }

            Transaction transaction = session.beginTransaction();

            try (Reader reader = Files.newBufferedReader(
                    path, StandardCharsets.UTF_8)) {

                JsonArray profiles =
                        JsonParser.parseReader(reader).getAsJsonArray();

                for (int i = 0; i < profiles.size(); i++) {

                    Map<String, String> data =
                            GSON.fromJson(
                                    profiles.get(i),
                                    PROFILE_TYPE
                            );

                    if (data == null || data.get("id") == null) {
                        continue;
                    }

                    Profile profile =
                            new Profile(data.get("id"), data);

                    session.persist(profile);
                }

                transaction.commit();

            } catch (Exception exception) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw new RuntimeException(
                        "Ошибка переноса анкет из JSON",
                        exception
                );
            }
        }
    }
}