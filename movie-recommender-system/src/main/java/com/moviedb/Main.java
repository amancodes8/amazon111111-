package com.moviedb;

import com.moviedb.model.Movie;
import com.moviedb.service.MovieRecommendationService;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        List<Movie> catalog = List.of(
                Movie.of("m1", "Interstellar", 8.6, "sci-fi", "drama"),
                Movie.of("m2", "Inception", 8.8, "sci-fi", "action"),
                Movie.of("m3", "The Dark Knight", 9.0, "action", "crime"),
                Movie.of("m4", "La La Land", 8.0, "romance", "drama"),
                Movie.of("m5", "The Notebook", 7.8, "romance", "drama"),
                Movie.of("m6", "Jumanji", 6.9, "adventure", "comedy"),
                Movie.of("m7", "Arrival", 7.9, "sci-fi", "drama"),
                Movie.of("m8", "Mad Max: Fury Road", 8.1, "action", "adventure"),
                Movie.of("m9", "The Martian", 8.0, "sci-fi", "adventure"),
                Movie.of("m10", "Whiplash", 8.5, "drama", "music"),
                Movie.of("m11", "Toy Story", 8.3, "animation", "family")
        );

        Set<String> watched = new LinkedHashSet<>(List.of("m1", "m6"));
        Map<String, Double> ratings = new LinkedHashMap<>();
        ratings.put("m1", 9.0);
        ratings.put("m6", 4.0);

        MovieRecommendationService service = new MovieRecommendationService();
        List<Movie> recommendations = service.recommendTopMovies(catalog, watched, ratings);

        for (Movie movie : recommendations) {
            System.out.println(movie.getTitle() + " -> " + movie.getOverallRating());
        }
    }
}
