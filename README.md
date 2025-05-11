Project 3 README.md:

 **1. Demo Video URL:**

 **2. PreparedStatement usage:**
- AddMovieServlet: Used PreparedStatement to give the parameters to the add_movie stored procedure. This prevents injection attacks when going in to add a movie (through title, year, director, star name, etc.). In addition, all checks are made using PreparedStatement too, so the query to check for a duplicate will not be vulnerable to injection attacks.
- EmployeeLoginServlet: Used PreparedStatement to give the email/password to check the employee's login info. This prevents injection attacks when someone attempts to login through the employee side.
- GenreServlet: Uses PreparedStatement to fetch the genres. This isn't exactly necessary because no user input is involved here.
- InsertStarServlet: Used to give the parameters for inserting a star into the database from the employee dashboard. This prevents injection attacks when trying to add a star (through name or birth year).
- LoginServlet: Used PreparedStatement to give the email/password to check the customer's login info. This prevents injection attacks when someone attempts to login through the customer side.
- MovieListServlet: Used PreparedStatement to fetch the movies in the database according to specified parameters (searching, browsing, etc.) This prevents injection attacks when malicious input is typed into the search bar.
- ParserInserter: Used PreparedStatement to insert XML data into the database (genres, movies, stars, etc.). This prevents an injection attack through the XML files.
- PaymentServlet: Used PreparedStatement to verify credit card information, fetch customer information, and insert sales records. This prevents an injection attack that could occur if malicious input is typed into the payment area.
- SaleConfirmationServlet & ShoppingCartServlet: Used PreparedStatement to fetch movie IDs in the order/shopping cart. This isn't exactly necessary beause no user input is involved here.
- SingleMovieServlet & SingleStarServlet: Used PreparedStatement to search a movie/star based on the ID from the URL. It is possible to perform an injection attack through the URL's ID parameter, so PreparedStatement prevents this from happening.
- TopTwentyMoviesServlet: Used PreparedStatement to fetch the top 20 movies. This isn't exactly necessary because no user input is involved here.

 **3. Parsing Optimization strategies used compared to Naive Approach:**

NOTE: Optimizations were made as we went. We did not program a "completely naive" parser. Therefore, most timesave values are approximate. The following optimization strategies were implemented in our first version of the XML parser.

- Executing statements in batches of 75 and committing in batches of 75. This trades off a little bit of memory for faster execution, allowing for MySQL to make internal optimizations for speed without completely ruining memory. Executing each statement individually wastes time.
    - Timesave compared to Naive: Several minutes, at least.
 
- Creating an index on star names. Because actors63.xml and casts124.xml do not give unique identifiers for stars, to check for duplicates, we must check whether this star's name already exists in the database. However, because "name" is not a PRIMARY KEY, the naive approach must perform a full table scan (in the worst case) every time we check for duplicates. An index allows for duplicates to be found much more quickly, avoiding a full table scan.
    - Timesave compared to Naive: Approximately 10 minutes.

- Performing parsing-time error checking. Instead of attempting to insert a failed entry into the database that contains missing values, during the parsing, we keep track of which entries have missing values (these are printed in a list of inconsistent entries). This proactively filters out entries that are guaranteed to fail when insert into the database, ultimately resulting in fewer executed statements, speeding up time.
    - Timesave compared to Naive: Somewhere between 20 to 30 seconds, estimated.

- Performing additional error checking before the main insert batch. Before a stars_in_movies insert statement is created, a call to the database is made to check whether the starID already exists. If it does, the stars_in_movies insert statement is created and added to the batch. This leads to fewer statements to execute overall.
    - Timesave compared to Naive: Less than 10 seconds, estimated.

- Fetching genres ahead of time and storing them in a HashMap. Because the genres table is small (approximately 20 entries), there is very little harm in fetching the whole table before parsing of mains243.xml begins and storing it in a HashMap. This allows us to check in O(1) time whether the genre exists in the table during the Java program. If it doesn't, then we insert the genre, retrieve its ID, then add the entry to the HashMap. This HashMap also allows us to cleanly insert into genres_in_movies without having to fetch the genre IDs every time. Overall, this  resulted in at least 15000 less queries to the database during the parsing of mains243.xml.
    - Timesave compared to Naive: Several minutes, at least.

First Parser Version Runtime (Local): 45 seconds.

The following optimization strategies were implemented in our second version of the XML parser. Timesave values will be more exact going forward.

- Declaring the ParserInserter (which establishes the connection) in the main RunParser class, then passing this inserter into each smaller parser class. That is, each parser class file shares the same MySQL database connection. This means that the connection only needs to be opened and closed once, instead of three times.
    - Timesave compared to Naive/Version 1: 2 seconds.

 **4. Project 2 Contributions by each member:**

