package ru.lovity.bot.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.hibernate.Session;

import ru.lovity.bot.database.HibernateUtil;
import ru.lovity.bot.database.ProfileMigration;
import ru.lovity.bot.entity.Profile;

public class ProfileFinder {

    private final String pathProfils;

    private final Gson gson = new Gson();

    public ProfileFinder(String pathProfils) {

        this.pathProfils = pathProfils;

        //ProfileMigration.importIfDatabaseEmpty(pathProfils);
    }

    public JsonObject getProfileById(String userId) {

        try (Session session =
                     HibernateUtil.getSessionFactory().openSession()) {

            Profile profile =
                    session.get(Profile.class, userId);

            if (profile == null) {
                return null;
            }

            String json = gson.toJson(profile.getProfile());

            return JsonParser.parseString(json)
                    .getAsJsonObject();
        }
    }

    public String profilForUser(String id) {

        JsonObject profil = getProfileById(id);

        if (profil == null) {
            return "Профиль не найден";
        }

        return profil.get("name").getAsString() + ", "
                + profil.get("age").getAsString() + ", "
                + profil.get("information").getAsString();
    }
    public String getPhotoKey(String userId) {

        try (Session session =
                     HibernateUtil.getSessionFactory().openSession()) {

            Profile profile =
                    session.get(Profile.class, userId);

            if (profile == null) {
                return null;
            }

            return profile.getPhotoKey();
        }
    }

}