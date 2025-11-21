package org.example.musicapp.service;

import jakarta.transaction.Transactional;
import org.example.musicapp.model.Song;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HibernateSongService implements ISongService {

    private final SessionFactory sessionFactory;

    public HibernateSongService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session current() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    @Transactional
    public List<Song> findAll() {
        return current()
                .createQuery("FROM Song", Song.class)
                .getResultList();
    }

    @Override
    @Transactional
    public Song findById(Long id) {
        return current().get(Song.class, id);
    }

    @Override
    @Transactional
    public void save(Song song) {
        current().persist(song);
    }

    @Override
    @Transactional
    public void update(Song song) {
        current().merge(song);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Song s = current().get(Song.class, id);
        if (s != null) current().remove(s);
    }
}