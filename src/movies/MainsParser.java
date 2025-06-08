package movies;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class MainsParser extends DefaultHandler {
    List<Movie> myMovies;
    private String tempVal;
    private Movie tempMovie;
    private String tempDirector;
    private boolean inDirector;
    private boolean badMovie;
    private final ParserInserter inserter;
    private HashMap<String, Integer> genreToId;
    private FileWriter fw;

    public MainsParser(ParserInserter inserter) {
        myMovies = new ArrayList<>();
        this.inserter = inserter;
        genreToId = new HashMap<>();
        inserter.fillGenres(genreToId);
        badMovie = false;
        try {
            fw = new FileWriter("mainsInconsistencyReport.txt");
        } catch (IOException e) {
            System.out.println("Error writing to file");
        }
    }

    public void run() {
        parseDocument();
        inserter.addMovies(myMovies);
        myMovies.clear();
        try {
            fw.close();
        } catch (IOException e) {
            System.out.println("Error writing to file");
        }
    }

    private void parseDocument() {

        SAXParserFactory spf = SAXParserFactory.newInstance();
        try {
            SAXParser sp = spf.newSAXParser();
            sp.parse("mains243.xml", this);

        } catch (SAXException se) {
            se.printStackTrace();
        } catch (ParserConfigurationException pce) {
            pce.printStackTrace();
        } catch (IOException ie) {
            ie.printStackTrace();
        }
    }

    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        tempVal = "";
        if (qName.equalsIgnoreCase("DirectorFilms")) {
            tempDirector = "";
        } else if (qName.equalsIgnoreCase("Director")) {
            // Exists solely to detect the mislabeling of "dirname" as "dirn"
            inDirector = true;
        }
        else if (qName.equalsIgnoreCase("Film")) {
            tempMovie = new Movie();
            tempMovie.setDirector(tempDirector);
        }
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        tempVal = new String(ch, start, length);
    }

    public void endElement(String uri, String localName, String qName) throws SAXException {
        if (qName.equalsIgnoreCase("DirName")) {
            if (tempVal.regionMatches(true, 0, "UnYear", 0, 6)) {
                badMovie = true;
                System.out.println("No director specified\nElement: <dirname>\nValue: '" + tempVal + "'");
                return;
            }
            tempDirector = tempVal;
        } else if (qName.equalsIgnoreCase("Director")) {
            inDirector = false;
        } else if (qName.equalsIgnoreCase("DirN") && inDirector) {
            tempDirector = tempVal;
            badMovie = true;
            // Schema inconsistency: Director names in the <director> element should be reported in <dirname> and not <dirn>
            System.out.println("Incorrect Element Name: Director names should be specified in <dirname>\nElement: <dirn>\nValue: '" + tempVal + "'");
        } else if (qName.equalsIgnoreCase("fid")) {
            if (tempVal.trim().isEmpty()) {
                System.out.println("Invalid Element Value: Film ID cannot be blank\nElement: <fid>\nValue: '" + tempVal + "'");
                badMovie = true;
                return;
            }
            tempMovie.setId(tempVal);
        } else if (qName.equalsIgnoreCase("filmed")) {
            badMovie = true;
            tempMovie.setId(tempVal);
            // Schema inconsistency: movies.Movie IDs should be reported in <fid> and not <filmed>
            System.out.println("Incorrect Element Name: Director names should be specified in <fid>\nElement: <filmed>\nValue: '" + tempVal + "'");
        } else if (qName.equalsIgnoreCase("t")) {
            if (tempVal.trim().isEmpty()) {
                System.out.println("Invalid Element Value: Film Title cannot be blank\nElement: <t>\nValue: '" + tempVal + "'");
                badMovie = true;
                return;
            }
            tempMovie.setTitle(tempVal);
        } else if (qName.equalsIgnoreCase("Year")) {
            try {
                String spaceless = tempVal.trim();
                if (spaceless.equals(tempVal)) {
                    tempMovie.setYear(Integer.parseInt(tempVal));
                }
                else {
                    tempMovie.setYear(Integer.parseInt(spaceless));
                    badMovie = true;
                    System.out.println("Invalid Element Value: Year values should not have extraneous whitespace\nElement: <year>\nValue: '" + tempVal + "'");
                }
            } catch (NumberFormatException e) {
                badMovie = true;
                // Schema inconsistency: Non-numerical years should have a blank year and be reported in <errors> instead.
                System.out.println("Invalid Element Value: Non-numerical year values should be reported in <errors> and not <year>\nElement: <year>\nValue: '" + tempVal + "'");
            }
        } else if (qName.equalsIgnoreCase("Cat")) {
            String spaceless = tempVal.trim();
            // Handle inconsistent spacing.
            if (spaceless.isEmpty()) {
                badMovie = true;
                System.out.println("Invalid Element Value: Genre values should not be blank\nElement: <cat>\nValue: '" + tempVal + "'");
                return;
            } else if (!spaceless.equals(tempVal)) {
                badMovie = true;
                System.out.println("Invalid Element Value: Genre values should not have extraneous whitespace\nElement: <cat>\nValue: '" + tempVal + "'");
            }
            tempVal = spaceless;

            // Handle all inconsistencies in spelling. I'd rather fix these than just leave the rows out.
            if (tempVal.regionMatches(true, 0, "Dram", 0, 4) || tempVal.equals("Draam") || tempVal.equals("ram")) {
                if (!tempVal.equals("Dram")) {
                    badMovie = true;
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Dram'\nElement: <cat>\nValue: '" + tempVal + "'");
                    }
                }
                tempVal = "Drama";
            } else if (tempVal.regionMatches(true, 0, "Susp", 0, 4)) {
                if (!tempVal.equals("Susp")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Susp'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Suspense";
            } else if (tempVal.regionMatches(true, 0, "Romt", 0, 4) || tempVal.equals("Ront")) {
                if (!tempVal.equals("Romt")) {
                    badMovie = true;
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Romt'\nElement: <cat>\nValue: '" + tempVal + "'");
                    }
                }
                tempVal = "Romance";
            } else if (tempVal.regionMatches(true, 0, "Musc", 0, 4) || tempVal.equals("Muusc") || tempVal.equals("stage musical")) {
                if (!tempVal.equals("Musc")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Musc'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Musical";
            } else if (tempVal.regionMatches(true, 0, "Myst", 0, 4)) {
                if (!tempVal.equals("Myst")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Myst'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Mystery";
            } else if (tempVal.regionMatches(true, 0, "Comd", 0, 4) || tempVal.equals("Cond")) {
                if (!tempVal.equals("Comd")) {
                    badMovie = true;
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Comd'\nElement: <cat>\nValue: '" + tempVal + "'");
                    }
                }
                tempVal = "Comedy";
            } else if (tempVal.regionMatches(true, 0, "Docu", 0, 4) || tempVal.equals("Ducu") || tempVal.equals("Dicu") || tempVal.equals("Duco")) {
                if (!tempVal.equals("Docu")) {
                    badMovie = true;
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Docu'\nElement: <cat>\nValue: '" + tempVal + "'");
                    }
                }
                tempVal = "Documentary";
            } else if (tempVal.regionMatches(true, 0, "Advt", 0, 4) || tempVal.equals("Adctx") || tempVal.equals("Adct")) {
                if (!tempVal.equals("Advt")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Advt'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Adventure";
            } else if (tempVal.regionMatches(true, 0, "Actn", 0, 4) || tempVal.equals("Axtn") || tempVal.equals("Act") || tempVal.equals("Sctn") || tempVal.equals("Viol")) {
                if (!tempVal.equals("Actn")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Actn'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Action";
            } else if (tempVal.regionMatches(true, 0, "West", 0, 4)) {
                if (!tempVal.equals("West")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Actn'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Western";
            } else if (tempVal.regionMatches(true, 0, "Fant", 0, 4)) {
                if (!tempVal.equals("Fant")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Fant'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Fantasy";
            } else if (tempVal.regionMatches(true, 0, "ScFi", 0, 4) || tempVal.equals("SciF") || tempVal.equals("S.F.") || tempVal.equals("SxFi")) {
                if (!tempVal.equals("ScFi")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'ScFi'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Sci-Fi";
            } else if (tempVal.regionMatches(true, 0, "Horr", 0, 4) || tempVal.equals("Hor")) {
                if (!tempVal.equals("Horr")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Horr'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Horror";
            } else if (tempVal.regionMatches(true, 0, "BioP", 0, 4) || tempVal.equals("BioG") || tempVal.equals("Bio") || tempVal.equals("BioB")) {
                if (!tempVal.equals("BioP")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'BioP'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Biography";
            } else if (tempVal.regionMatches(true, 0, "CnR", 0, 3) || tempVal.equals("CmR")) {
                if (!tempVal.equals("CnR")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'CnR'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Cops N' Robbers";
            } else if (tempVal.regionMatches(true, 0, "Surl", 0, 4) || tempVal.equals("Surr") || tempVal.equals("surreal")) {
                if (!tempVal.equals("Surl")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Surl'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Surreal";
            } else if (tempVal.regionMatches(true, 0, "Noir", 0, 4)) {
                if (!tempVal.equals("Noir")) {
                    badMovie = true;
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Noir'\nElement: <cat>\nValue: '" + tempVal + "'");
                    }
                }
                tempVal = "Noir";
            } else if (tempVal.regionMatches(true, 0, "Disa", 0, 4) || tempVal.equals("Dist")) {
                if (!tempVal.equals("Disa")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Disa'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Disaster";
            } else if (tempVal.regionMatches(true, 0, "Porn", 0, 4) || tempVal.equals("Porb")) {
                if (!tempVal.equals("Porn")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'Porn'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Adult";
            } else if (tempVal.regionMatches(true, 0, "AvGa", 0, 4) || tempVal.equals("Avant Garde") || tempVal.equals("Art Video")) {
                if (!tempVal.equals("AvGa")) {
                    badMovie = true;
                    System.out.println("Invalid Element Value: The correct category name is 'AvGa'\nElement: <cat>\nValue: '" + tempVal + "'");
                }
                tempVal = "Avant Garde";
            } else if (tempVal.regionMatches(true, 0, "Psyc", 0, 4)) {
                if (!tempVal.equals("Psyc")) {
                    badMovie = true;
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Psyc'\nElement: <cat>\nValue: '" + tempVal + "'");
                    }
                }
                tempVal = "Psychological";
            } else if (tempVal.equals("Cart")) {
                tempVal = "Animation";
            } else if (tempVal.equals("Hist")) {
                tempVal = "History";
            } else if (tempVal.equals("Crim")) {
                tempVal = "Crime";
            } else if (tempVal.equals("Natu")) {
                tempVal = "Nature";
            } else if (tempVal.equals("Faml")) {
                tempVal = "Family";
            } else if (tempVal.equals("Expm")) {
                tempVal = "Experimental";
            } else if (tempVal.equals("Kinky")) {
                tempVal = "Adult";
            } else if (tempVal.equals("TVmini")) {
                tempVal = "TV Miniseries";
            } else if (tempVal.equals("Sati")) {
                tempVal = "Satire";
            } else if (tempVal.length() > 4) {
                System.out.println("Invalid Element Value: Categories should be at most 4 characters\nElement: <cat>\nValue: '" + tempVal + "'");
                badMovie = true;
                if (tempVal.equals("sports")) {
                    tempVal = "Sport";
                } else if (tempVal.equals("anti-Dram")) {
                    tempVal = "Anti-Drama";
                } else if (tempVal.equals("verite")) {
                    tempVal = "Verite";
                } else if (!(tempVal.equals("Allegory") || tempVal.equals("Weird"))) {
                    return;
                }
            } else if (tempVal.equals("H") || tempVal.equals("txx") || tempVal.equals("H**") || tempVal.equals("H0") || tempVal.equals("CA") || tempVal.equals("Homo") || tempVal.equals("UnDr")) {
                System.out.println("Invalid Element Value: Unrecognized Genre Name\nElement: <cat>\nValue: '" + tempVal + "'");
                badMovie = true;
                return;
            } else if (tempVal.equalsIgnoreCase("Ctxx")) {
                return;
            }

            if (genreToId.get(tempVal) == null) {
                inserter.insertGenre(genreToId, tempVal);
            }
            tempMovie.addGenre(genreToId.get(tempVal));
        } else if (qName.equalsIgnoreCase("Film")) {
            if (tempMovie.getId().equals(".") || tempMovie.getTitle().equals(".") || tempMovie.getYear() == -1 || tempMovie.getDirector().equals(".")) {
                try {
                    fw.write("Inconsistent movies.Movie: " + tempMovie.toString() + "\n");
                } catch(IOException e) {
                    e.printStackTrace();
                }
                System.out.println("Inconsistent movies.Movie: " + tempMovie.toString() + "\n");
            } else {
                if (badMovie) {
                    try {
                        fw.write("Inconsistent movies.Movie: " + tempMovie.toString() + "\n");
                    } catch(IOException e) {
                        e.printStackTrace();
                    }
                    System.out.println("Inconsistent movies.Movie: " + tempMovie.toString() + "\n");
                }
                myMovies.add(tempMovie);
                if (myMovies.size() == 75) {
                    inserter.addMovies(myMovies);
                    myMovies.clear();
                }
            }
            badMovie = false;
        }
    }
}
