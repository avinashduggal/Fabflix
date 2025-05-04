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

- Problem: Director names were not their full names.
- Solution: Ignored. There is no feasible way of fixing this.
