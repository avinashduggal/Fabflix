
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class XMLParser extends DefaultHandler {

    List<Movie> myMovies, badMovies;
    private String tempVal;
    private Movie tempMovie;
    private String tempDirector;
    private boolean inDirector;
    private final XMLMovieInsert inserter;

    public XMLParser() {
        myMovies = new ArrayList<>();
        badMovies = new ArrayList<>();
        inserter = new XMLMovieInsert();
    }

    public void runExample() {
        parseDocument();
        inserter.addMovies(myMovies);
        myMovies.clear();

        // TEMPORARY. These movies have no year. I don't know what to do with them yet.
        Iterator<Movie> it = badMovies.iterator();
        while (it.hasNext()) {
            System.out.println(it.next().toString());
        }
    }

    private void parseDocument() {

        //get a factory
        SAXParserFactory spf = SAXParserFactory.newInstance();
        try {

            //get a new instance of parser
            SAXParser sp = spf.newSAXParser();

            //parse the file and also register this class for call backs
            sp.parse("mains243.xml", this);

        } catch (SAXException se) {
            se.printStackTrace();
        } catch (ParserConfigurationException pce) {
            pce.printStackTrace();
        } catch (IOException ie) {
            ie.printStackTrace();
        }
    }

    private void printData() {

        System.out.println("No of Movies '" + myMovies.size() + "'.");

        Iterator<Movie> it = myMovies.iterator();
        while (it.hasNext()) {
            System.out.println(it.next().toString());
        }
    }

    //Event Handlers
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
            tempDirector = tempVal;
        } else if (qName.equalsIgnoreCase("Director")) {
            inDirector = false;
        } else if (qName.equalsIgnoreCase("DirN") && inDirector) {
            tempDirector = tempVal;
            // Schema inconsistency: Director names in the <director> element should be reported in <dirname> and not <dirn>
            System.out.println("Incorrect Element Name: Director names should be specified in <dirname>\nElement: <dirn>\nValue: '" + tempVal + "'\n");
        } else if (qName.equalsIgnoreCase("fid")) {
            tempMovie.setId(tempVal);
        } else if (qName.equalsIgnoreCase("filmed")) {
            tempMovie.setId(tempVal);
            // Schema inconsistency: Movie IDs should be reported in <fid> and not <filmed>
            System.out.println("Incorrect Element Name: Director names should be specified in <fid>\nElement: <filmed>\nValue: '" + tempVal + "'\n");
        } else if (qName.equalsIgnoreCase("t")) {
            tempMovie.setTitle(tempVal);
        } else if (qName.equalsIgnoreCase("Year")) {
            try {
                String spaceless = tempVal.replaceAll("\\s", "");
                if (spaceless.equals(tempVal))
                    tempMovie.setYear(Integer.parseInt(tempVal));
                else {
                    tempMovie.setYear(Integer.parseInt(spaceless));
                    System.out.println("Invalid Element Value: Year values should not have extraneous whitespace\nElement: <year>\nValue: '" + tempVal + "'\n");
                }
            } catch (NumberFormatException e) {
                // Schema inconsistency: Non-numerical years should have a blank year and be reported in <errors> instead.
                System.out.println("Invalid Element Value: Non-numerical year values should be reported in <errors> and not <year>\nElement: <year>\nValue: '" + tempVal + "'\n");
            }
        } else if (qName.equalsIgnoreCase("Film")) {
            if (tempMovie.getId().equals(".") || tempMovie.getTitle().equals(".") || tempMovie.getYear() == -1 || tempMovie.getDirector().equals(".")) {
                badMovies.add(tempMovie);
            } else {
                myMovies.add(tempMovie);
                // Batch insert 75 movies at a time.
                if (myMovies.size() == 75) {
                    inserter.addMovies(myMovies);
                    myMovies.clear();
                }
            }
        }
    }

    public static void main(String[] args) {
        XMLParser spe = new XMLParser();
        spe.runExample();
    }

}
