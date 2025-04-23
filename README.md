Project 2 README.md:

 1. Demo Video URL:

 2. LIKE predicate usage:
- MovieListServlet (Lines 79, 83, and 89), used to search by title (title LIKE '%ABC%'), director (director LIKE '%ABC%'), or star (s.name LIKE '%ABC%'). Will match if the query is a substring of the result.
- MovieListServlet (Line 106), used to browse by title (title LIKE 'A%') for alphanumerical characters. Will match if the result starts with the query character. The * option instead uses REGEXP to scale with any non-alphanumerical character.

 3. Project 2 Contributions by each member:

kuanga5 (Aaron Kuang)
- Implemented login/logout functionality -- Task 1
- Implemented search and browse functionality -- Task 2
- Changed Genre and Star ordering of the Movie List page -- Task 3

avinashd (Avinash Duggal)
- Implemented Movie list extended page -- Task 3
- Implemented Single Movie extended page -- Task 3
- Implemented Single Star extended page -- Task 3
- Implemented required jump functionalities and keeping session states -- Task 3