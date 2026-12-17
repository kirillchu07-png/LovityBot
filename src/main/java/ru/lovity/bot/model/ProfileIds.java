package ru.lovity.bot.model;

import org.hibernate.Session;

import ru.lovity.bot.database.HibernateUtil;
import ru.lovity.bot.entity.Profile;

import java.util.List;

public class ProfileIds {

    private final String pathProfils;

    public ProfileIds(String pathProfils) {
        this.pathProfils = pathProfils;
    }

    public String[] getIds() {

        try (Session session =
                     HibernateUtil.getSessionFactory().openSession()) {

            List<String> ids = session.createQuery(
                    "select p.id from Profile p order by p.id",
                    String.class
            ).getResultList();

            return ids.toArray(new String[0]);
        }
    }
};