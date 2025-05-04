Project 3 README.md:

 1. Demo Video URL:

 2. PreparedStatement usage:

 3. Optimization strategies used:

 4. Project 2 Contributions by each member:

kuanga5 (Aaron Kuang)
- Implemented ReCAPTCHA Verification -- Task 1
- Switched to HTTPS -- Task 2
- Encrypted Passwords -- Task 4

avinashd (Avinash Duggal)


 5. Inconsistent XML data and how it was handled:

mains243.xml:
- Problem: Genres are encoded with 4 letters, which is inconsistent with original dataset, which uses the full genre name.
- Solution: "Like" genres were merged into the full name. For consistency, new genres were expanded to their full name.
    - Examples: "Actn" --> "Action", "Advt" --> "Adventure", "Surl" --> "Surreal"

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
