package com.moviedb.model;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class Movie {
    private final String id;
    private final String title;
    private final Set<String> genres;
    private final double overallRating;

    public Movie(String id, String title, Collection<String> genres, double overallRating) {
        this.id = normalize(id);
        this.title = normalize(title);
        this.genres = normalizeGenres(genres);
        this.overallRating = overallRating;
    }

    public static Movie of(String id, String title, double overallRating, String... genres) {
        Set<String> genreSet = new LinkedHashSet<>();
        if (genres != null) {
            for (String genre : genres) {
                if (genre != null && !genre.trim().isEmpty()) {
                    genreSet.add(genre.trim().toLowerCase());
                }
            }
        }
        return new Movie(id, title, genreSet, overallRating);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Set<String> getGenres() {
        return genres;
    }

    public double getOverallRating() {
        return overallRating;
    }

    public boolean hasAnyGenre(Set<String> targetGenres) {
        if (targetGenres == null || targetGenres.isEmpty()) {
            return false;
        }
        for (String genre : genres) {
            if (targetGenres.contains(genre)) {
                return true;
            }
        }
        return false;
    }

    private static Set<String> normalizeGenres(Collection<String> sourceGenres) {
        Set<String> normalized = new LinkedHashSet<>();
        if (sourceGenres == null) {
            return normalized;
        }
        for (String genre : sourceGenres) {
            if (genre != null && !genre.trim().isEmpty()) {
                normalized.add(genre.trim().toLowerCase());
            }
        }
        return normalized;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Movie movie)) {
            return false;
        }
        return Objects.equals(id, movie.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Movie{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", genres=" + genres +
                ", overallRating=" + overallRating +
                '}';
    }
}
