CREATE TABLE movies (
    id varchar(10) NOT NULL,
    title varchar(100) NOT NULL,
    year int NOT NULL,
    director varchar(100) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE stars (
    id varchar(10) NOT NULL,
    name varchar(100) NOT NULL,
    birthYear int,
    PRIMARY KEY (id)
);

CREATE TABLE stars_in_movies (
    starId varchar(10) NOT NULL,
    movieId varchar(10) NOT NULL,
    PRIMARY KEY (starId, movieId),
    FOREIGN KEY (starId) REFERENCES stars(id),
    FOREIGN KEY (movieId) REFERENCES movies(id)
);