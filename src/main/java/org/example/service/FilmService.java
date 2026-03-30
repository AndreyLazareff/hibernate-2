package org.example.service;

import org.example.HibernateUtil;
import org.example.entity.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.HashSet;
import java.util.Set;

public class FilmService {

    public void createFilm() {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            // Get existing language
            Language language = session.get(Language.class, 1);
            if (language == null) {
                throw new RuntimeException("Language not found");
            }

            // Get existing actors
            Actor actor1 = session.get(Actor.class, 1);
            Actor actor2 = session.get(Actor.class, 2);

            if (actor1 == null || actor2 == null) {
                throw new RuntimeException("Actors not found");
            }

            Set<Actor> actors = new HashSet<>();
            actors.add(actor1);
            actors.add(actor2);

            // Get existing categories
            Category category = session.get(Category.class, 1);
            if (category == null) {
                throw new RuntimeException("Category not found");
            }

            Set<Category> categories = new HashSet<>();
            categories.add(category);

            // Create film
            Film film = new Film();
            film.setTitle("My New Film");
            film.setLanguage(language);
            film.setActors(actors);
            film.setCategories(categories);

            session.persist(film);

            // Make film available for rent (inventory)
            Store store = session.get(Store.class, 1);
            if (store == null) {
                throw new RuntimeException("Store not found");
            }

            Inventory inventory = new Inventory();
            inventory.setFilm(film);
            inventory.setStore(store);

            session.persist(inventory);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }
}