kuanga5 (Aaron Kuang)
- Implemented ReCAPTCHA Verification -- Task 1
- Switched to HTTPS -- Task 2
- Encrypted Passwords -- Task 4
- XML Parser, with inconsistency report and parsing time optimizations -- Task 6
- Minor changes to the dashboard interface -- Task 5
- Pushed to AWS and Recorded Demo

avinashd (Avinash Duggal)
- Switched to HTTPS -- Task 2
- Fixed all SQL Injection Attack vulnerabilities by switching to Prepared Statements -- Task 3
- Implemented the entire Employee login and dashboard interface -- Task 5
- Encrypted employee login details, and added ReCAPTCHA for it as well -- Tasks 5/4/1
- Made AddMovie and InsertStar servlets SQL Injection Attack proof as well by always using Prepared Statements when taking user info -- Tasks 5/3
- Implemented SQL addMovie stored procedure -- Task 5
- Minor CSS UI improvements


 **5. Inconsistent XML data and how it was handled:**

mains243.xml:
- Problem: Genres are encoded with 4 letters, which is inconsistent with original dataset, which uses the full genre name.
- Solution: "Like" genres were merged into the full name. For consistency, new genres were expanded to their full name.
    - Examples: "Actn" --> "Action", "Advt" --> "Adventure", "Surl" --> "Surreal", "Kinky" --> "Adult", "stage musical" --> "Musical"

- Problem: Genre data was relatively unclean, with many many misspellings and inconsistent capitalization.
- Solution: Used discretion to "fix" or "identify" these genres if possible. Otherwise, genre data was discarded. Some data was lost in the process.
    - Examples (Fixed): "actn" --> "Actn", "sctn" --> "Actn", "Noir Actn" --> "Noir", "draam" --> "Dram"
    - Examples (Discarded): "H", "H**", "RFP; H*", "UnDr"

- Problem: "Ctxx" (and misspellings of it) were used to identify movies with no genres (Uncategorized).
- Solution: Ignored. We did not add "Ctxx" as its own genre, as that would not make sense. If a movie had this, we considered its list of genres NULL.

- Problem: Some movie entries had duplicate fids, but were very clearly referring to different movies.
- Solution: Ignored. Duplicate fid movies were not inserted.

- Problem: Some movie entries had unknown years or directors. The database requires that these entries be NOT NULL.
- Solution: Ignored. Any movie with a missing year or director was not inserted.
    - Examples: "19yy", "UnYear99", "199x", " "

- Problem: Some movie entries had extraneous characters for the years, making integer parsing difficult.
- Solution: These entries were fixed and inserted into the database.
    - Examples: "2001 " --> "2001", "1991 " --> "1991"
 
- Problem: <dirname> tag was sometimes misidentified as <dirn>.
- Solution: Identified when this occurred, extracted the director name, and inserted into the database regardless.
    - Examples: "T.Field", "Forster", "J.Scott"

- Problem: Some movie titles and fids are blank.
- Solution: Ignored. Movies with blank titles or fids were not inserted.
 
actors63.xml:
- Problem: Some stars already present in the database are listed here.
- Solution: Only allow unique entries from this file, by name.
    - Examples: John Howard, Tom Hanks
 
- Problem: Some star entries had unknown birth years.
- Solution: If birth year is unknown, treat it as NULL and still insert into the database.

- Problem: Some years were formatted inconsistently.
- Solution: Attempt to fix the formatting if possible, then insert into database.
    - Examples: "[1]1905" --> "1905", "~1963" --> "1963", "1960+" --> "1960"

- Problem: Stars had no unique identifier besides name and date of birth.
- Solution: Encode their name using SHA-256 hashing, convert to hexadecimal, then truncate the result to 10 characters to create an ID.
    - Examples: "Harry Houdini" --> "1013b47709", "Ray Middleton" --> "100a72b176"

- Problem: Director names were not their full names.
- Solution: Ignored. There is no feasible way of fixing this.

casts124.xml
- Problem: Some stars were not in the database even after parsing actors63.xml.
- Solution: Add them into the database, then continue to insert them into stars_in_movies.

- Problem: Some stars' names were spelled wrong.
- Solution: Fix the spelling, but only for popular movies (frequently seen actors). This is a reasonable tradeoff.
    - Examples: "CarrieAnne Moss" --> "Carrie-Anne Moss", "Hogo Weaving" --> "Hugo Weaving", "Alec Guiness" --> "Alec Guinness"

- Problem: Some movies were not in the database even after parsing mains243.xml:
- Solution: Ignored. Did not add information for these movies.

- Problem: "sa", "s a", and "sr" are used to denote roles where the actor is unknown but the role played is significant.
- Solution: Ignored. Did not add information for these in stars_in_movies.
