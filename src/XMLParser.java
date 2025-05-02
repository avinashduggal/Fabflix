
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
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
    private final ParserInserter inserter;
    private HashMap<String, Integer> genreToId;

    public XMLParser() {
        myMovies = new ArrayList<>();
        badMovies = new ArrayList<>();
        inserter = new ParserInserter();
        genreToId = new HashMap<>();
        inserter.fillGenres(genreToId);
    }

    public void runExample() {
        parseDocument();
        System.out.println(genreToId);
        inserter.addMovies(myMovies);
        myMovies.clear();

        // TEMPORARY. These movies have no year. I don't know what to do with them yet.
//        Iterator<Movie> it = badMovies.iterator();
//        while (it.hasNext()) {
//            System.out.println(it.next().toString());
//        }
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
            if (tempVal.trim().isEmpty()) {
                System.out.println("Invalid Element Value: Film ID cannot be blank\nElement: <fid>\nValue: '" + tempVal + "'\n");
                return;
            }
            tempMovie.setId(tempVal);
        } else if (qName.equalsIgnoreCase("filmed")) {
            tempMovie.setId(tempVal);
            // Schema inconsistency: Movie IDs should be reported in <fid> and not <filmed>
            System.out.println("Incorrect Element Name: Director names should be specified in <fid>\nElement: <filmed>\nValue: '" + tempVal + "'\n");
        } else if (qName.equalsIgnoreCase("t")) {
            tempMovie.setTitle(tempVal);
        } else if (qName.equalsIgnoreCase("Year")) {
            try {
                String spaceless = tempVal.trim();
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
        } else if (qName.equalsIgnoreCase("Cat")) {
            String spaceless = tempVal.trim();
            // Handle inconsistent spacing.
            if (spaceless.isEmpty()) {
                System.out.println("Invalid Element Value: Genre values should not be blank\nElement: <cat>\nValue: '" + tempVal + "'\n");
                return;
            } else if (!spaceless.equals(tempVal)) {
                System.out.println("Invalid Element Value: Genre values should not have extraneous whitespace\nElement: <cat>\nValue: '" + tempVal + "'\n");
            }
            tempVal = spaceless;

            // Handle all inconsistencies in spelling. I'd rather fix these than just leave the rows out.
            if (tempVal.regionMatches(true, 0, "Dram", 0, 4) || tempVal.equals("Draam") || tempVal.equals("ram")) {
                if (!tempVal.equals("Dram")) {
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Dram'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    }
                }
                tempVal = "Dram";
            } else if (tempVal.regionMatches(true, 0, "Susp", 0, 4)) {
                if (!tempVal.equals("Susp")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Susp'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Susp";
            } else if (tempVal.regionMatches(true, 0, "Romt", 0, 4) || tempVal.equals("Ront")) {
                if (!tempVal.equals("Romt")) {
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Romt'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    }
                }
                tempVal = "Romt";
            } else if (tempVal.regionMatches(true, 0, "Musc", 0, 4) || tempVal.equals("Muusc") || tempVal.equals("stage musical")) {
                if (!tempVal.equals("Musc")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Musc'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Musc";
            } else if (tempVal.regionMatches(true, 0, "Myst", 0, 4)) {
                if (!tempVal.equals("Myst")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Myst'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Myst";
            } else if (tempVal.regionMatches(true, 0, "Comd", 0, 4) || tempVal.equals("Cond")) {
                if (!tempVal.equals("Comd")) {
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Comd'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    }
                }
                tempVal = "Comd";
            } else if (tempVal.regionMatches(true, 0, "Docu", 0, 4) || tempVal.equals("Ducu") || tempVal.equals("Dicu") || tempVal.equals("Duco")) {
                if (!tempVal.equals("Docu")) {
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Docu'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    }
                }
                tempVal = "Docu";
            } else if (tempVal.regionMatches(true, 0, "Advt", 0, 4) || tempVal.equals("Adctx") || tempVal.equals("Adct")) {
                if (!tempVal.equals("Advt")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Advt'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Advt";
            } else if (tempVal.regionMatches(true, 0, "Actn", 0, 4) || tempVal.equals("Axtn") || tempVal.equals("Act") || tempVal.equals("Sctn") || tempVal.equals("Viol")) {
                if (!tempVal.equals("Actn")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Actn'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Actn";
            } else if (tempVal.regionMatches(true, 0, "West", 0, 4)) {
                if (!tempVal.equals("West")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Actn'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "West";
            } else if (tempVal.regionMatches(true, 0, "Fant", 0, 4)) {
                if (!tempVal.equals("Fant")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Fant'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Fant";
            } else if (tempVal.regionMatches(true, 0, "ScFi", 0, 4) || tempVal.equals("SciF") || tempVal.equals("S.F.") || tempVal.equals("SxFi")) {
                if (!tempVal.equals("ScFi")) {
                    System.out.println("Invalid Element Value: The correct category name is 'ScFi'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "ScFi";
            } else if (tempVal.regionMatches(true, 0, "Horr", 0, 4) || tempVal.equals("Hor")) {
                if (!tempVal.equals("Horr")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Horr'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Horr";
            } else if (tempVal.regionMatches(true, 0, "BioP", 0, 4) || tempVal.equals("BioG") || tempVal.equals("Bio") || tempVal.equals("BioB")) {
                if (!tempVal.equals("BioP")) {
                    System.out.println("Invalid Element Value: The correct category name is 'BioP'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "BioP";
            } else if (tempVal.regionMatches(true, 0, "CnR", 0, 3) || tempVal.equals("CmR")) {
                if (!tempVal.equals("CnR")) {
                    System.out.println("Invalid Element Value: The correct category name is 'CnR'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "CnR";
            } else if (tempVal.regionMatches(true, 0, "Surl", 0, 4) || tempVal.equals("Surr") || tempVal.equals("surreal")) {
                if (!tempVal.equals("Surl")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Surl'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Surl";
            } else if (tempVal.regionMatches(true, 0, "Noir", 0, 4)) {
                if (!tempVal.equals("Noir")) {
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Noir'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    }
                }
                tempVal = "Noir";
            } else if (tempVal.regionMatches(true, 0, "Disa", 0, 4) || tempVal.equals("Dist")) {
                if (!tempVal.equals("Disa")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Disa'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Disa";
            } else if (tempVal.regionMatches(true, 0, "Porn", 0, 4) || tempVal.equals("Porb")) {
                if (!tempVal.equals("Porn")) {
                    System.out.println("Invalid Element Value: The correct category name is 'Porn'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "Porn";
            } else if (tempVal.regionMatches(true, 0, "AvGa", 0, 4) || tempVal.equals("Avant Garde") || tempVal.equals("Art Video")) {
                if (!tempVal.equals("AvGa")) {
                    System.out.println("Invalid Element Value: The correct category name is 'AvGa'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                }
                tempVal = "AvGa";
            } else if (tempVal.regionMatches(true, 0, "Psyc", 0, 4)) {
                if (!tempVal.equals("Psyc")) {
                    String[] parts = tempVal.split("[.\\s]");
                    if (parts.length > 1) {
                        System.out.println("Invalid Element Value: Multiple categories should be specified in different <cat> tags\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    } else {
                        System.out.println("Invalid Element Value: The correct category name is 'Psyc'\nElement: <cat>\nValue: '" + tempVal + "'\n");
                    }
                }
                tempVal = "Psyc";
            } else if (tempVal.length() > 4) {
                System.out.println("Invalid Element Value: Categories should be at most 4 characters\nElement: <cat>\nValue: '" + tempVal + "'\n");
                if (tempVal.equals("sports")) {
                    tempVal = "Sports";
                } else if (tempVal.equals("anti-Dram")) {
                    tempVal = "Anti-Dram";
                } else if (tempVal.equals("verite")) {
                    tempVal = "Verite";
                } else if (!(tempVal.equals("Kinky") || tempVal.equals("Allegory") || tempVal.equals("TVmini") || tempVal.equals("Weird"))) {
                    return;
                }
            } else if (tempVal.equals("H") || tempVal.equals("txx") || tempVal.equals("H**") || tempVal.equals("H0") || tempVal.equals("CA")) {
                System.out.println("Invalid Element Value: Unrecognized Genre Name\nElement: <cat>\nValue: '" + tempVal + "'\n");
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
                badMovies.add(tempMovie);
            } else {
                myMovies.add(tempMovie);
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
