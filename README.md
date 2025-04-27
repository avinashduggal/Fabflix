Project 2 README.md:

 1. Demo Video URL:

 2. LIKE predicate usage:
- MovieListServlet (Lines 101, 105, and 111), used to search by title (title LIKE '%ABC%'), director (director LIKE '%ABC%'), or star (s.name LIKE '%ABC%'). Will match if the query is a substring of the result.
- MovieListServlet (Line 129), used to browse by title (title LIKE 'A%') for alphanumerical characters. Will match if the result starts with the query character. The * option instead uses REGEXP to scale with any non-alphanumerical character.

 3. Project 2 Contributions by each member:

kuanga5 (Aaron Kuang)
- Implemented login/logout functionality -- Task 1
- Created navbar, additional CSS design
- Implemented search and browse functionality, including the Main page -- Task 2
- Changed Genre and Star ordering of the Movie List page -- Task 3
- Fixed browsing by Genre from a Single Movie page -- Task 3
- Fixed "Place Order" functionality of the Payment page -- Task 4
- Created Order Confirmation Page -- Task 4

avinashd (Avinash Duggal)
- Implemented Movie list extended page -- Task 3
- Implemented Single Movie extended page -- Task 3
- Implemented Single Star extended page -- Task 3
- Implemented required jump functionalities and keeping session states -- Task 3
- Modified original CSS for improved aesthetics (transitioned to a dark theme)
- Implemented Shopping Cart Page and Add to Cart Functionalities -- Task 4
- Implemented Payment page and servlet -- Task 4
- Additional modification to the webpages by adding a logo