# Movie Recommender System

## Folder Structure

```text
movie-recommender-system/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                └── moviedb/
                    ├── Main.java
                    ├── model/
                    │   └── Movie.java
                    └── service/
                        └── MovieRecommendationService.java
```

## Problem Summary

- Users watch and rate movies.
- Ratings above 5 are treated as liked.
- Ratings of 5 or below are treated as disliked.
- Recommended movies should match liked genres.
- Movies that match disliked genres should be avoided.
- Only movies with overall rating 7.0 or higher are considered.
- If a movie matches a liked genre, it gets a 1.2x boost.
- Return the top 10 recommendations.

## Implementation Notes

The service builds two genre sets from the user's history:

- liked genres from watched movies rated above 5
- disliked genres from watched movies rated 5 or below

Then it scores each unseen movie in the catalog:

- base score = overall rating
- bonus if it matches liked genres
- penalty if it matches disliked genres
- boost if it matches liked genres strongly enough to qualify for the 1.2x multiplier

Movies are sorted by score, then by overall rating, then by title.
