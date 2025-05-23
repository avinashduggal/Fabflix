Project 4 README.md:

## Demo Video URL:
- N/A

## Project 4 Contributions by each member:
kuanga5 (Aaron Kuang)
- Enabled Connection Pooling -- Task 2

avinashd (Avinash Duggal)
- Implemented fulltext search -- Task 1
- Implemented autocomplete -- Task 1

## Connection Pooling
#### Code/configuration files  using JDBC Connection Pooling:

##### Code/Servlet files:
- src/AddMovieServlet - Connects to database to add a movie via employee dashboard.
- src/EmployeeLoginServlet - Connects to database to verify employee login credentials.
- src/GenreServlet - Connects to database to fetch genres.
- src/InsertStarServlet - Connects to database to add a star via employee dashboard.
- src/LoginServlet - Connects to database to verify customer login credentials.
- src/MetadataServlet - Connects to database to fetch database metadata.
- src/MovieListServlet - Connects to database to fetch a list of movies.
- src/PaymentServlet - Connects to database to verify payment information.
- src/SaleConfirmationServlet - Connects to database to get sale data.
- src/ShoppingCartServlet - Connects to database to fetch shopping cart data.
- src/SingleMovieServlet - Connects to database to fetch movie data.
- src/SingleStarServlet - Connects to database to fetch star data.
- src/TopTwentyMoviesServlet - Connects to database to fetch the Top 20 movies.

##### Configuration files:
- WebContent/META-INF/context.xml - Defines the initial DataSource with the Connection Pool.
- WebContent/WEB-INF/web.xml - Registers the DataSource.
- WebContent/_dashboard/META-INF/context.xml - Defines the initial DataSource with the Connection Pool for the dashboard.
- WebContent/_dashboard/WEB-INF/web.xml - Registers the DataSource for the dashboard.

#### How Connection Pooling is utilized in the Fabflix code:
- idk yet
#### Explain how Connection Pooling works with two backend SQL.
- idk yet


 