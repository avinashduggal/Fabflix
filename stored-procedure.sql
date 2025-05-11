DELIMITER //

CREATE PROCEDURE add_movie(
    IN movie_title VARCHAR(100),
    IN movie_year INT,
    IN movie_director VARCHAR(100),
    IN star_name VARCHAR(100),
    IN star_birth_year INT,
    IN genre_name VARCHAR(32)
)
BEGIN
  DECLARE movie_id VARCHAR(10);
  DECLARE star_id  VARCHAR(10);
  DECLARE genre_id INT;
  DECLARE max_movie_id_num INT;
  DECLARE max_star_id_num  INT;
  DECLARE star_exists      INT;
  DECLARE genre_exists     INT;

START TRANSACTION;

-- Modified to handle non-numeric values safely
SELECT CAST(SUBSTRING(MAX(id),3) AS UNSIGNED) INTO max_movie_id_num
FROM movies
WHERE id LIKE 'tt%'
  AND SUBSTRING(id,3) REGEXP '^[0-9]+$';  -- Only consider numeric IDs

SET movie_id = CONCAT('tt', LPAD(IFNULL(max_movie_id_num,0)+1,7,'0'));
  IF NOT EXISTS (
     SELECT 1 FROM movies
      WHERE title = movie_title
        AND year  = movie_year
        AND director = movie_director
  ) THEN
    INSERT INTO movies (id,title,year,director)
      VALUES (movie_id, movie_title, movie_year, movie_director);
SELECT CONCAT('Created movie ', movie_id) AS status_msg;
ELSE
SELECT id INTO movie_id
FROM movies
WHERE title = movie_title
          AND year  = movie_year
  AND director = movie_director
    LIMIT 1;
SELECT CONCAT('Found existing movie ', movie_id) AS status_msg;
END IF;

-- Modified to handle non-numeric values safely
SELECT CAST(SUBSTRING(MAX(id),3) AS UNSIGNED) INTO max_star_id_num
FROM stars
WHERE id LIKE 'nm%'
  AND SUBSTRING(id,3) REGEXP '^[0-9]+$';  -- Only consider numeric IDs

SET star_id = CONCAT('nm', LPAD(IFNULL(max_star_id_num,0)+1,7,'0'));

SELECT COUNT(*) INTO star_exists
FROM stars
WHERE name = star_name
  AND (birthYear = star_birth_year
    OR (birthYear IS NULL AND star_birth_year IS NULL));
IF star_exists = 0 THEN
INSERT INTO stars (id,name,birthYear)
VALUES (star_id, star_name, star_birth_year);
SELECT CONCAT('Created star ', star_id) AS status_msg;
ELSE
SELECT id INTO star_id
FROM stars
WHERE name = star_name
  AND (birthYear = star_birth_year
    OR (birthYear IS NULL AND star_birth_year IS NULL))
    LIMIT 1;
SELECT CONCAT('Found existing star ', star_id) AS status_msg;
END IF;

SELECT COUNT(*) INTO genre_exists
FROM genres WHERE name = genre_name;
IF genre_exists = 0 THEN
    INSERT INTO genres (name) VALUES (genre_name);
    SET genre_id = LAST_INSERT_ID();
SELECT CONCAT('Created genre ', genre_id) AS status_msg;
ELSE
SELECT id INTO genre_id FROM genres WHERE name = genre_name;
SELECT CONCAT('Found existing genre ', genre_id) AS status_msg;
END IF;

  IF NOT EXISTS (
    SELECT 1 FROM stars_in_movies
     WHERE starId = star_id
       AND movieId = movie_id
  ) THEN
    INSERT INTO stars_in_movies (starId,movieId)
      VALUES (star_id, movie_id);
SELECT 'Linked star to movie' AS status_msg;
ELSE
SELECT 'Star already linked to movie' AS status_msg;
END IF;

  IF NOT EXISTS (
    SELECT 1 FROM genres_in_movies
     WHERE genreId = genre_id
       AND movieId = movie_id
  ) THEN
    INSERT INTO genres_in_movies (genreId,movieId)
      VALUES (genre_id, movie_id);
SELECT 'Linked genre to movie' AS status_msg;
ELSE
SELECT 'Genre already linked to movie' AS status_msg;
END IF;

  IF NOT EXISTS (
    SELECT 1 FROM ratings WHERE movieId = movie_id
  ) THEN
    INSERT INTO ratings (movieId,rating,numVotes)
      VALUES (movie_id,0.0,0);
SELECT 'Initialized rating record' AS status_msg;
END IF;

COMMIT;
SELECT movie_id AS new_movie_id;
END //
DELIMITER ;