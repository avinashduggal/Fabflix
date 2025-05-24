Project 4 README.md:

## Demo Video URL:
- N/A

## Project 4 Contributions by each member:
kuanga5 (Aaron Kuang)
- Enabled Connection Pooling -- Task 2
- Created Master/Slave instances and linked them together -- Task 3
- Configured Load Balancer and modified code to send all write requests to Master MySQL -- Task 4
- Pushed to AWS and recorded demo

avinashd (Avinash Duggal)
- Implemented Full-text Search -- Task 1
- Implemented Autocomplete -- Task 1
- Implemented Fuzzy Search
- Verified MySQL requests were sent to the correct MySQL instance -- Task 4

## Instruction of Deployment:
- git clone https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-real-eyes-realize-real-lies
- cd https://github.com/uci-jherold2-2025spring-cs122b/2025-spring-cs-122b-real-eyes-realize-real-lies
- mvn package
- ls -lah /var/lib/tomcat10/webapps/
- - Verify that the fabflix-real-eyes war file is not listed.
- sudo cp ./target/*.war /var/lib/tomcat10/webapps
- - This copies over the newly created war file.
- ls -lah /var/lib/tomcat10/webapps/
- - Verify that the fabflix-real-eyes war file is now listed.
- Head over to http://URL:8080/manager/html and deploy the application.
- The web application should be deployed now!

## Fuzzy Search
#### Design of Fuzzy Search:
- The Fuzzy Search ensures that customers who perform a search do not need to spell the entire text query correctly for results to be returned (though, the query must still be close enough to a result). It works by calculating the edit distance to every movie title in the database, and if the edit distance falls within a specific threshold, that movie title is returned as a result, even if the title is not exact. This makes it so that spelling is less important --- a customer could misspell a movie title and still get the result back.

#### Implementation of Fuzzy Search:
- Fuzzy Search was implemented in both the autocomplete and the full-text search results. It works by unioning a query with the LEDA approach. It calculates whether the edit distance of the query is within some integer value (0.3 * the length of the query) to any movie titles in the database. Any movie titles with a small enough edit distance are returned as results. In MovieListServlet and MovieSuggestionServlet, this algorithm is added to the main search query so that it works in conjunction with full-text search.
## Connection Pooling
#### Code/configuration files using JDBC Connection Pooling:

##### Code/Servlet files:
- src/AddMovieServlet - Connects to database to add a movie via employee dashboard.
- src/EmployeeLoginServlet - Connects to database to verify employee login credentials.
- src/GenreServlet - Connects to database to fetch genres.
- src/InsertStarServlet - Connects to database to add a star via employee dashboard.
- src/LoginServlet - Connects to database to verify customer login credentials.
- src/MetadataServlet - Connects to database to fetch database metadata.
- src/MovieListServlet - Connects to database to fetch a list of movies.
- src/MovieSuggestionServlet - Connects to database to fetch movies for the autocomplete.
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
- Connection Pooling is done to create a pool of connections. Formerly, we had to open and close connections to servlets every time. A Connection Pool reduces this overhead by keeping an "active" list of connections that can be used and reused by servlets. Instead of asking for a new connection every time, TomCat can simply reuse a connection in the pool that hasn't been used recently.

#### Explain how Connection Pooling works with two backend SQL.
- We have two Connection Pools --- one for the Master SQL instance and one for the Slave SQL instance. The Master SQL instance can handle reads and writes, while the Slave SQL instance can only handle reads. This is because updates to the database are only propagated from Master to Slave and not the other way around. Whenever a servlet needs a connection that will write to the database, it requests a connection from the "masterdb" pool. Whenever a servlet requests a connection that will only read from the database, it requests a connection from the "slavedb" pool. This way, we can cleanly separate which connections are for which purposes. The independent pools ensure that we do not send write requests to the Slave MySQL instance.

## Master/Slave
#### Code/configuration files routing queries to Master/Slave SQL:

##### Code/Servlet files routing to Master:
- src/AddMovieServlet - Connects to database to add a movie via employee dashboard (Read/Write).
- src/InsertStarServlet - Connects to database to add a star via employee dashboard (Read/Write).
- src/PaymentServlet - Connects to database to verify payment information and add sales records (Read/Write).

##### Code/Servlet files routing to Slave:
- src/EmployeeLoginServlet - Connects to database to verify employee login credentials (Read Only).
- src/GenreServlet - Connects to database to fetch genres (Read Only).
- src/LoginServlet - Connects to database to verify customer login credentials (Read Only).
- src/MetadataServlet - Connects to database to fetch database metadata (Read Only).
- src/MovieListServlet - Connects to database to fetch a list of movies (Read Only).
- src/MovieSuggestionServlet - Connects to database to fetch movies for the autocomplete (Read Only).
- src/SaleConfirmationServlet - Connects to database to get sale data (Read Only).
- src/ShoppingCartServlet - Connects to database to fetch shopping cart data (Read Only).
- src/SingleMovieServlet - Connects to database to fetch movie data (Read Only).
- src/SingleStarServlet - Connects to database to fetch star data (Read Only).
- src/TopTwentyMoviesServlet - Connects to database to fetch the Top 20 movies (Read Only).

##### Configuration files:
- WebContent/META-INF/context.xml - Defines 2 DataSources --- one for the Master SQL instance, one for the Slave SQL instance.
- WebContent/WEB-INF/web.xml - Registers the DataSources.
- WebContent/_dashboard/META-INF/context.xml - Defines 2 DataSources for the dashboard --- one for the Master SQL instance, one for the Slave SQL instance.
- WebContent/_dashboard/WEB-INF/web.xml - Registers the DataSources for the dashboard.

#### How read/write requests were routed to Master/Slave SQL:
- We had two DataSources. The one named masterdb defined the connection to the Master MySQL instance, which could handle reads or writes. The one named slavedb defined the connection to the Slave MySQL instance, which could only handle reads. These DataSources were defined in the context.xml files and registered in the web.xml files. When a servlet was to be initialized, it did an initial context lookup, either to "masterdb" or "slavedb" depending on whether the servlet needed the connection to do reads/writes or only reads. If a servlet only needed to do reads (such as GenresServlet, which merely fetches the Genres), it did a context lookup for the "slavedb", because this handled requests that only had reads. However, if a servlet needed to do writes (such as AddMovieServlet, which adds a movie into the database from the employee dashboard), it would do a context lookup for the "masterdb", because this handled requests that needed writes. This way, all write operations were directed to the Master MySQL instance, while the Slave MySQL instance could only handle read operations.
 