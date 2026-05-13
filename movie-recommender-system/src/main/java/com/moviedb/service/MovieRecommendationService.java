package com.moviedb.service;

import com.moviedb.model.Movie;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MovieRecommendationService {
    private static final int MAX_RESULTS = 10;
    private static final double MIN_RECOMMENDED_RATING = 7.0;
    private static final double LIKED_GENRE_BONUS = 2.0;
    private static final double DISLIKED_GENRE_PENALTY = 3.0;
    private static final double LIKED_MATCH_MULTIPLIER = 1.2;

    public List<Movie> recommendTopMovies(List<Movie> catalog,
                                          Set<String> watchedMovieIds,
                                          Map<String, Double> ratingsByMovieId) {
        if (catalog == null || catalog.isEmpty()) {
            return List.of();
        }

        Set<String> normalizedWatched = normalizeIds(watchedMovieIds);
        Map<String, Double> normalizedRatings = normalizeRatings(ratingsByMovieId);
        Map<String, Movie> movieById = indexById(catalog);

        Set<String> likedGenres = new LinkedHashSet<>();
        Set<String> dislikedGenres = new LinkedHashSet<>();

        for (String watchedId : normalizedWatched) {
            Movie watchedMovie = movieById.get(watchedId);
            if (watchedMovie == null) {
                continue;
            }
            double rating = normalizedRatings.getOrDefault(watchedId, 0.0);
            if (rating > 5.0) {
                likedGenres.addAll(watchedMovie.getGenres());
            } else {
                dislikedGenres.addAll(watchedMovie.getGenres());
            }
        }

        List<ScoredMovie> scoredMovies = new ArrayList<>();
        for (Movie candidate : catalog) {
            if (candidate == null || normalizedWatched.contains(candidate.getId().toLowerCase())) {
                continue;
            }
            if (candidate.getOverallRating() < MIN_RECOMMENDED_RATING) {
                continue;
            }

            boolean matchesLiked = candidate.hasAnyGenre(likedGenres);
            boolean matchesDisliked = candidate.hasAnyGenre(dislikedGenres);

            if (!likedGenres.isEmpty() && matchesDisliked && !matchesLiked) {
                continue;
            }

            double score = candidate.getOverallRating();
            if (matchesLiked) {
                score += LIKED_GENRE_BONUS;
                score *= LIKED_MATCH_MULTIPLIER;
            } else if (!dislikedGenres.isEmpty()) {
                score += 0.25;
            }

            if (matchesDisliked && !matchesLiked) {
                score -= DISLIKED_GENRE_PENALTY;
            }

            scoredMovies.add(new ScoredMovie(candidate, score));
        }

        scoredMovies.sort(Comparator
                .comparingDouble(ScoredMovie::score).reversed()
                .thenComparing((ScoredMovie item) -> item.movie().getOverallRating(), Comparator.reverseOrder())
                .thenComparing(item -> item.movie().getTitle(), String.CASE_INSENSITIVE_ORDER));

        List<Movie> recommendations = new ArrayList<>();
        for (int index = 0; index < Math.min(MAX_RESULTS, scoredMovies.size()); index++) {
            recommendations.add(scoredMovies.get(index).movie());
        }
        return recommendations;
    }

    private Map<String, Movie> indexById(List<Movie> catalog) {
        Map<String, Movie> indexed = new HashMap<>();
        for (Movie movie : catalog) {
            if (movie != null && movie.getId() != null) {
                indexed.put(movie.getId().toLowerCase(), movie);
            }
        }
        return indexed;
    }

    private Set<String> normalizeIds(Set<String> ids) {
        Set<String> normalized = new HashSet<>();
        if (ids == null) {
            return normalized;
        }
        for (String id : ids) {
            if (id != null && !id.trim().isEmpty()) {
                normalized.add(id.trim().toLowerCase());
            }
        }
        return normalized;
    }

    private Map<String, Double> normalizeRatings(Map<String, Double> ratingsByMovieId) {
        Map<String, Double> normalized = new HashMap<>();
        if (ratingsByMovieId == null) {
            return normalized;
        }
        for (Map.Entry<String, Double> entry : ratingsByMovieId.entrySet()) {
            String key = entry.getKey();
            Double value = entry.getValue();
            if (key != null && !key.trim().isEmpty() && value != null) {
                normalized.put(key.trim().toLowerCase(), value);
            }
        }
        return normalized;
    }

    private record ScoredMovie(Movie movie, double score) {
    }
}
