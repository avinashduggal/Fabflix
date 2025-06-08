package movies;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class CastsParser extends DefaultHandler {
    List<StarInMovie> myStarsInMovies;
    private String tempVal;
    private StarInMovie tempStarInMovie;
    private boolean badStarInMovie;
    private final ParserInserter inserter;
    private FileWriter fw;

    public CastsParser(ParserInserter inserter) {
        myStarsInMovies = new ArrayList<>();
        this.inserter = inserter;
        badStarInMovie = false;
        try {
            fw = new FileWriter("castsInconsistencyReport.txt");
        } catch (IOException e) {
            System.out.println("Error writing to file");
        }
    }

    public void run() {
        parseDocument();
        inserter.addStarsInMovies(myStarsInMovies);
        myStarsInMovies.clear();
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
            sp.parse("casts124.xml", this);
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
        if (qName.equalsIgnoreCase("m")) {
            tempStarInMovie = new StarInMovie();
        }
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        tempVal = new String(ch, start, length);
    }

    public void endElement(String uri, String localName, String qName) throws SAXException {
        if (qName.equalsIgnoreCase("a")) {
            String spaceless = tempVal.trim();
            if (!spaceless.equals(tempVal)) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: movies.Star name values should not have extraneous whitespace\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = spaceless;
            } else if (spaceless.equals("s a") || spaceless.equals("sa") || spaceless.equals("sr")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: No star name provided\nElement: <a>\nValue: '" + tempVal + "'");
                return;
            }
            // Fixing incorrect star names for popular movies.
            else if (tempVal.equals("Hogo Weaving")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: Incorrect star name\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = "Hugo Weaving";
            }
            else if (tempVal.equals("CarrieAnne Moss")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: Incorrect star name\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = "Carrie-Anne Moss";
            }
            else if (tempVal.equals("Laurence Fishburn")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: Incorrect star name\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = "Laurence Fishburne";
            }
            else if (tempVal.equals("Laurence Oliver")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: Incorrect star name\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = "Laurence Olivier";
            }
            else if (tempVal.equals("Alec Guiness")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: Incorrect star name\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = "Alec Guinness";
            }
            else if (tempVal.equals("Jon Voigt")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: Incorrect star name\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = "Jon Voight";
            }
            else if (tempVal.equals("Kristin ScottThomas") || tempVal.equals("Kristen Scott Thomas")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: Incorrect star name\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = "Kristin Scott Thomas";
            }
            else if (tempVal.equals("Emmanuelle Beart")) {
                badStarInMovie = true;
                System.out.println("Invalid Element Value: Incorrect star name\nElement: <a>\nValue: '" + tempVal + "'");
                tempVal = "Emmanuelle B├â┬®art";
            }
            tempStarInMovie.setName(tempVal);
        } else if (qName.equalsIgnoreCase("f")) {
            tempStarInMovie.setMovieId(tempVal);
        } else if (qName.equalsIgnoreCase("m")) {
            if (tempStarInMovie.getName().equals(".") || tempStarInMovie.getMovieId().equals(".")) {
                try {
                    fw.write("Inconsistent movies.Star in movies.Movie: " + tempStarInMovie.toString() + "\n");
                } catch(IOException e) {
                    e.printStackTrace();
                }
                System.out.println("Inconsistent movies.Star in movies.Movie: " + tempStarInMovie.toString() + "\n");
            } else {
                if (badStarInMovie) {
                    try {
                        fw.write("Inconsistent movies.Star in movies.Movie: " + tempStarInMovie.toString() + "\n");
                    } catch(IOException e) {
                        e.printStackTrace();
                    }
                    System.out.println("Inconsistent movies.Star in movies.Movie: " + tempStarInMovie.toString() + "\n");
                }
                myStarsInMovies.add(tempStarInMovie);
                if (myStarsInMovies.size() == 75) {
                    inserter.addStarsInMovies(myStarsInMovies);
                    myStarsInMovies.clear();
                }
            }
            badStarInMovie = false;
        }
    }
}
